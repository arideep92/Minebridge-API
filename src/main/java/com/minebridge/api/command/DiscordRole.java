package com.minebridge.api.command;

import java.util.Objects;

/**
 * Immutable snapshot of a Discord guild role.
 *
 * @param id positive Discord role snowflake ID
 * @param name non-blank role name
 * @param position role hierarchy position
 */
public record DiscordRole(
        long id,
        String name,
        int position) {

    /**
     * Validates role identity fields.
     */
    public DiscordRole {
        CommandValidation.validateSnowflakeId(id, "role id");
        Objects.requireNonNull(name, "role name must not be null");
        if (name.trim().isEmpty()) {
            throw new IllegalArgumentException("role name must not be blank");
        }
    }
}
