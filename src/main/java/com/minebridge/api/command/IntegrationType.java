package com.minebridge.api.command;

/**
 * Discord application installation contexts ({@code integration_types}) for global commands.
 */
public enum IntegrationType {

    /**
     * Command is available when the app is installed to a Discord guild (server).
     */
    GUILD_INSTALL(0),

    /**
     * Command is available when the app is installed directly to a Discord user account.
     */
    USER_INSTALL(1);

    private final int id;

    IntegrationType(int id) {
        this.id = id;
    }

    /**
     * Returns Discord's numeric integration type identifier.
     *
     * @return the numeric ID ({@code 0} or {@code 1})
     */
    public int getId() {
        return id;
    }
}
