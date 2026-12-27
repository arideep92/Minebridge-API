# Changelog

## [1.3.0] - 2026-12-27

### Added
- `com.minebridge.api.extension.ExtensionLifecycleService` (`LifecycleState`, `ReloadStatus`, `ReloadResult`, `getLifecycleState(String)`, `reloadExtension(String)`), enabling extensions to inspect lifecycle state and trigger serialized, transactional Core reloads without reflective access to Core internals.
- Backward-compatible `default` accessor `MineBridgeAPI#getExtensionLifecycleService()`.

### Compatibility
- Fully binary and source compatible with `1.1.0` and `1.2.0` (0 classes or public methods removed).

## [1.2.0] - 2026-12-27

### Added
- Semantic extension versioning types: `ExtensionVersion` and `ExtensionVersionRange`.
- Extension dependency metadata contract: `ExtensionDependency` (required and optional dependencies with optional version range constraints).
- Additive `ExtensionDescriptor` and `ExtensionDescriptor.Builder` methods: `maximumApiVersion`, `getMaximumApiVersion()`, `getDependencies()`, `requiredDependency(...)`, `optionalDependency(...)`, `dependency(...)`, and `dependencies(...)`, with self-dependency and duplicate-dependency validation.

### Compatibility
- Fully binary and source compatible with `1.1.0` (0 classes or public methods removed).

## [1.1.0] - 2026-12-13

### Added
- `com.minebridge.api.discord` contracts: `DiscordRoleService`, `DiscordDirectMessageService`, `DiscordGuildEventRegistrar`, `DiscordGuildBanEvent`, `DiscordGuildUnbanEvent`, `DiscordOperationResult`, and `DiscordOperationStatus`.
- `MineBridgeCapability.ROLE_MANAGEMENT` and `MineBridgeCapability.GUILD_MODERATION`.
- Backward-compatible `default` accessors on `MineBridgeExtensionContext` (`getRoleService()`, `getGuildEvents()`, `getDirectMessages()`).
