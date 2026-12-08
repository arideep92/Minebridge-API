package com.minebridge.api.command;

/**
 * Classification of asynchronous interaction delivery failures.
 */
public enum InteractionFailureReason {

    /**
     * Interaction expired (Discord {@code 10062} or local deadline/token expiry at dispatch).
     */
    INTERACTION_EXPIRED,

    /**
     * Discord rejected the request with a definitive API error (such as {@code 400},
     * {@code 10008}, or exhausted {@code 429} rate limits).
     */
    DISCORD_API_ERROR,

    /**
     * Network timeout, connection loss, or {@code 5xx} server error where Discord's state
     * cannot be determined.
     */
    AMBIGUOUS_TRANSPORT_FAILURE,

    /**
     * Internal {@code MineBridge-Core} failure before HTTP dispatch.
     */
    CORE_INTERNAL_ERROR
}
