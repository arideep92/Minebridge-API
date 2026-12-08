package com.minebridge.api.command;

/**
 * Visibility of a Discord interaction response or follow-up message.
 */
public enum ResponseVisibility {

    /**
     * Visible to all users who can view the channel.
     */
    PUBLIC,

    /**
     * Visible only to the user who initiated the interaction.
     */
    EPHEMERAL
}
