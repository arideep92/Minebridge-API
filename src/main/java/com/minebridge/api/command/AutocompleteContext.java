package com.minebridge.api.command;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Read-only context for a Discord slash command autocomplete interaction.
 *
 * <p>This type is intentionally separate from {@link SlashCommandContext} so autocomplete
 * interactions cannot be confused with full command executions.
 */
public interface AutocompleteContext {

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
     * Returns the subcommand group name if this autocomplete targets a grouped subcommand.
     *
     * @return an {@link Optional} containing the subcommand group name
     */
    Optional<String> getSubcommandGroup();

    /**
     * Returns the subcommand name if this autocomplete targets a subcommand.
     *
     * @return an {@link Optional} containing the subcommand name
     */
    Optional<String> getSubcommandName();

    /**
     * Returns the registration {@link CommandScope} of the target command.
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
     * Returns the Discord interaction context ({@code contexts}) where this autocomplete was
     * triggered, if provided.
     *
     * @return an {@link Optional} containing the {@link InteractionContext}
     */
    Optional<InteractionContext> getInteractionContext();

    /**
     * Returns the {@link InteractionActor} who triggered autocomplete.
     *
     * @return the invoking actor; never {@code null}
     */
    InteractionActor getActor();

    /**
     * Returns the {@link DiscordGuild} where autocomplete was triggered, or
     * {@link Optional#empty()} in DMs or when guild metadata is unavailable.
     *
     * @return an {@link Optional} containing the guild snapshot
     */
    Optional<DiscordGuild> getGuild();

    /**
     * Returns the {@link DiscordChannel} where autocomplete was triggered, or
     * {@link Optional#empty()} when channel metadata is unavailable.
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
     * Returns the {@link AutocompleteResponder} for returning autocomplete suggestions.
     *
     * @return the autocomplete responder; never {@code null}
     */
    AutocompleteResponder getResponder();

    /**
     * Returns the currently focused option and its typed partial value.
     *
     * @return the {@link FocusedOptionValue}; never {@code null}
     */
    FocusedOptionValue getFocusedOption();

    /**
     * Returns an immutable map of other already-entered option values keyed by option name,
     * <strong>excluding</strong> the focused option returned by {@link #getFocusedOption()}.
     *
     * @return an unmodifiable map of non-focused entered options; never {@code null}
     */
    Map<String, CommandOptionValue> getEnteredOptions();

    /**
     * Returns a non-focused entered option value by name, or {@link Optional#empty()} if absent.
     *
     * @param name the option name
     * @return an {@link Optional} containing the {@link CommandOptionValue}
     * @throws NullPointerException if {@code name} is {@code null}
     */
    default Optional<CommandOptionValue> getEnteredOption(String name) {
        Objects.requireNonNull(name, "option name must not be null");
        return Optional.ofNullable(getEnteredOptions().get(name));
    }
}
