package com.minebridge.api.command;

/**
 * Validity state of an interaction's 15-minute continuation token.
 */
public enum TokenState {

    /**
     * No confirmed initial acknowledgement has occurred yet.
     */
    BEFORE_ACK,

    /**
     * Initial acknowledgement succeeded and the 15-minute token is active.
     */
    ACTIVE,

    /**
     * The 15-minute token lifetime has elapsed on Core's local monotonic clock.
     */
    LOCALLY_EXPIRED,

    /**
     * Discord confirmed that the interaction token is invalid or expired ({@code 10062}).
     */
    DISCORD_EXPIRED
}
