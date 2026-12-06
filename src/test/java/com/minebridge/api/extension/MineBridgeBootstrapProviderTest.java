package com.minebridge.api.extension;

import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.ServicesManager;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MineBridgeBootstrapProviderTest {

    @Test
    void returnsEmptyAndThrowsWhenBukkitServerIsUnavailable() {
        assertTrue(MineBridgeBootstrapProvider.get().isEmpty());
        IllegalStateException exception = assertThrows(
                IllegalStateException.class, MineBridgeBootstrapProvider::require);
        assertTrue(exception.getMessage().contains("MineBridgeBootstrap"));
        assertTrue(exception.getMessage().contains("onLoad()"));
    }

    @Test
    void returnsEmptyAndThrowsWhenBootstrapServiceIsNotRegistered() {
        ServicesManager servicesManager = createServicesManager(new AtomicReference<>());

        assertTrue(MineBridgeBootstrapProvider.get(servicesManager).isEmpty());
        IllegalStateException exception = assertThrows(
                IllegalStateException.class, () -> MineBridgeBootstrapProvider.require(servicesManager));
        assertTrue(exception.getMessage().contains("MineBridgeBootstrap"));
    }

    @Test
    void returnsRegisteredBootstrapAndReflectsReplacementAndUnregistration() {
        AtomicReference<RegisteredServiceProvider<MineBridgeBootstrap>> registrationRef = new AtomicReference<>();
        ServicesManager servicesManager = createServicesManager(registrationRef);
        Plugin dummyPlugin = createDummyPlugin();

        MineBridgeBootstrap firstBootstrap = new StubBootstrap(true);
        registrationRef.set(new RegisteredServiceProvider<>(
                MineBridgeBootstrap.class, firstBootstrap, ServicePriority.Normal, dummyPlugin));

        Optional<MineBridgeBootstrap> fetched = MineBridgeBootstrapProvider.get(servicesManager);
        assertTrue(fetched.isPresent());
        assertSame(firstBootstrap, fetched.get());
        assertSame(firstBootstrap, MineBridgeBootstrapProvider.require(servicesManager));
        assertTrue(fetched.get().isOpen());

        // Replacement (e.g. reload) must be observed immediately without stale caching
        MineBridgeBootstrap secondBootstrap = new StubBootstrap(false);
        registrationRef.set(new RegisteredServiceProvider<>(
                MineBridgeBootstrap.class, secondBootstrap, ServicePriority.Normal, dummyPlugin));

        MineBridgeBootstrap requiredAfterReplace = MineBridgeBootstrapProvider.require(servicesManager);
        assertSame(secondBootstrap, requiredAfterReplace);
        assertFalse(requiredAfterReplace.isOpen());

        // Unregistration must return empty / throw IllegalStateException
        registrationRef.set(null);
        assertTrue(MineBridgeBootstrapProvider.get(servicesManager).isEmpty());
        assertThrows(IllegalStateException.class,
                () -> MineBridgeBootstrapProvider.require(servicesManager));
    }

    @Test
    void rejectsNullServicesManager() {
        assertThrows(NullPointerException.class, () -> MineBridgeBootstrapProvider.get(null));
        assertThrows(NullPointerException.class, () -> MineBridgeBootstrapProvider.require(null));
    }

    private static ServicesManager createServicesManager(
            AtomicReference<RegisteredServiceProvider<MineBridgeBootstrap>> registrationRef) {
        return (ServicesManager) Proxy.newProxyInstance(
                ServicesManager.class.getClassLoader(),
                new Class<?>[]{ServicesManager.class},
                (proxy, method, args) -> {
                    if ("getRegistration".equals(method.getName())
                            && args != null
                            && args.length == 1
                            && MineBridgeBootstrap.class.equals(args[0])) {
                        return registrationRef.get();
                    }
                    throw new UnsupportedOperationException("Unexpected ServicesManager method: " + method.getName());
                });
    }

    private static Plugin createDummyPlugin() {
        return (Plugin) Proxy.newProxyInstance(
                Plugin.class.getClassLoader(),
                new Class<?>[]{Plugin.class},
                (proxy, method, args) -> {
                    if ("getName".equals(method.getName())) {
                        return "MineBridge-Core-Test";
                    }
                    throw new UnsupportedOperationException("Unexpected Plugin method: " + method.getName());
                });
    }

    private record StubBootstrap(boolean open) implements MineBridgeBootstrap {

        @Override
        public boolean isOpen() {
            return open;
        }

        @Override
        public Registration register(
                ExtensionDescriptor descriptor,
                MineBridgeExtension extension,
                Collection<MineBridgeCapability> requiredCapabilities) {
            if (!open) {
                throw new IllegalStateException("Bootstrap registration is closed");
            }
            return Registration.of(descriptor, extension, requiredCapabilities);
        }
    }
}
