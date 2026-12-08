package com.minebridge.api.component;

import java.util.concurrent.CompletionStage;

/**
 * Functional handler contract for executing a Discord modal submission interaction.
 */
@FunctionalInterface
public interface ModalSubmitHandler {

    /**
     * Handles a modal submission interaction.
     *
     * @param context the immutable {@link ModalSubmitContext}; never {@code null}
     * @return a {@link CompletionStage} representing asynchronous handler completion
     */
    CompletionStage<Void> handle(ModalSubmitContext context);
}
