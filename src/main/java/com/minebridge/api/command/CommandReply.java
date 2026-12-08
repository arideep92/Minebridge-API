package com.minebridge.api.command;

import java.util.Objects;

/**
 * Immutable message payload for Discord interaction replies, original-response edits,
 * and follow-up messages.
 *
 * <p>Visibility ({@link ResponseVisibility}) is intentionally excluded so that
 * {@link InteractionResponder#editOriginal(CommandReply)} cannot attempt to alter
 * the initial response's ephemeral visibility.
 */
public final class CommandReply {

    /**
     * Maximum Discord message content length in Unicode code points.
     */
    public static final int MAX_CONTENT_LENGTH = 2000;

    private final String content;

    private CommandReply(Builder builder) {
        this.content = validateContent(builder.content);
    }

    /**
     * Creates a {@link CommandReply} containing the given text content.
     *
     * @param content non-blank message content (1–2000 Unicode code points)
     * @return the constructed {@link CommandReply}
     * @throws NullPointerException if {@code content} is {@code null}
     * @throws IllegalArgumentException if {@code content} is blank or exceeds 2000 code points
     */
    public static CommandReply text(String content) {
        return builder().content(content).build();
    }

    /**
     * Creates a new {@link Builder} for {@link CommandReply}.
     *
     * @return a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    private static String validateContent(String content) {
        Objects.requireNonNull(content, "content must not be null");
        if (content.trim().isEmpty()) {
            throw new IllegalArgumentException("content must not be blank");
        }
        int cpLen = CommandValidation.codePointLength(content);
        if (cpLen < 1 || cpLen > MAX_CONTENT_LENGTH) {
            throw new IllegalArgumentException(
                    "content must be between 1 and " + MAX_CONTENT_LENGTH
                            + " Unicode code points, got " + cpLen);
        }
        return content;
    }

    /**
     * Returns the validated message content.
     *
     * @return the message content; never {@code null} or blank
     */
    public String getContent() {
        return content;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CommandReply that)) {
            return false;
        }
        return content.equals(that.content);
    }

    @Override
    public int hashCode() {
        return content.hashCode();
    }

    @Override
    public String toString() {
        return "CommandReply[contentLength=" + CommandValidation.codePointLength(content) + "]";
    }

    /**
     * Builder for {@link CommandReply}.
     */
    public static final class Builder {

        private String content;

        private Builder() {
        }

        /**
         * Sets the message text content.
         *
         * @param content non-blank message content (1–2000 Unicode code points)
         * @return this builder
         */
        public Builder content(String content) {
            this.content = content;
            return this;
        }

        /**
         * Validates all fields and builds an immutable {@link CommandReply}.
         *
         * @return the constructed {@link CommandReply}
         */
        public CommandReply build() {
            return new CommandReply(this);
        }
    }
}
