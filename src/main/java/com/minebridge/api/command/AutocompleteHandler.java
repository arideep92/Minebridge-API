package com.minebridge.api.command;

import java.util.concurrent.CompletionStage;

/**
 * Functional handler contract for providing dynamic autocomplete suggestions for a
 * {@link CommandOption}.
 *
 * <h2>Execution &amp; Deadline Semantics</h2>
 * <ul>
 *   <li>{@code MineBridge-Core} dispatches invocations off JDA callback threads and reserves
 *       an internal safety margin inside Discord's ~3-second acknowledgement window.</li>
 *   <li>Completion of the returned {@link CompletionStage} signals logical handler completion,
 *       not guaranteed Discord REST delivery.</li>
 *   <li>An empty fallback response is attempted only when
 *       {@link AcknowledgementState#PENDING} and {@link AckDeadlineState#WITHIN_DEADLINE}; never
 *       while {@link AcknowledgementState#INITIAL_ACK_IN_FLIGHT} or after deadline expiry.</li>
 *   <li>Any cancellation of a returned {@link CompletionStage} is best-effort only.</li>
 * </ul>
 */
@FunctionalInterface
public interface AutocompleteHandler {

    /**
     * Handles an autocomplete interaction by responding through
     * {@link AutocompleteContext#getResponder()}.
     *
     * @param context the immutable {@link AutocompleteContext}; never {@code null}
     * @return a {@link CompletionStage} representing asynchronous handler completion
     */
    CompletionStage<Void> handle(AutocompleteContext context);
}
