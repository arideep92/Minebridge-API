package com.minebridge.api.command;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalLong;

/**
 * Read-only execution context for a Discord slash command interaction.
 *
 * <p>Implementations are supplied by {@code MineBridge-Core} and must expose immutable
 * snapshots of interaction metadata, actor identity, and parsed option values.
 */
public interface SlashCommandContext {

    /**
     * Returns the positive Discord interaction snowflake ID.
     *
     * @return the interaction ID
     */
    long getInteractionId();

    /**
     * Returns the top-level slash command name.
     *
     * @return the command name; never {@code null}
     */
    String getCommandName();

    /**
     * Returns the subcommand group name if this invocation targeted a grouped subcommand.
     *
     * @return an {@link Optional} containing the subcommand group name
     */
    Optional<String> getSubcommandGroup();

    /**
     * Returns the subcommand name if this invocation targeted a subcommand.
     *
     * @return an {@link Optional} containing the subcommand name
     */
    Optional<String> getSubcommandName();

    /**
     * Returns the registration {@link CommandScope} of the invoked command.
     *
     * @return the command scope; never {@code null}
     */
    CommandScope getScope();

    /**
     * Returns the Discord installation context ({@code integration_types}) for this interaction,
     * if provided.
     *
     * @return an {@link Optional} containing the {@link IntegrationType}
     */
    Optional<IntegrationType> getIntegrationType();

    /**
     * Returns the Discord interaction context ({@code contexts}) where this command was invoked,
     * if provided.
     *
     * @return an {@link Optional} containing the {@link InteractionContext}
     */
    Optional<InteractionContext> getInteractionContext();

    /**
     * Returns the {@link InteractionActor} who invoked the command.
     *
     * @return the invoking actor; never {@code null}
     */
    InteractionActor getActor();

    /**
     * Returns the {@link DiscordGuild} where the interaction occurred, or {@link Optional#empty()}
     * in DMs or when guild metadata is unavailable.
     *
     * @return an {@link Optional} containing the guild snapshot
     */
    Optional<DiscordGuild> getGuild();

    /**
     * Returns the {@link DiscordChannel} where the interaction occurred, or {@link Optional#empty()}
     * when channel metadata is unavailable.
     *
     * @return an {@link Optional} containing the channel snapshot
     */
    Optional<DiscordChannel> getChannel();

    /**
     * Returns the raw Discord locale tag of the invoking user.
     *
     * @return the interaction locale tag; never {@code null}
     */
    String getInteractionLocaleTag();

    /**
     * Returns the parsed {@link DiscordLocale} of the invoking user, or {@link Optional#empty()}
     * if the tag is not yet represented in {@link DiscordLocale}.
     *
     * @return an {@link Optional} containing the known {@link DiscordLocale}
     */
    Optional<DiscordLocale> getInteractionLocale();

    /**
     * Returns the raw Discord locale tag of the guild, if invoked in a guild.
     *
     * @return an {@link Optional} containing the guild locale tag
     */
    Optional<String> getGuildLocaleTag();

    /**
     * Returns the parsed {@link DiscordLocale} of the guild, if available and known.
     *
     * @return an {@link Optional} containing the known guild {@link DiscordLocale}
     */
    Optional<DiscordLocale> getGuildLocale();

    /**
     * Returns the creation timestamp of this interaction.
     *
     * @return the interaction creation {@link Instant}; never {@code null}
     */
    Instant getCreatedAt();

    /**
     * Returns the {@link InteractionResponder} for acknowledging and replying to this
     * interaction.
     *
     * @return the interaction responder; never {@code null}
     */
    InteractionResponder getResponder();

    /**
     * Returns an immutable map of all provided option values keyed by option name.
     *
     * @return an unmodifiable map of option values; never {@code null}
     */
    Map<String, CommandOptionValue> getOptions();

    /**
     * Returns the option value for {@code name}, or {@link Optional#empty()} if absent.
     *
     * @param name the option name
     * @return an {@link Optional} containing the {@link CommandOptionValue}
     * @throws NullPointerException if {@code name} is {@code null}
     */
    default Optional<CommandOptionValue> getOption(String name) {
        Objects.requireNonNull(name, "option name must not be null");
        return Optional.ofNullable(getOptions().get(name));
    }

    /**
     * Returns a {@link CommandOptionType#STRING} option value.
     *
     * @param name the option name
     * @return the string value, or {@link Optional#empty()} if absent
     * @throws IllegalArgumentException if the option is present with a different type
     */
    default Optional<String> getStringOption(String name) {
        Optional<CommandOptionValue> opt = getOption(name);
        if (opt.isEmpty()) {
            return Optional.empty();
        }
        if (opt.get() instanceof CommandOptionValue.StringValue sv) {
            return Optional.of(sv.value());
        }
        throw wrongType(name, CommandOptionType.STRING, opt.get().type());
    }

    /**
     * Returns a {@link CommandOptionType#INTEGER} option value.
     *
     * @param name the option name
     * @return the integer value, or {@link OptionalLong#empty()} if absent
     * @throws IllegalArgumentException if the option is present with a different type
     */
    default OptionalLong getIntegerOption(String name) {
        Optional<CommandOptionValue> opt = getOption(name);
        if (opt.isEmpty()) {
            return OptionalLong.empty();
        }
        if (opt.get() instanceof CommandOptionValue.IntegerValue iv) {
            return OptionalLong.of(iv.value());
        }
        throw wrongType(name, CommandOptionType.INTEGER, opt.get().type());
    }

