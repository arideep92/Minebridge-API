package com.minebridge.api.command;

/**
 * Time-derived status of Discord's initial interaction acknowledgement window (~3 seconds).
 */
public enum AckDeadlineState {

    /**
     * The initial acknowledgement window has not yet elapsed.
     */
    WITHIN_DEADLINE,

    /**
     * The initial acknowledgement window has elapsed locally.
     */
    DEADLINE_ELAPSED
}
