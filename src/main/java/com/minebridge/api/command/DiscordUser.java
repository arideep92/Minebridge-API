package com.minebridge.api.command;

import java.util.Objects;
import java.util.Optional;

/**
 * Immutable snapshot of a Discord user.
 *
 * @param id positive Discord user snowflake ID
 * @param username non-blank Discord username
 * @param globalName optional global display name
 * @param bot {@code true} if the user is a bot account
 */
public record DiscordUser(
        long id,
        String username,
        Optional<String> globalName,
        boolean bot) {

    /**
     * Validates user identity fields.
     */
    public DiscordUser {
        CommandValidation.validateSnowflakeId(id, "user id");
        Objects.requireNonNull(username, "username must not be null");
        if (username.trim().isEmpty()) {
            throw new IllegalArgumentException("username must not be blank");
        }
        Objects.requireNonNull(globalName, "globalName must not be null");
    }
}