    /**
     * Returns a {@link CommandOptionType#NUMBER} option value.
     *
     * @param name the option name
     * @return the number value, or {@link OptionalDouble#empty()} if absent
     * @throws IllegalArgumentException if the option is present with a different type
     */
    default OptionalDouble getNumberOption(String name) {
        Optional<CommandOptionValue> opt = getOption(name);
        if (opt.isEmpty()) {
            return OptionalDouble.empty();
        }
        if (opt.get() instanceof CommandOptionValue.NumberValue nv) {
            return OptionalDouble.of(nv.value());
        }
        throw wrongType(name, CommandOptionType.NUMBER, opt.get().type());
    }

    /**
     * Returns a {@link CommandOptionType#BOOLEAN} option value.
     *
     * @param name the option name
     * @return the boolean value, or {@link Optional#empty()} if absent
     * @throws IllegalArgumentException if the option is present with a different type
     */
    default Optional<Boolean> getBooleanOption(String name) {
        Optional<CommandOptionValue> opt = getOption(name);
        if (opt.isEmpty()) {
            return Optional.empty();
        }
        if (opt.get() instanceof CommandOptionValue.BooleanValue bv) {
            return Optional.of(bv.value());
        }
        throw wrongType(name, CommandOptionType.BOOLEAN, opt.get().type());
    }

    /**
     * Returns a {@link CommandOptionType#USER} option value.
     *
     * @param name the option name
     * @return the {@link CommandOptionValue.UserValue}, or {@link Optional#empty()} if absent
     * @throws IllegalArgumentException if the option is present with a different type
     */
    default Optional<CommandOptionValue.UserValue> getUserOption(String name) {
        Optional<CommandOptionValue> opt = getOption(name);
        if (opt.isEmpty()) {
            return Optional.empty();
        }
        if (opt.get() instanceof CommandOptionValue.UserValue uv) {
            return Optional.of(uv);
        }
        throw wrongType(name, CommandOptionType.USER, opt.get().type());
    }

    /**
     * Returns a {@link CommandOptionType#CHANNEL} option value.
     *
     * @param name the option name
     * @return the {@link CommandOptionValue.ChannelValue}, or {@link Optional#empty()} if absent
     * @throws IllegalArgumentException if the option is present with a different type
     */
    default Optional<CommandOptionValue.ChannelValue> getChannelOption(String name) {
        Optional<CommandOptionValue> opt = getOption(name);
        if (opt.isEmpty()) {
            return Optional.empty();
        }
        if (opt.get() instanceof CommandOptionValue.ChannelValue cv) {
            return Optional.of(cv);
        }
        throw wrongType(name, CommandOptionType.CHANNEL, opt.get().type());
    }

    /**
     * Returns a {@link CommandOptionType#ROLE} option value.
     *
     * @param name the option name
     * @return the {@link CommandOptionValue.RoleValue}, or {@link Optional#empty()} if absent
     * @throws IllegalArgumentException if the option is present with a different type
     */
    default Optional<CommandOptionValue.RoleValue> getRoleOption(String name) {
        Optional<CommandOptionValue> opt = getOption(name);
        if (opt.isEmpty()) {
            return Optional.empty();
        }
        if (opt.get() instanceof CommandOptionValue.RoleValue rv) {
            return Optional.of(rv);
        }
        throw wrongType(name, CommandOptionType.ROLE, opt.get().type());
    }

    /**
     * Returns a {@link CommandOptionType#MENTIONABLE} option value.
     *
     * @param name the option name
     * @return the {@link CommandOptionValue.MentionableValue}, or {@link Optional#empty()} if absent
     * @throws IllegalArgumentException if the option is present with a different type
     */
    default Optional<CommandOptionValue.MentionableValue> getMentionableOption(String name) {
        Optional<CommandOptionValue> opt = getOption(name);
        if (opt.isEmpty()) {
            return Optional.empty();
        }
        if (opt.get() instanceof CommandOptionValue.MentionableValue mv) {
            return Optional.of(mv);
        }
        throw wrongType(name, CommandOptionType.MENTIONABLE, opt.get().type());
    }

    /**
     * Returns a {@link CommandOptionType#ATTACHMENT} option value.
     *
     * @param name the option name
     * @return the {@link DiscordAttachment}, or {@link Optional#empty()} if absent
     * @throws IllegalArgumentException if the option is present with a different type
     */
    default Optional<DiscordAttachment> getAttachmentOption(String name) {
        Optional<CommandOptionValue> opt = getOption(name);
        if (opt.isEmpty()) {
            return Optional.empty();
        }
        if (opt.get() instanceof CommandOptionValue.AttachmentValue av) {
            return Optional.of(av.attachment());
        }
        throw wrongType(name, CommandOptionType.ATTACHMENT, opt.get().type());
    }

    private static IllegalArgumentException wrongType(
            String name, CommandOptionType expected, CommandOptionType actual) {
        return new IllegalArgumentException(
                "Option '" + name + "' has type " + actual + ", expected " + expected);
    }
}
