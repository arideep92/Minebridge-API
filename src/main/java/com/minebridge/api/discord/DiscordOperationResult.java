package com.minebridge.api.discord;

import java.util.Objects;

/**
 * Result of an asynchronous Discord operation executed by {@code MineBridge-Core}.
 *
 * @param status the operation outcome status; never {@code null}
 * @param detail safe diagnostic detail (never contains tokens or secrets); may be {@code null}
 */
public record DiscordOperationResult(DiscordOperationStatus status, String detail) {
    public DiscordOperationResult {
        Objects.requireNonNull(status, "status must not be null");
    }

    public boolean isSuccess() {
        return status == DiscordOperationStatus.SUCCESS;
    }

    public static DiscordOperationResult success() {
        return new DiscordOperationResult(DiscordOperationStatus.SUCCESS, null);
    }

    public static DiscordOperationResult unavailable(String detail) {
        return new DiscordOperationResult(DiscordOperationStatus.UNAVAILABLE, detail);
    }

    public static DiscordOperationResult notFound(String detail) {
        return new DiscordOperationResult(DiscordOperationStatus.NOT_FOUND, detail);
    }

    public static DiscordOperationResult permissionDenied(String detail) {
        return new DiscordOperationResult(DiscordOperationStatus.PERMISSION_DENIED, detail);
    }

    public static DiscordOperationResult rateLimited(String detail) {
        return new DiscordOperationResult(DiscordOperationStatus.RATE_LIMITED, detail);
    }

    public static DiscordOperationResult blocked(String detail) {
        return new DiscordOperationResult(DiscordOperationStatus.BLOCKED, detail);
    }

    public static DiscordOperationResult failed(String detail) {
        return new DiscordOperationResult(DiscordOperationStatus.FAILED, detail);
    }
}
