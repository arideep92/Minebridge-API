package com.minebridge.api.command;

import java.util.Objects;
import java.util.Optional;

/**
 * Declarative Discord application command permission metadata.
 *
 * <p>When {@link #getDefaultMemberPermissions()} is present, it maps to Discord's
 * {@code default_member_permissions} field (controlling default visibility and usability
 * in guilds unless overridden by server administrators). When empty, Discord applies no
 * default member permission restriction.
 */
public final class CommandPermissions {

    private static final CommandPermissions UNRESTRICTED = builder().build();

    private final DiscordPermissions defaultMemberPermissions;
    private final boolean nsfw;

    private CommandPermissions(Builder builder) {
        this.defaultMemberPermissions = builder.defaultMemberPermissions;
        this.nsfw = builder.nsfw;
    }

    /**
     * Returns an unrestricted, non-NSFW {@link CommandPermissions} instance.
     *
     * @return the default unrestricted permissions
     */
    public static CommandPermissions unrestricted() {
        return UNRESTRICTED;
    }

    /**
     * Creates a new {@link Builder} for {@link CommandPermissions}.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns the optional default member permissions bitfield.
     *
     * @return an {@link Optional} containing {@link DiscordPermissions}, or {@link Optional#empty()}
     *         when unrestricted by default
     */
    public Optional<DiscordPermissions> getDefaultMemberPermissions() {
        return Optional.ofNullable(defaultMemberPermissions);
    }

    /**
     * Returns whether the command is marked age-restricted ({@code nsfw}).
     *
     * @return {@code true} if age-restricted
     */
    public boolean isNsfw() {
        return nsfw;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CommandPermissions that)) {
            return false;
        }
        return nsfw == that.nsfw
                && Objects.equals(defaultMemberPermissions, that.defaultMemberPermissions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(defaultMemberPermissions, nsfw);
    }

    @Override
    public String toString() {
        return "CommandPermissions[defaultMemberPermissions=" + defaultMemberPermissions
                + ", nsfw=" + nsfw + "]";
    }

    /**
     * Builder for {@link CommandPermissions}.
     */
    public static final class Builder {

        private DiscordPermissions defaultMemberPermissions;
        private boolean nsfw;

        private Builder() {
        }

        /**
         * Sets the default member permissions required to invoke the command in a guild.
         *
         * @param permissions the required permissions, or {@code null} for unrestricted
         * @return this builder
         */
        public Builder defaultMemberPermissions(DiscordPermissions permissions) {
            this.defaultMemberPermissions = permissions;
            return this;
        }

        /**
         * Marks whether the command is age-restricted ({@code nsfw}).
         *
         * @param nsfw {@code true} if age-restricted
         * @return this builder
         */
        public Builder nsfw(boolean nsfw) {
            this.nsfw = nsfw;
            return this;
        }

        /**
         * Builds an immutable {@link CommandPermissions}.
         *
         * @return the constructed {@link CommandPermissions}
         */
        public CommandPermissions build() {
            return new CommandPermissions(this);
        }
    }
}
