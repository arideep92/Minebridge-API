package com.minebridge.api.command;

import com.minebridge.api.ApiVersion;
import com.minebridge.api.IntegrationMode;
import com.minebridge.api.MineBridgeAPI;
import com.minebridge.api.extension.ExtensionDescriptor;
import com.minebridge.api.extension.MineBridgeCapability;
import com.minebridge.api.extension.MineBridgeExtensionContext;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SlashCommandRegistrarTest {

    private static final SlashCommandHandler NOOP =
            ctx -> CompletableFuture.completedFuture(null);

    private static SlashCommandDefinition command(String name, CommandScope scope, SlashCommandHandler handler) {
        return SlashCommandDefinition.builder()
                .name(name)
                .description("Command " + name)
                .scope(scope)
                .handler(handler)
                .build();
    }

    @Test
    void contextGetSlashCommandsRequiresDeclaredCapability() {
        InMemoryCommandTable table = new InMemoryCommandTable();
        MineBridgeExtensionContext withoutCapability = createContext("no-cap", false, table);
        assertThrows(IllegalStateException.class, withoutCapability::getSlashCommands);

        MineBridgeExtensionContext withCapability = createContext("with-cap", true, table);
        SlashCommandRegistrar registrar = withCapability.getSlashCommands();
        assertTrue(registrar.getRegisteredCommands().isEmpty());
    }

    @Test
    void registerAllRegisterUnregisterAndUnregisterAllAreAtomicAndIdempotent() {
        InMemoryCommandTable table = new InMemoryCommandTable();
        SlashCommandRegistrar registrar = createContext("ext-a", true, table).getSlashCommands();

        SlashCommandDefinition ping = command("ping", CommandScope.global(), NOOP);
        SlashCommandDefinition status = command("status", CommandScope.guild(100L), NOOP);

        registrar.registerAll(List.of(ping, status));
        List<SlashCommandDefinition> snapshot = registrar.getRegisteredCommands();
        assertEquals(List.of(ping, status), snapshot);
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(ping));

        // Idempotent repeat
        registrar.registerAll(List.of(ping, status));
        assertEquals(2, registrar.getRegisteredCommands().size());

        // Same-extension replacement (handler-only) preserves schema & updates handler
        SlashCommandHandler updatedHandler = ctx -> CompletableFuture.completedFuture(null);
        SlashCommandDefinition updatedPing = command("ping", CommandScope.global(), updatedHandler);
        registrar.register(updatedPing);
        assertTrue(ping.schemaEquals(updatedPing));
        assertEquals(2, registrar.getRegisteredCommands().size());
        assertSame(updatedHandler, registrar.getRegisteredCommands().get(0).getHandler().orElseThrow());

        // Unregister idempotency
        assertTrue(registrar.unregister("ping", CommandScope.global()));
        assertFalse(registrar.unregister("ping", CommandScope.global()));
        assertEquals(1, registrar.getRegisteredCommands().size());

        // UnregisterAll idempotency
        registrar.unregisterAll();
        assertTrue(registrar.getRegisteredCommands().isEmpty());
        registrar.unregisterAll();
        assertTrue(registrar.getRegisteredCommands().isEmpty());
    }

    @Test
    void enforcesOwnershipCrossExtensionCollisionsAndScopeCoexistence() {
        InMemoryCommandTable table = new InMemoryCommandTable();
        SlashCommandRegistrar extA = createContext("ext-a", true, table).getSlashCommands();
        SlashCommandRegistrar extB = createContext("ext-b", true, table).getSlashCommands();

        extA.register(command("ban", CommandScope.global(), NOOP));
        extA.register(command("mute", CommandScope.guild(100L), NOOP));

        // Cross-extension collision in same scope throws IllegalStateException
        assertThrows(IllegalStateException.class,
                () -> extB.register(command("ban", CommandScope.global(), NOOP)));
        assertThrows(IllegalStateException.class,
                () -> extB.register(command("mute", CommandScope.guild(100L), NOOP)));

        // Different guild scope is allowed
        extB.register(command("mute", CommandScope.guild(200L), NOOP));
        assertEquals(1, extB.getRegisteredCommands().size());

        // Global + guild coexistence is permitted by API
        extB.register(command("ban", CommandScope.guild(200L), NOOP));
        assertEquals(2, extB.getRegisteredCommands().size());

        // extB cannot unregister extA's command
        assertFalse(extB.unregister("ban", CommandScope.global()));
        assertEquals(2, extA.getRegisteredCommands().size());

        // Duplicate within registerAll batch rejected atomically without partial mutation
        assertThrows(IllegalArgumentException.class, () -> extB.registerAll(List.of(
                command("one", CommandScope.global(), NOOP),
                command("one", CommandScope.global(), NOOP))));
        assertEquals(2, extB.getRegisteredCommands().size());
    }

    @Test
    void enforcesAggregate100CommandScopeLimitAndDisabledState() {
        InMemoryCommandTable table = new InMemoryCommandTable();
        InMemoryRegistrar extA = (InMemoryRegistrar) createContext("ext-a", true, table).getSlashCommands();
        SlashCommandRegistrar extB = createContext("ext-b", true, table).getSlashCommands();

        List<SlashCommandDefinition> ninetyNine = new ArrayList<>();
        for (int i = 0; i < 99; i++) {
            ninetyNine.add(command("cmd" + i, CommandScope.global(), NOOP));
        }
        extA.registerAll(ninetyNine);

        // 100th global command from extB succeeds
        extB.register(command("extb1", CommandScope.global(), NOOP));

        // 101st global command fails atomically
        assertThrows(IllegalStateException.class,
                () -> extB.register(command("extb2", CommandScope.global(), NOOP)));
        assertEquals(1, extB.getRegisteredCommands().size());

        // Disabled registrar rejects mutations
        extA.disable();
        assertThrows(IllegalStateException.class,
                () -> extA.register(command("late", CommandScope.global(), NOOP)));
        assertThrows(IllegalStateException.class, extA::unregisterAll);
    }

    private static MineBridgeExtensionContext createContext(
            String id, boolean hasSlashCapability, InMemoryCommandTable table) {
        ExtensionDescriptor descriptor = ExtensionDescriptor.builder()
                .id(id)
                .name("Ext " + id)
                .version("1.0.0")
                .minimumApiVersion(new ApiVersion(1, 0, 0))
                .build();
        InMemoryRegistrar registrar = new InMemoryRegistrar(id, table);
        return new MineBridgeExtensionContext() {
            @Override
            public MineBridgeAPI getApi() {
                return new MineBridgeAPI() {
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
            }

            @Override
            public ExtensionDescriptor getDescriptor() {
                return descriptor;
            }

            @Override
            public Path getDataDirectory() {
                return Path.of("plugins", "MineBridge", id);
            }

            @Override
            public Logger getLogger() {
                return Logger.getLogger(id);
            }

            @Override
            public SlashCommandRegistrar getSlashCommands() {
                if (!hasSlashCapability) {
                    throw new IllegalStateException(
                            "Extension '" + id + "' did not declare " + MineBridgeCapability.SLASH_COMMANDS.getKey());
                }
                return registrar;
            }
        };
    }

    private record ScopeKey(boolean global, long guildId, String name) {
    }

    private static final class InMemoryCommandTable {
        private final Map<ScopeKey, OwnedEntry> entries = new LinkedHashMap<>();

        private record OwnedEntry(String ownerId, SlashCommandDefinition definition) {
        }
    }

    private static final class InMemoryRegistrar implements SlashCommandRegistrar {
        private final String ownerId;
        private final InMemoryCommandTable table;
        private boolean enabled = true;

        private InMemoryRegistrar(String ownerId, InMemoryCommandTable table) {
            this.ownerId = ownerId;
            this.table = table;
        }

        void disable() {
            this.enabled = false;
        }

        private void checkEnabled() {
            if (!enabled) {
                throw new IllegalStateException("Extension '" + ownerId + "' is disabled");
            }
        }

        @Override
        public void registerAll(Collection<SlashCommandDefinition> commands) {
            checkEnabled();
            Objects.requireNonNull(commands, "commands must not be null");
            Map<ScopeKey, SlashCommandDefinition> staged = new LinkedHashMap<>();
            for (SlashCommandDefinition def : commands) {
                Objects.requireNonNull(def, "commands must not contain null");
                for (ScopeKey key : keysFor(def)) {
                    if (staged.put(key, def) != null) {
                        throw new IllegalArgumentException(
                                "Duplicate command '" + def.getName() + "' in scope " + def.getScope());
                    }
                }
            }
            Map<ScopeKey, InMemoryCommandTable.OwnedEntry> next = new LinkedHashMap<>();
            for (Map.Entry<ScopeKey, InMemoryCommandTable.OwnedEntry> entry : table.entries.entrySet()) {
                if (!entry.getValue().ownerId().equals(ownerId)) {
                    next.put(entry.getKey(), entry.getValue());
                }
            }
            for (Map.Entry<ScopeKey, SlashCommandDefinition> entry : staged.entrySet()) {
                InMemoryCommandTable.OwnedEntry existing = next.get(entry.getKey());
                if (existing != null) {
                    throw new IllegalStateException(
                            "Command '" + entry.getKey().name() + "' already owned by " + existing.ownerId());
                }
                next.put(entry.getKey(), new InMemoryCommandTable.OwnedEntry(ownerId, entry.getValue()));
            }
            validateScopeLimits(next.keySet());
            table.entries.clear();
            table.entries.putAll(next);
        }

        @Override
        public void register(SlashCommandDefinition command) {
            checkEnabled();
            Objects.requireNonNull(command, "command must not be null");
            Map<ScopeKey, InMemoryCommandTable.OwnedEntry> next = new LinkedHashMap<>(table.entries);
            for (ScopeKey key : keysFor(command)) {
                InMemoryCommandTable.OwnedEntry existing = next.get(key);
                if (existing != null && !existing.ownerId().equals(ownerId)) {
                    throw new IllegalStateException(
                            "Command '" + key.name() + "' already owned by " + existing.ownerId());
                }
                next.put(key, new InMemoryCommandTable.OwnedEntry(ownerId, command));
            }
            validateScopeLimits(next.keySet());
            table.entries.clear();
            table.entries.putAll(next);
        }

        @Override
        public boolean unregister(String commandName, CommandScope scope) {
            checkEnabled();
            Objects.requireNonNull(commandName, "commandName must not be null");
            Objects.requireNonNull(scope, "scope must not be null");
            boolean removed = false;
            for (ScopeKey key : keysFor(commandName, scope)) {
                InMemoryCommandTable.OwnedEntry existing = table.entries.get(key);
                if (existing != null && existing.ownerId().equals(ownerId)) {
                    table.entries.remove(key);
                    removed = true;
                }
            }
            return removed;
        }

        @Override
        public void unregisterAll() {
            checkEnabled();
            table.entries.entrySet().removeIf(e -> e.getValue().ownerId().equals(ownerId));
        }

        @Override
        public List<SlashCommandDefinition> getRegisteredCommands() {
            List<SlashCommandDefinition> owned = new ArrayList<>();
            for (InMemoryCommandTable.OwnedEntry entry : table.entries.values()) {
                if (entry.ownerId().equals(ownerId) && !owned.contains(entry.definition())) {
                    owned.add(entry.definition());
                }
            }
            return List.copyOf(owned);
        }

        private static List<ScopeKey> keysFor(SlashCommandDefinition def) {
            return keysFor(def.getName(), def.getScope());
        }

        private static List<ScopeKey> keysFor(String name, CommandScope scope) {
            if (scope.isGlobal()) {
                return List.of(new ScopeKey(true, 0L, name));
            }
            List<ScopeKey> keys = new ArrayList<>(scope.getGuildIds().size());
            for (Long guildId : scope.getGuildIds()) {
                keys.add(new ScopeKey(false, guildId, name));
            }
            return keys;
        }

        private static void validateScopeLimits(Set<ScopeKey> keys) {
            int globalCount = 0;
            Map<Long, Integer> guildCounts = new LinkedHashMap<>();
            for (ScopeKey key : keys) {
                if (key.global()) {
                    if (++globalCount > 100) {
                        throw new IllegalStateException("Global command limit (100) exceeded");
                    }
                } else {
                    int count = guildCounts.merge(key.guildId(), 1, Integer::sum);
                    if (count > 100) {
                        throw new IllegalStateException("Guild " + key.guildId() + " command limit (100) exceeded");
                    }
                }
            }
        }
    }
}
