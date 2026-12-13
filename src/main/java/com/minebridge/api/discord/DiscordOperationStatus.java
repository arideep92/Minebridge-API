package com.minebridge.api.discord;

/**
 * Outcome status for Discord operations invoked by extensions through {@code MineBridge-Core}.
 */
public enum DiscordOperationStatus {
    SUCCESS,
    UNAVAILABLE,
    NOT_FOUND,
    PERMISSION_DENIED,
    RATE_LIMITED,
    BLOCKED,
    FAILED
}
