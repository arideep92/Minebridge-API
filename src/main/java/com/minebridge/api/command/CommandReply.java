package com.minebridge.api.command;

import com.minebridge.api.component.ActionRow;

import java.util.ArrayList;
import java.util.List;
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

    /**
     * Maximum number of {@link ActionRow} containers allowed on a single message.
     */
    public static final int MAX_ACTION_ROWS = 5;

    private final String content;
    private final List<ActionRow> components;

    private CommandReply(Builder builder) {
        List<ActionRow> rows = new ArrayList<>(builder.components.size());
        for (ActionRow row : builder.components) {
            rows.add(Objects.requireNonNull(row, "components must not contain null rows"));
        }
        if (rows.size() > MAX_ACTION_ROWS) {
            throw new IllegalArgumentException(
                    "CommandReply cannot exceed " + MAX_ACTION_ROWS + " action rows, got " + rows.size());
        }
        this.components = List.copyOf(rows);

        if (builder.content == null) {
            if (this.components.isEmpty()) {
                throw new NullPointerException("content must not be null when components are empty");
            }
            this.content = "";
        } else if (builder.content.trim().isEmpty()) {
            if (this.components.isEmpty()) {
                throw new IllegalArgumentException("content must not be blank when components are empty");
            }
            this.content = "";
        } else {
            this.content = validateNonEmptyContent(builder.content);
        }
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

    private static String validateNonEmptyContent(String content) {
        int cpLen = CommandValidation.codePointLength(content);
        if (cpLen < 1 || cpLen > MAX_CONTENT_LENGTH) {
            throw new IllegalArgumentException(
                    "content must be between 1 and " + MAX_CONTENT_LENGTH
                            + " Unicode code points, got " + cpLen);
        }
        return content;
    }

    /**
     * Returns the validated message content, or {@code ""} for component-only replies.
     *
     * @return the message content; never {@code null}
     */
    public String getContent() {
        return content;
    }

    /**
     * Returns an unmodifiable list of {@link ActionRow} components attached to this reply.
     *
     * @return an unmodifiable {@link List} of {@link ActionRow}; never {@code null}
     */
    public List<ActionRow> getComponents() {
        return components;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CommandReply that)) {
            return false;
        }
        return content.equals(that.content) && components.equals(that.components);
    }

    @Override
    public int hashCode() {
        return Objects.hash(content, components);
    }

    @Override
    public String toString() {
        return "CommandReply[contentLength=" + CommandValidation.codePointLength(content)
                + ", actionRows=" + components.size() + "]";
    }

    /**
     * Builder for {@link CommandReply}.
     */
    public static final class Builder {

        private String content;
        private List<ActionRow> components = new ArrayList<>();

        private Builder() {
        }

        /**
         * Sets the message text content.
         *
         * @param content message content (1–2000 Unicode code points when provided)
         * @return this builder
         */
        public Builder content(String content) {
            this.content = content;
            return this;
        }

        /**
         * Replaces the list of {@link ActionRow} components attached to this reply.
         *
         * @param components list of action rows (0–5 rows)
         * @return this builder
         */
        public Builder components(List<ActionRow> components) {
            Objects.requireNonNull(components, "components must not be null");
            this.components = new ArrayList<>(components);
            return this;
        }

        /**
         * Appends a single {@link ActionRow} to this reply.
         *
         * @param row the action row to add
         * @return this builder
         */
        public Builder addActionRow(ActionRow row) {
            Objects.requireNonNull(row, "row must not be null");
            this.components.add(row);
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
