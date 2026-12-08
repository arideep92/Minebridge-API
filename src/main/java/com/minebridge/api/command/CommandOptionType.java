package com.minebridge.api.command;

/**
 * Supported Discord slash command ({@code CHAT_INPUT}) option types.
 */
public enum CommandOptionType {

    /** Text string option. */
    STRING,
    /** 53-bit safe integer option. */
    INTEGER,
    /** Double-precision floating-point number option. */
    NUMBER,
    /** Boolean true/false option. */
    BOOLEAN,
    /** Discord user or guild member option. */
    USER,
    /** Discord channel option (optionally filtered by {@link DiscordChannelType}). */
    CHANNEL,
    /** Discord role option. */
    ROLE,
    /** Discord user or role mentionable option. */
    MENTIONABLE,
    /** Uploaded file attachment option. */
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
