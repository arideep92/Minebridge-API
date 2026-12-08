package com.minebridge.api.component;

import java.util.concurrent.CompletionStage;

/**
 * Functional handler contract for executing a Discord button interaction.
 */
@FunctionalInterface
public interface ButtonInteractionHandler {

    /**
     * Handles a button interaction.
     *
     * @param context the immutable {@link ButtonInteractionContext}; never {@code null}
     * @return a {@link CompletionStage} representing asynchronous handler completion
     */
    CompletionStage<Void> handle(ButtonInteractionContext context);
}
