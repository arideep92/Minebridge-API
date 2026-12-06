package com.minebridge.api;

import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.ServicesManager;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MineBridgeProviderTest {

    @Test
    void returnsEmptyAndThrowsWhenBukkitServerIsUnavailable() {
        assertTrue(MineBridgeProvider.get().isEmpty());
        assertThrows(IllegalStateException.class, MineBridgeProvider::require);
    }

    @Test
    void returnsEmptyAndThrowsWhenNoServiceIsRegistered() {
        ServicesManager servicesManager = createServicesManager(new AtomicReference<>());

        assertTrue(MineBridgeProvider.get(servicesManager).isEmpty());
        assertThrows(IllegalStateException.class, () -> MineBridgeProvider.require(servicesManager));
    }

    @Test
    void returnsRegisteredProviderAndReflectsReloadWithoutStaleCache() {
        AtomicReference<RegisteredServiceProvider<MineBridgeAPI>> registrationRef = new AtomicReference<>();
        ServicesManager servicesManager = createServicesManager(registrationRef);
        Plugin dummyPlugin = createDummyPlugin();

        MineBridgeAPI firstInstance = new StubMineBridgeAPI(
                new ApiVersion(1, 0, 0), "1.0.0-core", IntegrationMode.BOT);
        registrationRef.set(new RegisteredServiceProvider<>(
                MineBridgeAPI.class, firstInstance, ServicePriority.Normal, dummyPlugin));

        Optional<MineBridgeAPI> fetched = MineBridgeProvider.get(servicesManager);
        assertTrue(fetched.isPresent());
        assertSame(firstInstance, fetched.get());
        assertSame(firstInstance, MineBridgeProvider.require(servicesManager));
        assertEquals(new ApiVersion(1, 0, 0), fetched.get().getApiVersion());
        assertEquals("1.0.0-core", fetched.get().getCoreVersion());
        assertEquals(IntegrationMode.BOT, fetched.get().getIntegrationMode());

        // Simulate plugin reload replacing the registered service instance
        MineBridgeAPI reloadedInstance = new StubMineBridgeAPI(
                new ApiVersion(1, 1, 0), "1.1.0-core", IntegrationMode.HYBRID);
        registrationRef.set(new RegisteredServiceProvider<>(
                MineBridgeAPI.class, reloadedInstance, ServicePriority.Normal, dummyPlugin));

        assertSame(reloadedInstance, MineBridgeProvider.require(servicesManager));

        // Simulate plugin disable unregistering the service
        registrationRef.set(null);
        assertTrue(MineBridgeProvider.get(servicesManager).isEmpty());
        assertThrows(IllegalStateException.class, () -> MineBridgeProvider.require(servicesManager));
    }

    @Test
    void rejectsNullServicesManager() {
        assertThrows(NullPointerException.class, () -> MineBridgeProvider.get(null));
        assertThrows(NullPointerException.class, () -> MineBridgeProvider.require(null));
    }

    private static ServicesManager createServicesManager(
            AtomicReference<RegisteredServiceProvider<MineBridgeAPI>> registrationRef) {
        return (ServicesManager) Proxy.newProxyInstance(
                ServicesManager.class.getClassLoader(),
                new Class<?>[]{ServicesManager.class},
                (proxy, method, args) -> {
                    if ("getRegistration".equals(method.getName())
                            && args != null
                            && args.length == 1
                            && MineBridgeAPI.class.equals(args[0])) {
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

    private record StubMineBridgeAPI(
            ApiVersion apiVersion,
            String coreVersion,
            IntegrationMode integrationMode) implements MineBridgeAPI {

        @Override
        public ApiVersion getApiVersion() {
            return apiVersion;
        }

        @Override
        public String getCoreVersion() {
            return coreVersion;
        }

        @Override
        public IntegrationMode getIntegrationMode() {
            return integrationMode;
        }
    }
}
