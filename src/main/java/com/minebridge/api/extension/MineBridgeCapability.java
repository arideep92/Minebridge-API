package com.minebridge.api.extension;

import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Immutable capability declaration used by extensions during bootstrap to request Discord
 * or integration features from {@code MineBridge-Core} without depending on JDA types.
 *
 * <p>Capability keys follow a namespaced {@code namespace:name} format using lowercase
 * alphanumeric characters, dots, underscores, or hyphens (for example,
 * {@code minebridge:guild_messages}). Core-provided capabilities use the {@code minebridge}
 * namespace; extensions may define custom capabilities under their own extension namespace.
 */
public final class MineBridgeCapability {

    private static final Pattern KEY_PATTERN =
            Pattern.compile("^[a-z0-9][a-z0-9._-]*:[a-z0-9][a-z0-9._-]*$");

    private static final int MAX_KEY_LENGTH = 128;

    /**
     * Access to Discord guild member lists, join/leave events, and member updates.
     */
    public static final MineBridgeCapability GUILD_MEMBERS = of(
            "minebridge:guild_members",
            "Access to guild member join, leave, and update events");

    /**
     * Access to guild text channel message events and message dispatch.
     */
    public static final MineBridgeCapability GUILD_MESSAGES = of(
            "minebridge:guild_messages",
            "Access to guild channel messaging");

    /**
     * Access to message content payloads on Discord message events.
     */
    public static final MineBridgeCapability MESSAGE_CONTENT = of(
            "minebridge:message_content",
            "Access to Discord message text content");

    /**
     * Access to Discord direct message events and dispatch.
     */
    public static final MineBridgeCapability DIRECT_MESSAGES = of(
            "minebridge:direct_messages",
            "Access to direct messaging");

    /**
     * Access to guild voice channel state updates.
     */
    public static final MineBridgeCapability GUILD_VOICE_STATES = of(
            "minebridge:guild_voice_states",
            "Access to guild voice state events");

    /**
     * Support for registering and handling Discord application slash commands.
     */
    public static final MineBridgeCapability SLASH_COMMANDS = of(
            "minebridge:slash_commands",
            "Support for Discord slash commands");

    /**
     * Support for interactive Discord message components (buttons, select menus) and modals.
     */
    public static final MineBridgeCapability INTERACTIVE_COMPONENTS = of(
            "minebridge:interactive_components",
            "Support for Discord buttons, select menus, and modals");

    /**
     * Support for outbound HTTP webhook message delivery.
     */
    public static final MineBridgeCapability WEBHOOKS = of(
            "minebridge:webhooks",
            "Support for Discord webhook delivery");

    /**
     * Support for granting and removing Discord guild roles.
     */
    public static final MineBridgeCapability ROLE_MANAGEMENT = of(
            "minebridge:role_management",
            "Support for Discord guild role management");

    /**
     * Access to Discord guild ban and unban moderation events.
     */
    public static final MineBridgeCapability GUILD_MODERATION = of(
            "minebridge:guild_moderation",
            "Access to Discord guild ban and unban events");

    private final String key;
    private final String description;

    private MineBridgeCapability(String key, String description) {
        this.key = validateKey(key);
        this.description = normalizeOptional(description);
    }

    /**
     * Creates a capability with the given namespaced key and no description.
     *
     * @param key the capability key in {@code namespace:name} format
     * @return the {@link MineBridgeCapability}
     * @throws NullPointerException if {@code key} is {@code null}
     * @throws IllegalArgumentException if {@code key} is invalid or exceeds 128 characters
     */
    public static MineBridgeCapability of(String key) {
        return new MineBridgeCapability(key, null);
    }

    /**
     * Creates a capability with the given namespaced key and optional description.
     *
     * @param key the capability key in {@code namespace:name} format
     * @param description an optional human-readable description, or {@code null}
     * @return the {@link MineBridgeCapability}
     * @throws NullPointerException if {@code key} is {@code null}
     * @throws IllegalArgumentException if {@code key} is invalid or exceeds 128 characters
     */
    public static MineBridgeCapability of(String key, String description) {
        return new MineBridgeCapability(key, description);
    }

    /**
     * Returns the unique namespaced key of this capability.
     *
     * @return the capability key; never {@code null}
     */
    public String getKey() {
        return key;
    }

    /**
     * Returns the optional human-readable description of this capability.
     *
     * @return an {@link Optional} containing the description, or {@link Optional#empty()}
     */
    public Optional<String> getDescription() {
        return Optional.ofNullable(description);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof MineBridgeCapability that)) {
            return false;
        }
        return key.equals(that.key);
    }

    @Override
    public int hashCode() {
        return key.hashCode();
    }

    @Override
    public String toString() {
        return "MineBridgeCapability[key=" + key + "]";
    }

    private static String validateKey(String key) {
        Objects.requireNonNull(key, "capability key must not be null");
        if (key.length() > MAX_KEY_LENGTH || !KEY_PATTERN.matcher(key).matches()) {
            throw new IllegalArgumentException(
                    "Invalid capability key '" + key
                            + "'; expected lowercase namespace:name format (max 128 chars)");
        }
        return key;
    }

    private static String normalizeOptional(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
