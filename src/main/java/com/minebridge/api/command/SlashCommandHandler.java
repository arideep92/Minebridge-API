package com.minebridge.api.command;

import java.util.concurrent.CompletionStage;

/**
 * Functional handler contract for executing a Discord slash command or subcommand.
 *
 * <h2>Execution &amp; Delivery Semantics</h2>
 * <ul>
 *   <li>{@code MineBridge-Core} dispatches invocations onto a Core-managed executor off JDA
 *       callback threads, invoking the handler at most once per interaction.</li>
 *   <li>Completion of the returned {@link CompletionStage} signals logical handler completion,
 *       not guaranteed Discord REST delivery.</li>
 *   <li>If a handler throws synchronously, returns {@code null}, or completes exceptionally:
 *       Core sends an {@link ResponseVisibility#EPHEMERAL} fallback reply only when
 *       {@link AcknowledgementState#PENDING} and {@link AckDeadlineState#WITHIN_DEADLINE},
 *       or calls {@link InteractionResponder#editOriginal(CommandReply)} when in a deferred
 *       state with {@link TokenState#ACTIVE}. No fallback is attempted while
 *       {@link AcknowledgementState#INITIAL_ACK_IN_FLIGHT}, {@link AcknowledgementState#REPLIED},
 *       {@link AcknowledgementState#DELETED}, {@link AcknowledgementState#UNCERTAIN}, or expired.</li>
 *   <li>Any cancellation of a returned {@link CompletionStage} is best-effort only; arbitrary
 *       handler code and already-dispatched Discord requests cannot be guaranteed to stop.</li>
 * </ul>
 */
@FunctionalInterface
public interface SlashCommandHandler {

    /**
     * Handles a slash command interaction.
     *
     * @param context the immutable {@link SlashCommandContext}; never {@code null}
     * @return a {@link CompletionStage} representing asynchronous handler completion
     */
    CompletionStage<Void> handle(SlashCommandContext context);
}
