package com.minebridge.api.command;

/**
 * Discord interaction contexts ({@code contexts}) where a global command may be invoked.
 */
public enum InteractionContext {

    /**
     * Interaction invoked inside a Discord guild (server).
     */
    GUILD(0),

    /**
     * Interaction invoked inside a direct message with the application's bot user.
     */
    BOT_DM(1),

    /**
     * Interaction invoked inside a group DM or DM other than with the application's bot user.
     */
    PRIVATE_CHANNEL(2);

    private final int id;

    InteractionContext(int id) {
        this.id = id;
    }

    /**
     * Returns Discord's numeric interaction context identifier.
     *
     * @return the numeric ID ({@code 0}, {@code 1}, or {@code 2})
     */
    public int getId() {
        return id;
    }
}
