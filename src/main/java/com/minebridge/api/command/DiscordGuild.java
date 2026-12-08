package com.minebridge.api.command;

import java.util.Objects;
import java.util.Optional;

/**
 * Immutable snapshot of a Discord guild (server).
 *
 * @param id positive Discord guild snowflake ID
 * @param name optional guild name (may be absent in partial or user-install payloads)
 */
public record DiscordGuild(
        long id,
        Optional<String> name) {

    /**
     * Validates guild identity fields.
     */
    public DiscordGuild {
        CommandValidation.validateSnowflakeId(id, "guild id");
        Objects.requireNonNull(name, "name must not be null");
    }
}
