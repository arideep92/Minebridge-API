package com.minebridge.api.extension;

import com.minebridge.api.ApiVersion;
import com.minebridge.api.IntegrationMode;
import com.minebridge.api.MineBridgeAPI;
import com.minebridge.api.command.SlashCommandRegistrar;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MineBridgeBootstrapTest {

    private static ExtensionDescriptor descriptor(String id) {
        return ExtensionDescriptor.builder()
                .id(id)
                .name("Test Extension " + id)
                .version("1.0.0")
                .minimumApiVersion(new ApiVersion(1, 0, 0))
                .build();
    }

    @Test
    void registrationIsImmutableAndIsolatedFromSourceCollection() {
        List<MineBridgeCapability> mutableSource = new ArrayList<>();
        mutableSource.add(MineBridgeCapability.GUILD_MESSAGES);
        mutableSource.add(MineBridgeCapability.WEBHOOKS);

        ExtensionDescriptor descriptor = descriptor("chat-relay");
        RecordingExtension extension = new RecordingExtension();

        MineBridgeBootstrap.Registration registration =
                MineBridgeBootstrap.Registration.of(descriptor, extension, mutableSource);

        mutableSource.add(MineBridgeCapability.SLASH_COMMANDS);

        Set<MineBridgeCapability> registered = registration.getRequiredCapabilities();
        assertEquals(2, registered.size());
        assertTrue(registered.contains(MineBridgeCapability.GUILD_MESSAGES));
        assertTrue(registered.contains(MineBridgeCapability.WEBHOOKS));
        assertFalse(registered.contains(MineBridgeCapability.SLASH_COMMANDS));

        assertThrows(UnsupportedOperationException.class,
                () -> registered.add(MineBridgeCapability.DIRECT_MESSAGES));
        assertThrows(UnsupportedOperationException.class, registered::clear);
    }

    @Test
    void registrationRejectsNullsAndDuplicateCapabilities() {
        ExtensionDescriptor descriptor = descriptor("chat-relay");
        RecordingExtension extension = new RecordingExtension();

        assertThrows(NullPointerException.class,
                () -> MineBridgeBootstrap.Registration.of(null, extension, List.of()));
        assertThrows(NullPointerException.class,
                () -> MineBridgeBootstrap.Registration.of(descriptor, null, List.of()));
        assertThrows(NullPointerException.class,
                () -> MineBridgeBootstrap.Registration.of(descriptor, extension, null));

        List<MineBridgeCapability> withNull = new ArrayList<>();
        withNull.add(MineBridgeCapability.GUILD_MESSAGES);
        withNull.add(null);
        assertThrows(NullPointerException.class,
                () -> MineBridgeBootstrap.Registration.of(descriptor, extension, withNull));

        assertThrows(IllegalArgumentException.class, () -> MineBridgeBootstrap.Registration.of(
                descriptor,
                extension,
                List.of(
                        MineBridgeCapability.GUILD_MESSAGES,
                        MineBridgeCapability.of("minebridge:guild_messages"))));
    }

    @Test
    void bootstrapEnforcesOpenStateDuplicateIdsAndLifecycleContext() throws Exception {
        InMemoryBootstrap bootstrap = new InMemoryBootstrap();
        assertTrue(bootstrap.isOpen());

        ExtensionDescriptor descriptor = descriptor("discord-ranks");
        RecordingExtension extension = new RecordingExtension();

        MineBridgeBootstrap.Registration registration = bootstrap.register(
                descriptor,
                extension,
                MineBridgeCapability.GUILD_MEMBERS,
                MineBridgeCapability.SLASH_COMMANDS);

        assertSame(descriptor, registration.getDescriptor());
        assertSame(extension, registration.getExtension());
        assertEquals(2, registration.getRequiredCapabilities().size());

        // Duplicate extension ID must be rejected
        assertThrows(IllegalStateException.class, () -> bootstrap.register(
                descriptor("discord-ranks"),
                new RecordingExtension(),
                MineBridgeCapability.WEBHOOKS));

        // Duplicate capability in varargs must be rejected
        assertThrows(IllegalArgumentException.class, () -> bootstrap.register(
                descriptor("other-ext"),
                new RecordingExtension(),
                MineBridgeCapability.WEBHOOKS,
                MineBridgeCapability.WEBHOOKS));

        // Closing bootstrap prevents any further registrations
        bootstrap.close();
        assertFalse(bootstrap.isOpen());
        assertThrows(IllegalStateException.class, () -> bootstrap.register(
                descriptor("late-ext"),
                new RecordingExtension(),
                MineBridgeCapability.WEBHOOKS));

        // Verify extension lifecycle contract with context
        MineBridgeExtensionContext context = new StubExtensionContext(descriptor);
        extension.onExtensionEnable(context);
        assertTrue(extension.enabled);
        assertSame(context, extension.lastContext);

        extension.onExtensionReload(context);
        assertTrue(extension.reloaded);

        extension.onExtensionDisable();
        assertTrue(extension.disabled);
    }

    @Test
    void multipleExtensionsMayRequestSameCapability() {
        InMemoryBootstrap bootstrap = new InMemoryBootstrap();

        MineBridgeBootstrap.Registration first = bootstrap.register(
                descriptor("ext-alpha"),
                new RecordingExtension(),
                MineBridgeCapability.GUILD_MESSAGES,
                MineBridgeCapability.MESSAGE_CONTENT);

        MineBridgeBootstrap.Registration second = bootstrap.register(
                descriptor("ext-beta"),
                new RecordingExtension(),
                MineBridgeCapability.GUILD_MESSAGES,
                MineBridgeCapability.WEBHOOKS);

        assertTrue(first.getRequiredCapabilities().contains(MineBridgeCapability.GUILD_MESSAGES));
        assertTrue(second.getRequiredCapabilities().contains(MineBridgeCapability.GUILD_MESSAGES));
    }

    private static final class InMemoryBootstrap implements MineBridgeBootstrap {

        private final Map<String, Registration> registrations = new LinkedHashMap<>();
        private boolean open = true;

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
            Registration registration = Registration.of(descriptor, extension, requiredCapabilities);
            String id = registration.getDescriptor().getId();
            if (registrations.containsKey(id)) {
                throw new IllegalStateException("Extension already registered: " + id);
            }
            registrations.put(id, registration);
            return registration;
        }

        void close() {
            this.open = false;
        }
    }

    private static final class RecordingExtension implements MineBridgeExtension {

        private boolean enabled;
        private boolean reloaded;
        private boolean disabled;
        private MineBridgeExtensionContext lastContext;

        @Override
        public void onExtensionEnable(MineBridgeExtensionContext context) {
            this.enabled = true;
            this.lastContext = context;
        }

        @Override
        public void onExtensionReload(MineBridgeExtensionContext context) {
            this.reloaded = true;
            this.lastContext = context;
        }

        @Override
        public void onExtensionDisable() {
            this.disabled = true;
        }
    }

    private static final class StubExtensionContext implements MineBridgeExtensionContext {

        private final ExtensionDescriptor descriptor;
        private final Path dataDir = Path.of("plugins", "MineBridge", "extensions", "discord-ranks");
        private final Logger logger = Logger.getLogger("MineBridge-Test");
        private final MineBridgeAPI api = new MineBridgeAPI() {
            @Override
            public ApiVersion getApiVersion() {
                return new ApiVersion(1, 0, 0);
            }

            @Override
            public String getCoreVersion() {
                return "1.0.0-core";
            }

            @Override
            public IntegrationMode getIntegrationMode() {
                return IntegrationMode.BOT;
            }
        };

        private StubExtensionContext(ExtensionDescriptor descriptor) {
            this.descriptor = descriptor;
        }

        @Override
        public MineBridgeAPI getApi() {
            return api;
        }

        @Override
        public ExtensionDescriptor getDescriptor() {
            return descriptor;
        }

        @Override
        public Path getDataDirectory() {
            return dataDir;
        }

        @Override
        public Logger getLogger() {
            return logger;
        }

        @Override
        public SlashCommandRegistrar getSlashCommands() {
            throw new IllegalStateException("SLASH_COMMANDS capability not declared");
        }
    }
}
