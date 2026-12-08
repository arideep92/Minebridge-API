package com.minebridge.api.component;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;

/**
 * Immutable representation of a Discord Unicode or custom guild emoji for buttons and
 * string select options.
 */
public final class DiscordEmoji {

    private final String name;
    private final Long customId;
    private final boolean animated;

    private DiscordEmoji(String name, Long customId, boolean animated) {
        this.name = Objects.requireNonNull(name, "emoji name must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("emoji name must not be blank");
        }
        this.customId = customId;
        this.animated = animated;
    }

    /**
     * Creates a Unicode emoji (e.g., {@code "✅"}).
     *
     * @param unicode the non-blank Unicode emoji string
     * @return the constructed {@link DiscordEmoji}
     */
    public static DiscordEmoji unicode(String unicode) {
        return new DiscordEmoji(unicode, null, false);
    }

    /**
     * Creates a custom Discord emoji.
     *
     * @param id positive Discord emoji snowflake ID
     * @param name non-blank emoji name
     * @param animated whether the custom emoji is animated
     * @return the constructed {@link DiscordEmoji}
     */
    public static DiscordEmoji custom(long id, String name, boolean animated) {
        ComponentValidation.validatePositiveSnowflake(id, "emoji id");
        return new DiscordEmoji(name, id, animated);
    }

    /**
     * Returns the Unicode representation (for standard emojis) or custom emoji name.
     *
     * @return the emoji name/unicode string; never {@code null}
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the custom Discord snowflake ID, or empty if this is a Unicode emoji.
     *
     * @return an {@link OptionalLong} containing the custom emoji ID
     */
    public OptionalLong getCustomId() {
        return customId != null ? OptionalLong.of(customId) : OptionalLong.empty();
    }

    /**
     * Returns whether this emoji is a custom Discord emoji.
     *
     * @return {@code true} if custom; {@code false} if Unicode
     */
    public boolean isCustom() {
        return customId != null;
    }

    /**
     * Returns whether this custom emoji is animated (always {@code false} for Unicode emojis).
     *
     * @return {@code true} if animated
     */
    public boolean isAnimated() {
        return animated;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof DiscordEmoji that)) {
            return false;
        }
        return animated == that.animated
                && name.equals(that.name)
                && Objects.equals(customId, that.customId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, customId, animated);
    }

    @Override
    public String toString() {
        return customId != null
                ? "DiscordEmoji[customId=" + customId + ", name=" + name + ", animated=" + animated + "]"
                : "DiscordEmoji[unicode=" + name + "]";
    }
}
