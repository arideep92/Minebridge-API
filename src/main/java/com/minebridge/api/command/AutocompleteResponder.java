package com.minebridge.api.command;

import java.util.List;
import java.util.concurrent.CompletionStage;

/**
 * Asynchronous responder contract for returning autocomplete suggestions to Discord.
 *
 * <p>Uses the shared {@link AcknowledgementState} enum, restricted to
 * {@link AcknowledgementState#PENDING}, {@link AcknowledgementState#INITIAL_ACK_IN_FLIGHT},
 * {@link AcknowledgementState#REPLIED}, and {@link AcknowledgementState#UNCERTAIN}.
 */
public interface AutocompleteResponder {

    /**
     * Returns the current {@link AcknowledgementState} of this autocomplete interaction.
     *
     * @return the acknowledgement state; never {@code null}
     */
    AcknowledgementState getAcknowledgementState();

    /**
     * Returns the current {@link AckDeadlineState} for the ~3-second autocomplete window.
     *
     * @return the deadline state; never {@code null}
     */
    AckDeadlineState getAckDeadlineState();

    /**
     * Sends 0 to 25 {@link CommandChoice} suggestions matching the focused option's
     * {@link CommandOptionType}.
     *
     * @param choices immutable or mutable list of 0–25 non-null {@link CommandChoice} entries
     * @return a {@link CompletionStage} completing normally on Discord confirmation, or
     *         exceptionally with {@link InteractionDeliveryException}
     * @throws NullPointerException if {@code choices} or any element is {@code null}
     * @throws IllegalArgumentException if {@code choices.size() > 25} or any choice's
     *         {@link CommandChoice#optionType()} does not match {@link FocusedOptionValue#type()}
     * @throws IllegalStateException if not in {@link AcknowledgementState#PENDING} or
     *         {@link AckDeadlineState#DEADLINE_ELAPSED}
     */
    CompletionStage<Void> respond(List<CommandChoice> choices);
}
