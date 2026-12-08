package com.minebridge.api.command;

import java.math.BigInteger;
import java.util.Objects;

/**
 * Immutable {@link BigInteger}-backed Discord permission bitfield.
 *
 * <p>This type models Discord's permission flags (including permissions beyond 32 bits) and
 * serializes to Discord's base-10 string representation for {@code default_member_permissions}.
 * It is independent of Bukkit permissions and LuckPerms.
 */
public final class DiscordPermissions {

    /**
     * Empty permission set ({@code "0"}).
     */
    public static final DiscordPermissions NONE = new DiscordPermissions(BigInteger.ZERO);

    /** Allows creation of instant invites ({@code 1 << 0}). */
    public static final DiscordPermissions CREATE_INSTANT_INVITE = bit(0);
    /** Allows kicking members ({@code 1 << 1}). */
    public static final DiscordPermissions KICK_MEMBERS = bit(1);
    /** Allows banning members ({@code 1 << 2}). */
    public static final DiscordPermissions BAN_MEMBERS = bit(2);
    /** Grants all permissions and bypasses channel overwrites ({@code 1 << 3}). */
    public static final DiscordPermissions ADMINISTRATOR = bit(3);
    /** Allows management and editing of channels ({@code 1 << 4}). */
    public static final DiscordPermissions MANAGE_CHANNELS = bit(4);
    /** Allows management and editing of the guild ({@code 1 << 5}). */
    public static final DiscordPermissions MANAGE_GUILD = bit(5);
    /** Allows adding reactions to messages ({@code 1 << 6}). */
    public static final DiscordPermissions ADD_REACTIONS = bit(6);
    /** Allows viewing audit logs ({@code 1 << 7}). */
    public static final DiscordPermissions VIEW_AUDIT_LOG = bit(7);
    /** Allows using priority speaker in voice channels ({@code 1 << 8}). */
    public static final DiscordPermissions PRIORITY_SPEAKER = bit(8);
    /** Allows video streaming in voice channels ({@code 1 << 9}). */
    public static final DiscordPermissions STREAM = bit(9);
    /** Allows viewing channels ({@code 1 << 10}). */
    public static final DiscordPermissions VIEW_CHANNEL = bit(10);
    /** Allows sending messages in text channels and threads ({@code 1 << 11}). */
    public static final DiscordPermissions SEND_MESSAGES = bit(11);
    /** Allows sending TTS messages ({@code 1 << 12}). */
    public static final DiscordPermissions SEND_TTS_MESSAGES = bit(12);
    /** Allows deleting and pinning messages of other users ({@code 1 << 13}). */
    public static final DiscordPermissions MANAGE_MESSAGES = bit(13);
    /** Allows links sent by the user to auto-embed ({@code 1 << 14}). */
    public static final DiscordPermissions EMBED_LINKS = bit(14);
    /** Allows uploading images and files ({@code 1 << 15}). */
    public static final DiscordPermissions ATTACH_FILES = bit(15);
    /** Allows reading message history ({@code 1 << 16}). */
    public static final DiscordPermissions READ_MESSAGE_HISTORY = bit(16);
    /** Allows mentioning {@code @everyone}, {@code @here}, and all roles ({@code 1 << 17}). */
    public static final DiscordPermissions MENTION_EVERYONE = bit(17);
    /** Allows using custom emojis from other servers ({@code 1 << 18}). */
    public static final DiscordPermissions USE_EXTERNAL_EMOJIS = bit(18);
    /** Allows joining voice channels ({@code 1 << 20}). */
    public static final DiscordPermissions CONNECT = bit(20);
    /** Allows speaking in voice channels ({@code 1 << 21}). */
    public static final DiscordPermissions SPEAK = bit(21);
    /** Allows muting members in voice channels ({@code 1 << 22}). */
    public static final DiscordPermissions MUTE_MEMBERS = bit(22);
    /** Allows deafening members in voice channels ({@code 1 << 23}). */
    public static final DiscordPermissions DEAFEN_MEMBERS = bit(23);
    /** Allows moving members between voice channels ({@code 1 << 24}). */
    public static final DiscordPermissions MOVE_MEMBERS = bit(24);
    /** Allows using voice-activity-detection in voice channels ({@code 1 << 25}). */
    public static final DiscordPermissions USE_VAD = bit(25);
    /** Allows modifying own nickname ({@code 1 << 26}). */
    public static final DiscordPermissions CHANGE_NICKNAME = bit(26);
    /** Allows modifying nicknames of other users ({@code 1 << 27}). */
    public static final DiscordPermissions MANAGE_NICKNAMES = bit(27);
    /** Allows management and editing of roles ({@code 1 << 28}). */
    public static final DiscordPermissions MANAGE_ROLES = bit(28);
    /** Allows management and editing of webhooks ({@code 1 << 29}). */
    public static final DiscordPermissions MANAGE_WEBHOOKS = bit(29);
    /** Allows management of guild emojis, stickers, and soundboard sounds ({@code 1 << 30}). */
    public static final DiscordPermissions MANAGE_GUILD_EXPRESSIONS = bit(30);
    /** Allows using application commands including slash commands ({@code 1 << 31}). */
    public static final DiscordPermissions USE_APPLICATION_COMMANDS = bit(31);
    /** Allows deleting, editing, and archiving threads ({@code 1 << 34}). */
    public static final DiscordPermissions MANAGE_THREADS = bit(34);
    /** Allows creating public and announcement threads ({@code 1 << 35}). */
    public static final DiscordPermissions CREATE_PUBLIC_THREADS = bit(35);
    /** Allows creating private threads ({@code 1 << 36}). */
    public static final DiscordPermissions CREATE_PRIVATE_THREADS = bit(36);
    /** Allows sending messages in threads ({@code 1 << 38}). */
    public static final DiscordPermissions SEND_MESSAGES_IN_THREADS = bit(38);
    /** Allows timing out users ({@code 1 << 40}). */
    public static final DiscordPermissions MODERATE_MEMBERS = bit(40);

