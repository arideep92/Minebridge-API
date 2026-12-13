package com.minebridge.api.discord;

import java.time.Instant;
import java.util.Objects;

/**
 * Event emitted when a user is banned from a Discord guild.
 *
 * @param guildId the Discord guild snowflake ID
 * @param userId the banned Discord user snowflake ID
 * @param occurredAt the timestamp when the ban event was observed; never {@code null}
 */
public record DiscordGuildBanEvent(long guildId, long userId, Instant occurredAt) {
    public DiscordGuildBanEvent {
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
    }
}
