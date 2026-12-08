package com.minebridge.api.command;

import java.util.Objects;
import java.util.Optional;

/**
 * Type-safe immutable representation of a resolved or partially resolved option value
 * supplied to a slash command.
 */
public sealed interface CommandOptionValue permits
        CommandOptionValue.StringValue,
        CommandOptionValue.IntegerValue,
        CommandOptionValue.NumberValue,
        CommandOptionValue.BooleanValue,
        CommandOptionValue.UserValue,
        CommandOptionValue.ChannelValue,
        CommandOptionValue.RoleValue,
        CommandOptionValue.MentionableValue,
        CommandOptionValue.AttachmentValue {

    /**
     * Returns the option name.
     *
     * @return the option name; never {@code null}
     */
    String name();

    /**
     * Returns the {@link CommandOptionType} of this value.
     *
     * @return the option type; never {@code null}
     */
    CommandOptionType type();

    /**
     * Value for {@link CommandOptionType#STRING} options.
     *
     * @param name option name
     * @param value string value
     */
    record StringValue(String name, String value) implements CommandOptionValue {
        /** Validates option name and string value. */
        public StringValue {
            name = CommandValidation.validateName(name, "option name");
            Objects.requireNonNull(value, "value must not be null");
        }

        @Override
        public CommandOptionType type() {
            return CommandOptionType.STRING;
        }
    }

    /**
     * Value for {@link CommandOptionType#INTEGER} options.
     *
     * @param name option name
     * @param value 53-bit safe integer value
     */
    record IntegerValue(String name, long value) implements CommandOptionValue {
        /** Validates option name and 53-bit safe integer range. */
        public IntegerValue {
            name = CommandValidation.validateName(name, "option name");
            value = CommandValidation.validateSafeInteger(value, "integer option value");
        }

        @Override
        public CommandOptionType type() {
            return CommandOptionType.INTEGER;
        }
    }

    /**
     * Value for {@link CommandOptionType#NUMBER} options.
     *
     * @param name option name
     * @param value finite floating-point value
     */
    record NumberValue(String name, double value) implements CommandOptionValue {
        /** Validates option name and finite number value. */
        public NumberValue {
            name = CommandValidation.validateName(name, "option name");
            value = CommandValidation.validateFiniteNumber(value, "number option value");
        }

        @Override
        public CommandOptionType type() {
            return CommandOptionType.NUMBER;
        }
    }

    /**
     * Value for {@link CommandOptionType#BOOLEAN} options.
     *
     * @param name option name
     * @param value boolean value
     */
    record BooleanValue(String name, boolean value) implements CommandOptionValue {
        /** Validates option name. */
        public BooleanValue {
            name = CommandValidation.validateName(name, "option name");
        }

        @Override
        public CommandOptionType type() {
            return CommandOptionType.BOOLEAN;
        }
    }

    /**
     * Value for {@link CommandOptionType#USER} options, preserving {@code userId} even when
     * the resolved {@link DiscordUser} or {@link DiscordMember} is absent.
     *
     * @param name option name
     * @param userId positive Discord user snowflake ID
     * @param user optional resolved {@link DiscordUser}
     * @param member optional resolved {@link DiscordMember} (requires {@code user} to be present)
     */
    record UserValue(
            String name,
            long userId,
            Optional<DiscordUser> user,
            Optional<DiscordMember> member) implements CommandOptionValue {

        /** Validates user ID, optional DTOs, and member/user identity consistency. */
        public UserValue {
            name = CommandValidation.validateName(name, "option name");
            CommandValidation.validateSnowflakeId(userId, "userId");
            Objects.requireNonNull(user, "user must not be null");
            Objects.requireNonNull(member, "member must not be null");
            if (member.isPresent() && user.isEmpty()) {
                throw new IllegalArgumentException(
                        "DiscordMember cannot be present without a resolved DiscordUser");
            }
            if (user.isPresent() && user.get().id() != userId) {
                throw new IllegalArgumentException(
                        "Resolved DiscordUser id (" + Long.toUnsignedString(user.get().id())
                                + ") does not match userId (" + Long.toUnsignedString(userId) + ")");
            }
        }

        @Override
        public CommandOptionType type() {
            return CommandOptionType.USER;
        }
    }

    /**
     * Value for {@link CommandOptionType#CHANNEL} options, preserving {@code channelId} even
     * when the resolved {@link DiscordChannel} is absent.
     *
     * @param name option name
     * @param channelId positive Discord channel snowflake ID
     * @param channel optional resolved {@link DiscordChannel}
     */
    record ChannelValue(
            String name,
            long channelId,
            Optional<DiscordChannel> channel) implements CommandOptionValue {

        /** Validates channel ID and optional resolved channel identity. */
        public ChannelValue {
            name = CommandValidation.validateName(name, "option name");
            CommandValidation.validateSnowflakeId(channelId, "channelId");
            Objects.requireNonNull(channel, "channel must not be null");
            if (channel.isPresent() && channel.get().id() != channelId) {
                throw new IllegalArgumentException(
                        "Resolved DiscordChannel id (" + Long.toUnsignedString(channel.get().id())
                                + ") does not match channelId (" + Long.toUnsignedString(channelId) + ")");
            }
        }

        @Override
        public CommandOptionType type() {
            return CommandOptionType.CHANNEL;
        }
    }

    /**
     * Value for {@link CommandOptionType#ROLE} options, preserving {@code roleId} even when
     * the resolved {@link DiscordRole} is absent.
     *
     * @param name option name
     * @param roleId positive Discord role snowflake ID
     * @param role optional resolved {@link DiscordRole}
     */
    record RoleValue(
            String name,
            long roleId,
            Optional<DiscordRole> role) implements CommandOptionValue {

        /** Validates role ID and optional resolved role identity. */
        public RoleValue {
            name = CommandValidation.validateName(name, "option name");
            CommandValidation.validateSnowflakeId(roleId, "roleId");
            Objects.requireNonNull(role, "role must not be null");
            if (role.isPresent() && role.get().id() != roleId) {
                throw new IllegalArgumentException(
                        "Resolved DiscordRole id (" + Long.toUnsignedString(role.get().id())
                                + ") does not match roleId (" + Long.toUnsignedString(roleId) + ")");
            }
        }

        @Override
        public CommandOptionType type() {
            return CommandOptionType.ROLE;
        }
    }

    /**
     * Value for {@link CommandOptionType#MENTIONABLE} options, preserving {@code targetId}
     * independently of resolved entities.
     *
     * @param name option name
     * @param targetId positive Discord target snowflake ID
     * @param targetType target entity kind ({@link MentionableTargetType})
     * @param user optional resolved {@link DiscordUser} (only when {@code targetType == USER})
     * @param member optional resolved {@link DiscordMember} (only when {@code targetType == USER} and {@code user} is present)
     * @param role optional resolved {@link DiscordRole} (only when {@code targetType == ROLE})
     */
    record MentionableValue(
            String name,
            long targetId,
            MentionableTargetType targetType,
            Optional<DiscordUser> user,
            Optional<DiscordMember> member,
            Optional<DiscordRole> role) implements CommandOptionValue {

        /** Validates target ID, target type, and resolved entity invariants. */
        public MentionableValue {
            name = CommandValidation.validateName(name, "option name");
            CommandValidation.validateSnowflakeId(targetId, "targetId");
            Objects.requireNonNull(targetType, "targetType must not be null");
            Objects.requireNonNull(user, "user must not be null");
            Objects.requireNonNull(member, "member must not be null");
            Objects.requireNonNull(role, "role must not be null");

            switch (targetType) {
                case USER -> {
                    if (role.isPresent()) {
                        throw new IllegalArgumentException(
                                "Role must be empty when targetType is USER");
                    }
                    if (member.isPresent() && user.isEmpty()) {
                        throw new IllegalArgumentException(
                                "DiscordMember cannot be present without a resolved DiscordUser");
                    }
                    if (user.isPresent() && user.get().id() != targetId) {
                        throw new IllegalArgumentException(
                                "Resolved DiscordUser id (" + Long.toUnsignedString(user.get().id())
                                        + ") does not match targetId (" + Long.toUnsignedString(targetId) + ")");
                    }
                }
                case ROLE -> {
                    if (user.isPresent() || member.isPresent()) {
                        throw new IllegalArgumentException(
                                "User and member must be empty when targetType is ROLE");
                    }
                    if (role.isPresent() && role.get().id() != targetId) {
                        throw new IllegalArgumentException(
                                "Resolved DiscordRole id (" + Long.toUnsignedString(role.get().id())
                                        + ") does not match targetId (" + Long.toUnsignedString(targetId) + ")");
                    }
                }
                case UNKNOWN -> {
                    if (user.isPresent() || member.isPresent() || role.isPresent()) {
                        throw new IllegalArgumentException(
                                "User, member, and role must all be empty when targetType is UNKNOWN");
                    }
                }
            }
        }

        @Override
        public CommandOptionType type() {
            return CommandOptionType.MENTIONABLE;
        }
    }

    /**
     * Value for {@link CommandOptionType#ATTACHMENT} options.
     *
     * @param name option name
     * @param attachment resolved {@link DiscordAttachment}
     */
    record AttachmentValue(String name, DiscordAttachment attachment) implements CommandOptionValue {
        /** Validates option name and attachment. */
        public AttachmentValue {
            name = CommandValidation.validateName(name, "option name");
            Objects.requireNonNull(attachment, "attachment must not be null");
        }

        @Override
        public CommandOptionType type() {
            return CommandOptionType.ATTACHMENT;
        }
    }
}
