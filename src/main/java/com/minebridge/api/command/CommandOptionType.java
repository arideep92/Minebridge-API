package com.minebridge.api.command;

/**
 * Supported Discord slash command ({@code CHAT_INPUT}) option types.
 */
public enum CommandOptionType {

    STRING,
    INTEGER,
    NUMBER,
    BOOLEAN,
    USER,
    CHANNEL,
    ROLE,
    MENTIONABLE,
    ATTACHMENT;

    /**
     * Returns whether this option type supports predefined {@link CommandChoice} entries.
     *
     * @return {@code true} for {@link #STRING}, {@link #INTEGER}, and {@link #NUMBER}
     */
    public boolean supportsChoices() {
        return this == STRING || this == INTEGER || this == NUMBER;
    }

    /**
     * Returns whether this option type supports dynamic {@link AutocompleteHandler} suggestions.
     *
     * @return {@code true} for {@link #STRING}, {@link #INTEGER}, and {@link #NUMBER}
     */
    public boolean supportsAutocomplete() {
        return this == STRING || this == INTEGER || this == NUMBER;
    }
}
