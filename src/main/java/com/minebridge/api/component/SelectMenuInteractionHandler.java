package com.minebridge.api.component;

import java.util.concurrent.CompletionStage;

/**
 * Functional handler contract for executing a Discord select menu interaction.
 */
@FunctionalInterface
public interface SelectMenuInteractionHandler {

    /**
     * Handles a select menu interaction.
     *
     * @param context the immutable {@link SelectMenuInteractionContext}; never {@code null}
     * @return a {@link CompletionStage} representing asynchronous handler completion
     */
    CompletionStage<Void> handle(SelectMenuInteractionContext context);
}
