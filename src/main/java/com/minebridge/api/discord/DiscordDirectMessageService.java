package com.minebridge.api.discord;

import java.util.concurrent.CompletableFuture;

/**
 * Extension-scoped service for sending Discord direct messages via {@code MineBridge-Core}.
 */
public interface DiscordDirectMessageService {

    /**
     * Sends a direct message to a Discord user.
     *
     * @param userId the recipient Discord user snowflake ID
     * @param content the message text content
     * @return a future completing with the operation result; never {@code null}
     */
    CompletableFuture<DiscordOperationResult> sendDirectMessage(long userId, String content);
}
