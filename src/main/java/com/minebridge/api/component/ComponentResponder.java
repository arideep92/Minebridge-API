package com.minebridge.api.component;

import com.minebridge.api.command.AckDeadlineState;
import com.minebridge.api.command.AcknowledgementState;
import com.minebridge.api.command.CommandReply;
import com.minebridge.api.command.InteractionDeliveryException;
import com.minebridge.api.command.InteractionResponder;

import java.util.concurrent.CompletionStage;

/**
 * Asynchronous responder contract for Discord message component interactions (buttons and
 * select menus), extending {@link InteractionResponder} with deferred message updates and
 * modal presentation.
 */
public interface ComponentResponder extends InteractionResponder {

    /**
     * Acknowledges a component interaction without creating a new "thinking..." message,
     * keeping the original message intact for subsequent {@link #editOriginal(CommandReply)},
     * {@link #deleteOriginal()}, or {@link #sendFollowup} calls.
     *
     * @return a {@link CompletionStage} completing normally on Discord confirmation, or
     *         exceptionally with {@link InteractionDeliveryException}
     * @throws IllegalStateException if not in {@link AcknowledgementState#PENDING},
     *         {@link AckDeadlineState#DEADLINE_ELAPSED}, or token expired
     */
    CompletionStage<Void> deferEdit();

    /**
     * Displays a modal dialog as the initial acknowledgement of a component interaction.
     *
     * <p>Valid only while {@link AcknowledgementState#PENDING} and
     * {@link AckDeadlineState#WITHIN_DEADLINE}. Transitions to
     * {@link AcknowledgementState#MODAL_SHOWN}, which is terminal for this interaction.
     *
     * @param modal the immutable {@link ModalDefinition} to display
     * @return a {@link CompletionStage} completing normally on Discord confirmation, or
     *         exceptionally with {@link InteractionDeliveryException}
     * @throws NullPointerException if {@code modal} is {@code null}
     * @throws IllegalStateException if not in {@link AcknowledgementState#PENDING},
     *         {@link AckDeadlineState#DEADLINE_ELAPSED}, or token expired
     */
    CompletionStage<Void> showModal(ModalDefinition modal);
}
