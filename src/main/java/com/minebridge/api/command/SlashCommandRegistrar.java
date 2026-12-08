package com.minebridge.api.command;

import java.util.Collection;
import java.util.List;

/**
 * Extension-scoped contract for registering, replacing, and unregistering Discord slash commands.
 *
 * <p>Each instance is bound by {@code MineBridge-Core} to a single extension's
 * {@link com.minebridge.api.extension.ExtensionDescriptor#getId()}. Extensions cannot
 * unregister or overwrite commands owned by another extension.
 *
 * <h2>Ownership, Collisions &amp; Limits</h2>
 * <ul>
 *   <li>Same-scope duplicate command names ({@code GLOBAL} + {@code GLOBAL} or
 *       {@code GUILD(G1)} + {@code GUILD(G1)}) are rejected; cross-extension collisions
 *       throw {@link IllegalStateException}.</li>
 *   <li>Different guild scopes ({@code GUILD(G1)} vs {@code GUILD(G2)}) and
 *       global + guild coexistence ({@code GLOBAL} vs {@code GUILD(G1)}) are permitted by
 *       the API (optional cross-scope shadowing prevention is a Core-level policy).</li>
 *   <li>Core enforces Discord's aggregate limit of 100 {@code CHAT_INPUT} commands per
 *       {@code GLOBAL} scope and per {@code guildId} across all extensions combined.</li>
 * </ul>
 *
 * <h2>Lifecycle, Transactions &amp; Synchronization</h2>
 * <ul>
 *   <li>{@code onExtensionEnable} and {@code onExtensionReload} execute within isolated
 *       per-extension staging transactions. If either callback throws after performing
 *       registration mutations, Core rolls back that extension's staged changes and skips
 *       Discord synchronization.</li>
 *   <li>Core never holds the global registry lock while invoking extension lifecycle
 *       callbacks or performing Discord REST requests.</li>
 *   <li>When a replacement preserves the Discord schema ({@link SlashCommandDefinition#schemaEquals}),
 *       Core updates its handler routing table without issuing a Discord REST bulk overwrite.</li>
 *   <li>Mutating methods are permitted while enabled or inside enable/reload callbacks, and
 *       throw {@link IllegalStateException} when disabling, disabled, or not yet enabled.</li>
 * </ul>
 */
public interface SlashCommandRegistrar {

    /**
     * Atomically replaces this extension's entire registered slash command set.
     *
     * <p>Passing an empty collection unregisters all commands owned by this extension.
     * Repeated calls with identical definitions are idempotent.
     *
     * @param commands the desired set of {@link SlashCommandDefinition} entries
     * @throws NullPointerException if {@code commands} or any element is {@code null}
     * @throws IllegalArgumentException if {@code commands} contains duplicate
     *         {@code (scopeTarget, name)} entries
     * @throws IllegalStateException if a cross-extension collision occurs, an aggregate
     *         100-command scope limit is exceeded, or the extension is not enabled/reloading
     */
    void registerAll(Collection<SlashCommandDefinition> commands);

    /**
     * Atomically registers or replaces this extension's command for
     * {@code (command.getScope(), command.getName())}.
     *
     * <p>Repeated calls with an identical definition are idempotent.
     *
     * @param command the {@link SlashCommandDefinition} to register or replace
     * @throws NullPointerException if {@code command} is {@code null}
     * @throws IllegalStateException if another extension owns the target
     *         {@code (scopeTarget, name)}, an aggregate 100-command scope limit is exceeded,
     *         or the extension is not enabled/reloading
     */
    void register(SlashCommandDefinition command);

    /**
     * Unregisters commands owned by this extension matching {@code commandName} in
     * {@code scope}.
     *
     * <p>Idempotent: returns {@code true} if at least one owned registration was removed,
     * or {@code false} if none matched.
     *
     * @param commandName the command name to unregister
     * @param scope the target {@link CommandScope}
     * @return {@code true} if at least one registration was removed
     * @throws NullPointerException if {@code commandName} or {@code scope} is {@code null}
     * @throws IllegalStateException if the extension is not enabled/reloading
     */
    boolean unregister(String commandName, CommandScope scope);

    /**
     * Unregisters all commands owned by this extension across all scopes.
     *
     * <p>Idempotent: safe no-op if no commands are currently registered.
     *
     * @throws IllegalStateException if the extension is not enabled/reloading
     */
    void unregisterAll();

    /**
     * Returns an immutable, ordered snapshot list of all commands currently owned by this
     * extension.
     *
     * @return an unmodifiable {@link List} of {@link SlashCommandDefinition}; never {@code null}
     */
    List<SlashCommandDefinition> getRegisteredCommands();
}
