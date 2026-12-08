package com.minebridge.api.command;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Immutable representation of a Discord channel type.
 *
 * <p>Known Discord channel types are exposed as constants. Unknown or future numeric channel
 * type IDs can be constructed via {@link #of(int)} without failing enum deserialization,
 * preserving forward compatibility.
 *
 * @see <a href="https://discord.com/developers/docs/resources/channel#channel-object-channel-types">Discord Channel Types</a>
 */
public final class DiscordChannelType {

    private static final Map<Integer, DiscordChannelType> KNOWN_BY_ID = new HashMap<>();

    /** Text channel within a guild ({@code 0}). */
    public static final DiscordChannelType GUILD_TEXT = register(0, "GUILD_TEXT");
    /** Direct message between users ({@code 1}). */
    public static final DiscordChannelType DM = register(1, "DM");
    /** Voice channel within a guild ({@code 2}). */
    public static final DiscordChannelType GUILD_VOICE = register(2, "GUILD_VOICE");
    /** Direct message between multiple users ({@code 3}). */
    public static final DiscordChannelType GROUP_DM = register(3, "GROUP_DM");
    /** Organizational category containing up to 50 channels ({@code 4}). */
    public static final DiscordChannelType GUILD_CATEGORY = register(4, "GUILD_CATEGORY");
    /** Announcement channel that users can follow ({@code 5}). */
    public static final DiscordChannelType GUILD_ANNOUNCEMENT = register(5, "GUILD_ANNOUNCEMENT");
    /** Temporary sub-channel within a {@link #GUILD_ANNOUNCEMENT} channel ({@code 10}). */
    public static final DiscordChannelType ANNOUNCEMENT_THREAD = register(10, "ANNOUNCEMENT_THREAD");
    /** Temporary sub-channel within a {@link #GUILD_TEXT} or {@link #GUILD_FORUM} channel ({@code 11}). */
    public static final DiscordChannelType PUBLIC_THREAD = register(11, "PUBLIC_THREAD");
    /** Temporary invite-only sub-channel within a {@link #GUILD_TEXT} channel ({@code 12}). */
    public static final DiscordChannelType PRIVATE_THREAD = register(12, "PRIVATE_THREAD");
    /** Voice channel for hosting events with an audience ({@code 13}). */
    public static final DiscordChannelType GUILD_STAGE_VOICE = register(13, "GUILD_STAGE_VOICE");
    /** Channel in a hub containing listed servers ({@code 14}). */
    public static final DiscordChannelType GUILD_DIRECTORY = register(14, "GUILD_DIRECTORY");
    /** Channel that can only contain threads ({@code 15}). */
    public static final DiscordChannelType GUILD_FORUM = register(15, "GUILD_FORUM");
    /** Channel that can only contain media threads ({@code 16}). */
    public static final DiscordChannelType GUILD_MEDIA = register(16, "GUILD_MEDIA");

    private static final Map<Integer, DiscordChannelType> KNOWN_VIEW =
            Collections.unmodifiableMap(new HashMap<>(KNOWN_BY_ID));

    private final int id;
    private final String name;

    private DiscordChannelType(int id, String name) {
        this.id = id;
        this.name = name;
    }

    private static DiscordChannelType register(int id, String name) {
        DiscordChannelType type = new DiscordChannelType(id, name);
        KNOWN_BY_ID.put(id, type);
        return type;
    }

    /**
     * Returns the {@link DiscordChannelType} for the given Discord numeric channel type ID.
     *
     * <p>If {@code id} matches a known constant, that constant is returned; otherwise an
     * unnamed instance wrapping {@code id} is returned for forward compatibility.
     *
     * @param id Discord's numeric channel type identifier
     * @return the corresponding {@link DiscordChannelType}; never {@code null}
     */
    public static DiscordChannelType of(int id) {
        DiscordChannelType known = KNOWN_VIEW.get(id);
        return known != null ? known : new DiscordChannelType(id, null);
    }

    /**
     * Returns Discord's numeric channel type ID.
     *
     * @return the numeric channel type ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the symbolic name for known channel types, or {@link Optional#empty()} for
     * unknown/future channel type IDs.
     *
     * @return an {@link Optional} containing the constant name
     */
    public Optional<String> getName() {
        return Optional.ofNullable(name);
    }

    /**
     * Returns whether this channel type is one of the known constants defined by this API version.
     *
     * @return {@code true} if known, {@code false} if constructed from an unknown ID
     */
    public boolean isKnown() {
        return name != null;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof DiscordChannelType that)) {
            return false;
        }
        return this.id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return name != null
                ? "DiscordChannelType[" + name + "(" + id + ")]"
                : "DiscordChannelType[UNKNOWN(" + id + ")]";
    }
}
