package com.minebridge.api;

import java.util.Locale;
import java.util.Objects;

/**
 * Represents the active Discord integration transport mode used by MineBridge-Core.
 */
public enum IntegrationMode {

    /**
     * Full Discord bot mode using a persistent gateway connection for bidirectional events,
     * commands, and status management.
     */
    BOT,

    /**
     * Lightweight HTTP webhook-only mode for outbound message delivery without maintaining
     * a persistent bot gateway connection.
     */
    WEBHOOK,

    /**
     * Combined mode that uses both a persistent Discord bot connection and HTTP webhooks
     * (for example, webhook-formatted chat relay alongside interactive bot features).
     */
    HYBRID;

    /**
     * Parses an {@link IntegrationMode} from its string representation, ignoring case and
     * surrounding whitespace.
     *
     * @param value the mode name to parse (for example {@code "BOT"}, {@code "webhook"}, or {@code "Hybrid"})
     * @return the matching {@link IntegrationMode}
     * @throws NullPointerException if {@code value} is {@code null}
     * @throws IllegalArgumentException if {@code value} is blank or does not match a supported mode
     */
    public static IntegrationMode fromString(String value) {
        Objects.requireNonNull(value, "value must not be null");
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("IntegrationMode value must not be blank");
        }
        try {
            return IntegrationMode.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unsupported integration mode: '" + value + "'", ex);
        }
    }
}
