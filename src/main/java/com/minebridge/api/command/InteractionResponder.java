package com.minebridge.api.command;

import java.util.concurrent.CompletionStage;

/**
 * Asynchronous responder contract for acknowledging and responding to a Discord slash
 * command interaction.
 *
 * <h2>Acknowledgement &amp; Queue Semantics</h2>
 * <ul>
 *   <li>Initial acknowledgement ownership ({@link #reply} / {@link #deferReply}) is claimed
 *       atomically at invocation ({@link AcknowledgementState#PENDING} &rarr;
 *       {@link AcknowledgementState#INITIAL_ACK_IN_FLIGHT}). Concurrent or repeated initial
 *       acknowledgement attempts fail synchronously with {@link IllegalStateException}.</li>
 *   <li>Deferred responses ({@link AcknowledgementState#DEFERRED_PUBLIC} /
 *       {@link AcknowledgementState#DEFERRED_EPHEMERAL}) require {@link #editOriginal(CommandReply)}
 *       to complete before {@link #sendFollowup(CommandReply, ResponseVisibility)} is permitted.</li>
 *   <li>Initial response visibility is locked at acknowledgement and cannot be altered by
 *       {@link #editOriginal(CommandReply)}.</li>
 *   <li>Post-acknowledgement operations are serialized by {@code MineBridge-Core} in FIFO order
 *       per interaction and validated synchronously against projected state, then revalidated
 *       against actual state before HTTP dispatch. Operations invalidated after acceptance
 *       complete their returned {@link CompletionStage} exceptionally.</li>
 *   <li>In {@link AcknowledgementState#UNCERTAIN} + {@link TokenState#BEFORE_ACK}, blind initial
 *       ACK retries and {@link #sendFollowup} are forbidden; only best-effort
 *       {@link #editOriginal(CommandReply)} and {@link #deleteOriginal()} are permitted.</li>
 *   <li>Cancelling a returned {@link CompletionStage} does not cancel an already-dispatched
 *       Discord HTTP request.</li>
 * </ul>
 */
public interface InteractionResponder {

    /**
     * Returns the current {@link AcknowledgementState} of this interaction.
     *
     * @return the acknowledgement state; never {@code null}
     */
    AcknowledgementState getAcknowledgementState();

    /**
     * Returns the current {@link AckDeadlineState} for the ~3-second initial ACK window.
     *
     * @return the deadline state; never {@code null}
     */
    AckDeadlineState getAckDeadlineState();

    /**
     * Returns the current {@link TokenState} of the 15-minute interaction token.
     *
     * @return the token state; never {@code null}
     */
    TokenState getTokenState();

    /**
     * Sends an immediate initial reply to the interaction.
     *
     * @param reply the immutable {@link CommandReply} payload
     * @param visibility the {@link ResponseVisibility} for the initial response
     * @return a {@link CompletionStage} completing normally on Discord confirmation, or
     *         exceptionally with {@link InteractionDeliveryException}
     * @throws NullPointerException if {@code reply} or {@code visibility} is {@code null}
     * @throws IllegalStateException if not in {@link AcknowledgementState#PENDING},
     *         {@link AckDeadlineState#DEADLINE_ELAPSED}, or token expired
     */
    CompletionStage<Void> reply(CommandReply reply, ResponseVisibility visibility);

    /**
     * Sends an immediate deferred ("thinking...") acknowledgement, locking the response
     * visibility for subsequent {@link #editOriginal(CommandReply)} calls.
     *
     * @param visibility the {@link ResponseVisibility} to lock for the deferred response
     * @return a {@link CompletionStage} completing normally on Discord confirmation, or
     *         exceptionally with {@link InteractionDeliveryException}
     * @throws NullPointerException if {@code visibility} is {@code null}
     * @throws IllegalStateException if not in {@link AcknowledgementState#PENDING},
     *         {@link AckDeadlineState#DEADLINE_ELAPSED}, or token expired
     */
    CompletionStage<Void> deferReply(ResponseVisibility visibility);

    /**
     * Edits the original interaction response (or completes a deferred response).
     *
     * <p>Permitted repeatedly in {@link AcknowledgementState#DEFERRED_PUBLIC},
     * {@link AcknowledgementState#DEFERRED_EPHEMERAL}, and {@link AcknowledgementState#REPLIED}
     * while {@link TokenState#ACTIVE}, and as a best-effort recovery attempt in
     * {@link AcknowledgementState#UNCERTAIN}.
     *
     * @param reply the updated {@link CommandReply} payload
     * @return a {@link CompletionStage} completing normally on Discord confirmation, or
     *         exceptionally with {@link InteractionDeliveryException} or {@link IllegalStateException}
     * @throws NullPointerException if {@code reply} is {@code null}
     * @throws IllegalStateException if projected state or token state forbids editing
     */
    CompletionStage<Void> editOriginal(CommandReply reply);

    /**
     * Deletes the original interaction response.
     *
     * @return a {@link CompletionStage} completing normally on Discord confirmation, or
     *         exceptionally with {@link InteractionDeliveryException} or {@link IllegalStateException}
     * @throws IllegalStateException if projected state is already {@link AcknowledgementState#DELETED},
     *         not yet acknowledged, or token expired
     */
    CompletionStage<Void> deleteOriginal();

    /**
     * Sends a new follow-up message with an independently selectable {@link ResponseVisibility}.
     *
     * <p>Forbidden while {@link AcknowledgementState} is {@code DEFERRED_*} or {@code UNCERTAIN}.
     *
     * @param reply the {@link CommandReply} payload
     * @param visibility the {@link ResponseVisibility} for this follow-up message
     * @return a {@link CompletionStage} completing normally on Discord confirmation, or
     *         exceptionally with {@link InteractionDeliveryException} or {@link IllegalStateException}
     * @throws NullPointerException if {@code reply} or {@code visibility} is {@code null}
     * @throws IllegalStateException if projected state is not {@link AcknowledgementState#REPLIED}
     *         or {@link AcknowledgementState#DELETED}, or {@link TokenState} is not {@link TokenState#ACTIVE}
     */
    CompletionStage<Void> sendFollowup(CommandReply reply, ResponseVisibility visibility);
}
