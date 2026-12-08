package com.minebridge.api.component;

import com.minebridge.api.command.DiscordChannel;
import com.minebridge.api.command.DiscordGuild;
import com.minebridge.api.command.DiscordLocale;
import com.minebridge.api.command.IntegrationType;
import com.minebridge.api.command.InteractionActor;
import com.minebridge.api.command.InteractionContext;

import java.time.Instant;
import java.util.Optional;

/**
 * Common read-only execution context for Discord message component interactions
 * (buttons and select menus).
 */
public interface ComponentInteractionContext {

    /**
     * Returns the positive Discord interaction snowflake ID.
     *
     * @return the interaction ID
     */
    long getInteractionId();

    /**
     * Returns the extension-local component ID with Core's {@code mb:<extensionId>:} prefix stripped.
     *
     * @return the local component ID
     */
    String getComponentId();

    /**
     * Returns the registered route pattern that matched this interaction.
     *
     * @return the matched route pattern
     */
    String getMatchedRoute();

    /**
     * Returns the positive snowflake ID of the Discord message containing the component.
     *
     * @return the message ID
     */
    long getMessageId();

    /**
     * Returns the Discord installation context for this interaction.
     *
     * @return an {@link Optional} containing the {@link IntegrationType}
     */
    Optional<IntegrationType> getIntegrationType();

    /**
     * Returns the Discord interaction context where the component was invoked.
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
     * Returns the responder for acknowledging and responding to this interaction.
     *
     * @return the {@link ComponentResponder}
     */
    ComponentResponder getResponder();
}
