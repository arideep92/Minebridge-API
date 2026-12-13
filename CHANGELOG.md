# Changelog

## [1.1.0] - 2026-12-13

### Added
- `com.minebridge.api.discord` contracts: `DiscordRoleService`, `DiscordDirectMessageService`, `DiscordGuildEventRegistrar`, `DiscordGuildBanEvent`, `DiscordGuildUnbanEvent`, `DiscordOperationResult`, and `DiscordOperationStatus`.
- `MineBridgeCapability.ROLE_MANAGEMENT` and `MineBridgeCapability.GUILD_MODERATION`.
- Backward-compatible `default` accessors on `MineBridgeExtensionContext` (`getRoleService()`, `getGuildEvents()`, `getDirectMessages()`).
