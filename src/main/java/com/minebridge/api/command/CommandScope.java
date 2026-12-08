package com.minebridge.api.command;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable registration target scope for a {@link SlashCommandDefinition}: either global
 * across Discord or scoped to one or more explicit guild IDs.
 *
 * <p>{@code CommandScope} controls <em>where</em> a command is registered, which is distinct from
 * {@link IntegrationType} and {@link InteractionContext} on global commands.
 */
public final class CommandScope {

    private static final CommandScope GLOBAL = new CommandScope(true, Set.of());

    private final boolean global;
    private final Set<Long> guildIds;

    private CommandScope(boolean global, Set<Long> guildIds) {
        this.global = global;
        this.guildIds = guildIds;
    }

    /**
     * Returns the global command scope.
     *
     * @return the global {@link CommandScope}
     */
    public static CommandScope global() {
        return GLOBAL;
    }

    /**
     * Creates a guild-scoped {@link CommandScope} targeting a single Discord guild ID.
     *
     * @param guildId the target guild snowflake ID (must be positive)
     * @return a guild-scoped {@link CommandScope}
     * @throws IllegalArgumentException if {@code guildId <= 0}
     */
    public static CommandScope guild(long guildId) {
        if (guildId <= 0L) {
            throw new IllegalArgumentException("guildId must be positive, got " + guildId);
        }
        return new CommandScope(false, Set.of(guildId));
    }

    /**
     * Creates a guild-scoped {@link CommandScope} targeting one or more Discord guild IDs.
     *
     * @param guildIds the non-empty collection of positive target guild snowflake IDs
     * @return a guild-scoped {@link CommandScope}
     * @throws NullPointerException if {@code guildIds} or any element is {@code null}
     * @throws IllegalArgumentException if {@code guildIds} is empty or contains a non-positive ID
     */
    public static CommandScope guilds(Collection<Long> guildIds) {
        Objects.requireNonNull(guildIds, "guildIds must not be null");
        if (guildIds.isEmpty()) {
            throw new IllegalArgumentException("guildIds must not be empty");
        }
        Set<Long> copy = new LinkedHashSet<>(guildIds.size());
        for (Long guildId : guildIds) {
            Objects.requireNonNull(guildId, "guildIds must not contain null");
            if (guildId <= 0L) {
                throw new IllegalArgumentException("guildIds must contain only positive IDs, got " + guildId);
            }
            copy.add(guildId);
        }
        return new CommandScope(false, Set.copyOf(copy));
    }

    /**
     * Returns whether this scope targets global registration.
     *
     * @return {@code true} if global, {@code false} if guild-scoped
     */
    public boolean isGlobal() {
        return global;
    }

    /**
     * Returns the immutable set of target guild IDs (empty when {@link #isGlobal()} is {@code true}).
     *
     * @return an unmodifiable {@link Set} of guild IDs; never {@code null}
     */
    public Set<Long> getGuildIds() {
        return guildIds;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CommandScope that)) {
            return false;
        }
        return global == that.global && guildIds.equals(that.guildIds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(global, guildIds);
    }

    @Override
    public String toString() {
        return global ? "CommandScope[GLOBAL]" : "CommandScope[guilds=" + guildIds + "]";
    }
}
