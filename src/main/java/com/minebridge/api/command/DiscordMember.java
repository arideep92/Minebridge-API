package com.minebridge.api.command;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Immutable snapshot of a Discord guild member within an interaction context.
 *
 * <p>{@code permissions} represents the permissions supplied for the interaction context,
 * potentially including channel overwrites, rather than necessarily guild-level base permissions.
 *
 * @param guildId positive Discord guild snowflake ID
 * @param nickname optional guild-specific nickname
 * @param roleIds immutable set of positive role snowflake IDs assigned to the member
 * @param permissions optional {@link DiscordPermissions} supplied for the interaction context
 * @param joinedAt optional timestamp when the member joined the guild
 */
public record DiscordMember(
        long guildId,
        Optional<String> nickname,
        Set<Long> roleIds,
        Optional<DiscordPermissions> permissions,
        Optional<Instant> joinedAt) {

    /**
     * Validates member fields and defensively copies {@code roleIds}.
     */
    public DiscordMember {
        CommandValidation.validateSnowflakeId(guildId, "guildId");
        Objects.requireNonNull(nickname, "nickname must not be null");
        Objects.requireNonNull(roleIds, "roleIds must not be null");
        for (Long roleId : roleIds) {
            Objects.requireNonNull(roleId, "roleIds must not contain null");
            CommandValidation.validateSnowflakeId(roleId, "roleId");
        }
        roleIds = Set.copyOf(roleIds);
        Objects.requireNonNull(permissions, "permissions must not be null");
        Objects.requireNonNull(joinedAt, "joinedAt must not be null");
    }
}
