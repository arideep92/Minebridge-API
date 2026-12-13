package com.minebridge.api.discord;

import java.util.concurrent.CompletableFuture;

/**
 * Extension-scoped service for managing Discord guild roles via {@code MineBridge-Core}.
 */
public interface DiscordRoleService {

    /**
     * Grants a role to a Discord guild member.
     *
     * @param guildId the target Discord guild snowflake ID
     * @param roleId the target Discord role snowflake ID
     * @param userId the target Discord user snowflake ID
     * @return a future completing with the operation result; never {@code null}
     */
    CompletableFuture<DiscordOperationResult> grantRole(long guildId, long roleId, long userId);

    /**
     * Removes a role from a Discord guild member.
     *
     * @param guildId the target Discord guild snowflake ID
     * @param roleId the target Discord role snowflake ID
     * @param userId the target Discord user snowflake ID
     * @return a future completing with the operation result; never {@code null}
     */
    CompletableFuture<DiscordOperationResult> removeRole(long guildId, long roleId, long userId);
}
