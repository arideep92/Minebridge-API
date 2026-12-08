package com.minebridge.api.command;

/**
 * Target entity kind for a {@link CommandOptionValue.MentionableValue}.
 */
public enum MentionableTargetType {

    /** The mentionable target is a Discord user (optionally with guild member data). */
    USER,

    /** The mentionable target is a Discord guild role. */
    ROLE,

    /** The mentionable target kind could not be resolved from the interaction payload. */
    UNKNOWN
}