    private final BigInteger bitfield;

    private DiscordPermissions(BigInteger bitfield) {
        if (bitfield.signum() < 0) {
            throw new IllegalArgumentException("Discord permission bitfield must be non-negative");
        }
        this.bitfield = bitfield;
    }

    private static DiscordPermissions bit(int bitIndex) {
        return new DiscordPermissions(BigInteger.ONE.shiftLeft(bitIndex));
    }

    /**
     * Creates a {@link DiscordPermissions} instance from a non-negative {@link BigInteger} bitfield.
     *
     * @param bitfield the raw permission bitfield
     * @return the {@link DiscordPermissions} instance
     * @throws NullPointerException if {@code bitfield} is {@code null}
     * @throws IllegalArgumentException if {@code bitfield} is negative
     */
    public static DiscordPermissions fromBigInteger(BigInteger bitfield) {
        Objects.requireNonNull(bitfield, "bitfield must not be null");
        return bitfield.equals(BigInteger.ZERO) ? NONE : new DiscordPermissions(bitfield);
    }

    /**
     * Parses a {@link DiscordPermissions} instance from Discord's base-10 decimal string format.
     *
     * @param decimalBitfield the non-negative decimal string (for example {@code "0"} or {@code "8"})
     * @return the {@link DiscordPermissions} instance
     * @throws NullPointerException if {@code decimalBitfield} is {@code null}
     * @throws IllegalArgumentException if {@code decimalBitfield} is blank, not base-10, or negative
     */
    public static DiscordPermissions fromDecimalString(String decimalBitfield) {
        Objects.requireNonNull(decimalBitfield, "decimalBitfield must not be null");
        String trimmed = decimalBitfield.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("decimalBitfield must not be blank");
        }
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c < '0' || c > '9') {
                throw new IllegalArgumentException(
                        "Invalid decimal permission bitfield: '" + decimalBitfield + "'");
            }
        }
        return fromBigInteger(new BigInteger(trimmed, 10));
    }

    /**
     * Combines multiple permission sets via bitwise OR.
     *
     * @param permissions the permission sets to combine
     * @return the combined {@link DiscordPermissions}
     * @throws NullPointerException if {@code permissions} or any element is {@code null}
     */
    public static DiscordPermissions of(DiscordPermissions... permissions) {
        Objects.requireNonNull(permissions, "permissions must not be null");
        BigInteger combined = BigInteger.ZERO;
        for (DiscordPermissions permission : permissions) {
            Objects.requireNonNull(permission, "permission element must not be null");
            combined = combined.or(permission.bitfield);
        }
        return fromBigInteger(combined);
    }

    /**
     * Returns the underlying non-negative {@link BigInteger} bitfield.
     *
     * @return the bitfield; never {@code null}
     */
    public BigInteger toBigInteger() {
        return bitfield;
    }

    /**
     * Returns the base-10 decimal string representation required by Discord's REST API.
     *
     * @return the decimal bitfield string; never {@code null}
     */
    public String toDecimalString() {
        return bitfield.toString(10);
    }

    /**
     * Returns a new {@link DiscordPermissions} with all bits from {@code other} added.
     *
     * @param other the permissions to add
     * @return the combined permissions
     * @throws NullPointerException if {@code other} is {@code null}
     */
    public DiscordPermissions with(DiscordPermissions other) {
        Objects.requireNonNull(other, "other must not be null");
        return fromBigInteger(this.bitfield.or(other.bitfield));
    }

    /**
     * Returns a new {@link DiscordPermissions} with all bits from {@code other} cleared.
     *
     * @param other the permissions to remove
     * @return the resulting permissions
     * @throws NullPointerException if {@code other} is {@code null}
     */
    public DiscordPermissions without(DiscordPermissions other) {
        Objects.requireNonNull(other, "other must not be null");
        return fromBigInteger(this.bitfield.andNot(other.bitfield));
    }

    /**
     * Returns whether this bitfield contains all bits set in {@code required}.
     *
     * @param required the permissions to check
     * @return {@code true} if all required permission bits are present
     * @throws NullPointerException if {@code required} is {@code null}
     */
    public boolean has(DiscordPermissions required) {
        Objects.requireNonNull(required, "required must not be null");
        return this.bitfield.and(required.bitfield).equals(required.bitfield);
    }

    /**
     * Returns whether no permission bits are set ({@code "0"}).
     *
     * @return {@code true} if the bitfield equals zero
     */
    public boolean isEmpty() {
        return bitfield.equals(BigInteger.ZERO);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof DiscordPermissions that)) {
            return false;
        }
        return bitfield.equals(that.bitfield);
    }

    @Override
    public int hashCode() {
        return bitfield.hashCode();
    }

    @Override
    public String toString() {
        return "DiscordPermissions[" + toDecimalString() + "]";
    }
}
