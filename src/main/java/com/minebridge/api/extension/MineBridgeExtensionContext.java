package com.minebridge.api.extension;

import com.minebridge.api.MineBridgeAPI;
import com.minebridge.api.command.SlashCommandRegistrar;
import com.minebridge.api.component.ComponentRegistrar;
import com.minebridge.api.discord.DiscordDirectMessageService;
import com.minebridge.api.discord.DiscordGuildEventRegistrar;
import com.minebridge.api.discord.DiscordRoleService;

import java.nio.file.Path;
import java.util.logging.Logger;

/**
 * Execution context provided by {@code MineBridge-Core} to a {@link MineBridgeExtension}
 * during its enable and reload lifecycle callbacks.
 *
 * <p>Implementations must be supplied by {@code MineBridge-Core} and must not expose mutable
 * internal core state or implementation-specific classes.
 */
public interface MineBridgeExtensionContext {

    /**
     * Returns the active {@link MineBridgeAPI} instance.
     *
     * @return the public {@link MineBridgeAPI}; never {@code null}
     */
    MineBridgeAPI getApi();

    /**
     * Returns the immutable descriptor for the extension receiving this context.
     *
     * @return the {@link ExtensionDescriptor}; never {@code null}
     */
    ExtensionDescriptor getDescriptor();

    /**
     * Returns the dedicated configuration and data directory for this extension.
     *
     * @return the extension's data directory {@link Path}; never {@code null}
     */
    Path getDataDirectory();

    /**
     * Returns a {@link Logger} scoped to this extension for diagnostic and lifecycle logging.
     *
     * @return the extension {@link Logger}; never {@code null}
     */
    Logger getLogger();

    /**
     * Returns the extension-scoped {@link SlashCommandRegistrar} for managing Discord slash
     * commands owned by this extension.
     *
     * @return the {@link SlashCommandRegistrar}; never {@code null}
     * @throws IllegalStateException if this extension did not declare
     *         {@link MineBridgeCapability#SLASH_COMMANDS} during bootstrap or Core does not
     *         support slash commands
     */
    SlashCommandRegistrar getSlashCommands();

    /**
     * Returns the extension-scoped {@link ComponentRegistrar} for managing interactive Discord
     * component and modal routes owned by this extension.
     *
     * @return the {@link ComponentRegistrar}; never {@code null}
     * @throws UnsupportedOperationException if this context implementation does not support
     *         interactive components
     * @throws IllegalStateException if this extension did not declare
     *         {@link MineBridgeCapability#INTERACTIVE_COMPONENTS} during bootstrap
     */
    default ComponentRegistrar getComponents() {
        throw new UnsupportedOperationException(
                "Interactive components are not supported by this context");
    }

    /**
     * Returns the extension-scoped {@link DiscordRoleService} for granting and removing
     * Discord guild roles.
     *
     * @return the {@link DiscordRoleService}; never {@code null}
     * @throws UnsupportedOperationException if this context implementation does not support
     *         role management
     * @throws IllegalStateException if this extension did not declare
     *         {@link MineBridgeCapability#ROLE_MANAGEMENT} during bootstrap
     */
    default DiscordRoleService getRoleService() {
        throw new UnsupportedOperationException(
                "Role management is not supported by this context");
    }

    /**
     * Returns the extension-scoped {@link DiscordGuildEventRegistrar} for subscribing to
     * Discord guild ban and unban events.
     *
     * @return the {@link DiscordGuildEventRegistrar}; never {@code null}
     * @throws UnsupportedOperationException if this context implementation does not support
     *         guild moderation events
     * @throws IllegalStateException if this extension did not declare
     *         {@link MineBridgeCapability#GUILD_MODERATION} during bootstrap
     */
    default DiscordGuildEventRegistrar getGuildEvents() {
        throw new UnsupportedOperationException(
                "Guild moderation events are not supported by this context");
    }

    /**
     * Returns the extension-scoped {@link DiscordDirectMessageService} for sending direct
     * messages to Discord users.
     *
     * @return the {@link DiscordDirectMessageService}; never {@code null}
     * @throws UnsupportedOperationException if this context implementation does not support
     *         direct messages
     * @throws IllegalStateException if this extension did not declare
     *         {@link MineBridgeCapability#DIRECT_MESSAGES} during bootstrap
     */
    default DiscordDirectMessageService getDirectMessages() {
        throw new UnsupportedOperationException(
                "Direct messages are not supported by this context");
    }
}
