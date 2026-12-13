package com.minebridge.api.discord;

import java.util.function.Consumer;

/**
 * Extension-scoped registrar for Discord guild ban and unban events.
 */
public interface DiscordGuildEventRegistrar {

    void registerBanListener(Consumer<DiscordGuildBanEvent> listener);

    void unregisterBanListener(Consumer<DiscordGuildBanEvent> listener);

    void registerUnbanListener(Consumer<DiscordGuildUnbanEvent> listener);

    void unregisterUnbanListener(Consumer<DiscordGuildUnbanEvent> listener);
}
