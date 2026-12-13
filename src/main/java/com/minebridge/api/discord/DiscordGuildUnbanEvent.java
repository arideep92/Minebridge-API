package com.minebridge.api.discord;

import java.time.Instant;
import java.util.Objects;

/**
 * Event emitted when a user is unbanned from a Discord guild.
 *
 * @param guildId the Discord guild snowflake ID
 * @param userId the unbanned Discord user snowflake ID
 * @param occurredAt the timestamp when the unban event was observed; never {@code null}
 */
public record DiscordGuildUnbanEvent(long guildId, long userId, Instant occurredAt) {
    public DiscordGuildUnbanEvent {
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
    }
}
