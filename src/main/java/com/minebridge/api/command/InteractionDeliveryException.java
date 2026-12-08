package com.minebridge.api.command;

import java.util.Objects;

/**
 * Unchecked exception completing an asynchronous {@link InteractionResponder} or
 * {@link AutocompleteResponder} stage exceptionally when Discord delivery fails.
 *
 * <p>Never exposes JDA or underlying HTTP client exception types in its public contract.
 */
public final class InteractionDeliveryException extends RuntimeException {

    /** Classified interaction failure reason. */
    private final InteractionFailureReason reason;

    /**
     * Creates a new {@link InteractionDeliveryException}.
     *
     * @param reason the classified {@link InteractionFailureReason}; must not be {@code null}
     * @param message descriptive error message
     */
    public InteractionDeliveryException(InteractionFailureReason reason, String message) {
        super(message);
        this.reason = Objects.requireNonNull(reason, "reason must not be null");
    }

    /**
     * Creates a new {@link InteractionDeliveryException} with a cause.
     *
     * @param reason the classified {@link InteractionFailureReason}; must not be {@code null}
     * @param message descriptive error message
     * @param cause underlying cause
     */
    public InteractionDeliveryException(
            InteractionFailureReason reason, String message, Throwable cause) {
        super(message, cause);
        this.reason = Objects.requireNonNull(reason, "reason must not be null");
    }

    /**
     * Returns the classified failure reason.
     *
     * @return the {@link InteractionFailureReason}; never {@code null}
     */
    public InteractionFailureReason getReason() {
        return reason;
    }
}
