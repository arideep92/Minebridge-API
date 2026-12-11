package com.minebridge.api.command;

/**
 * Classification of asynchronous interaction delivery failures.
 *
 * <h2>Classification Rules</h2>
 * <ul>
 *   <li>{@link #INTERACTION_EXPIRED} — Discord {@code 10062} or local deadline/token expiry.
 *       The interaction is permanently undeliverable.</li>
 *   <li>{@link #DISCORD_API_ERROR} — Discord returned a definitive non-rate-limit,
 *       non-permission API rejection (such as {@code 400} or {@code 10008}).</li>
 *   <li>{@link #RATE_LIMITED} — Discord or Core's own rate limiter throttled the request
 *       (HTTP {@code 429}, {@code 20028}/{@code 20029}/slowmode, or
 *       {@code RateLimitedException}). Temporary and generally retryable, but never
 *       retried automatically for interaction acknowledgements.</li>
 *   <li>{@link #PERMISSION_OR_ACCESS_FAILURE} — Discord rejected the request because the bot
 *       lacks the required permission or access (HTTP {@code 403}, {@code 50013},
 *       {@code 50001}, or {@code PermissionException}). Not retryable.</li>
 *   <li>{@link #NETWORK_OR_TRANSPORT_FAILURE} — Connection-level failure before any HTTP
 *       status was received (DNS, connect/read timeout, TLS, socket reset, or a cancelled
 *       request). Discord's state is unknown.</li>
 *   <li>{@link #AMBIGUOUS_TRANSPORT_FAILURE} — A {@code 5xx} server error or an otherwise
 *       unclassifiable outcome where Discord's state cannot be determined. Never retried.</li>
 *   <li>{@link #CORE_INTERNAL_ERROR} — Internal {@code MineBridge-Core} failure before or
 *       during HTTP dispatch, unrelated to Discord's response.</li>
 * </ul>
 */
public enum InteractionFailureReason {

    /**
     * Interaction expired (Discord {@code 10062} or local deadline/token expiry at dispatch).
     */
    INTERACTION_EXPIRED,

    /**
     * Discord rejected the request with a definitive API error (such as {@code 400}, or
     * {@code 10008}). Excludes rate limiting and permission/access failures, which have
     * their own classifications.
     */
    DISCORD_API_ERROR,

    /**
     * Discord or Core's rate limiter throttled the request (HTTP {@code 429}, Discord
     * {@code 20028}/{@code 20029}/slowmode, or JDA {@code RateLimitedException}).
     */
    RATE_LIMITED,

    /**
     * Discord rejected the request because the bot lacks the required permission or access
     * (HTTP {@code 403}, Discord {@code 50013}/{@code 50001}, or {@code PermissionException}).
     */
    PERMISSION_OR_ACCESS_FAILURE,

    /**
     * Connection-level transport failure before any HTTP status was received (DNS, connect
     * or read timeout, TLS failure, socket reset, or a cancelled request). Discord's state
     * is unknown.
     */
    NETWORK_OR_TRANSPORT_FAILURE,

    /**
     * A {@code 5xx} server error or an otherwise unclassifiable outcome where Discord's
     * state cannot be determined.
     */
    AMBIGUOUS_TRANSPORT_FAILURE,

    /**
     * Internal {@code MineBridge-Core} failure before HTTP dispatch.
     */
    CORE_INTERNAL_ERROR
}
