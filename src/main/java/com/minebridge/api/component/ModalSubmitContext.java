package com.minebridge.api.component;

import com.minebridge.api.command.DiscordChannel;
import com.minebridge.api.command.DiscordGuild;
import com.minebridge.api.command.DiscordLocale;
import com.minebridge.api.command.IntegrationType;
import com.minebridge.api.command.InteractionActor;
import com.minebridge.api.command.InteractionContext;
import com.minebridge.api.command.InteractionResponder;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

/**
 * Read-only execution context for a Discord modal submission interaction.
 *
 * <p>Modal submissions are independent interactions with their own {@link InteractionResponder}.
 */
public interface ModalSubmitContext {

    /**
     * Returns the positive Discord interaction snowflake ID.
     *
     * @return the interaction ID
     */
    long getInteractionId();

    /**
     * Returns the extension-local modal ID with Core's {@code mb:<extensionId>:} prefix stripped.
     *
     * @return the local modal ID
     */
    String getModalId();

    /**
     * Returns the registered route pattern that matched this modal submission.
     *
     * @return the matched route pattern
     */
    String getMatchedRoute();

    /**
     * Returns an unmodifiable map of submitted field {@code localId} to submitted value,
     * preserving modal field submission order.
     *
     * @return an unmodifiable ordered {@link Map}; never {@code null}
     */
    Map<String, String> getValues();

    /**
     * Returns the submitted string value for {@code fieldId}, if present.
     *
     * @param fieldId the extension-local field ID
     * @return an {@link Optional} containing the submitted value
     */
    Optional<String> getValue(String fieldId);

    /**
     * Returns the Discord installation context for this interaction.
     *
     * @return an {@link Optional} containing the {@link IntegrationType}
     */
    Optional<IntegrationType> getIntegrationType();

    /**
     * Returns the Discord interaction context where the modal was submitted.
     *
     * @return an {@link Optional} containing the {@link InteractionContext}
     */
    Optional<InteractionContext> getInteractionContext();

    /**
     * Returns the invoking actor.
     *
     * @return the {@link InteractionActor}; never {@code null}
     */
    InteractionActor getActor();

    /**
     * Returns the guild where the interaction occurred, if applicable.
     *
     * @return an {@link Optional} containing the {@link DiscordGuild}
     */
    Optional<DiscordGuild> getGuild();

    /**
     * Returns the channel where the interaction occurred, if available.
     *
     * @return an {@link Optional} containing the {@link DiscordChannel}
     */
    Optional<DiscordChannel> getChannel();

    /**
     * Returns the raw Discord locale tag of the invoking user.
     *
     * @return the locale tag
     */
    String getInteractionLocaleTag();

    /**
     * Returns the parsed {@link DiscordLocale} of the invoking user.
     *
     * @return an {@link Optional} containing the {@link DiscordLocale}
     */
    Optional<DiscordLocale> getInteractionLocale();

    /**
     * Returns the raw guild locale tag, if invoked in a guild.
     *
     * @return an {@link Optional} containing the guild locale tag
     */
    Optional<String> getGuildLocaleTag();

    /**
     * Returns the parsed guild {@link DiscordLocale}, if known.
     *
     * @return an {@link Optional} containing the guild {@link DiscordLocale}
     */
    Optional<DiscordLocale> getGuildLocale();

    /**
     * Returns the UTC timestamp when this interaction was created.
     *
     * @return the creation {@link Instant}
     */
    Instant getCreatedAt();

    /**
     * Returns the responder for acknowledging and responding to this submission.
     *
     * @return the {@link InteractionResponder}
     */
    InteractionResponder getResponder();
}
