package com.minebridge.api.command;

import java.util.Objects;
import java.util.Optional;

/**
 * Immutable snapshot of a Discord channel.
 *
 * @param id positive Discord channel snowflake ID
 * @param name optional channel name (may be absent in DM or partial payloads)
 * @param type the {@link DiscordChannelType}
 */
public record DiscordChannel(
        long id,
        Optional<String> name,
        DiscordChannelType type) {

    /**
     * Validates channel identity fields.
     */
    public DiscordChannel {
        CommandValidation.validateSnowflakeId(id, "channel id");
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(type, "type must not be null");
    }
}
