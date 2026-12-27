# MineBridge-API — Modrinth Project Description

> **DRAFT — NO VERIFIED MODRINTH LISTING**
>
> `MineBridge-API` is a compile-time Java library (`java-library`), not a standalone server plugin, and does not have a verified Modrinth listing.

---

`MineBridge-API` is the public Java API and extension contract for the **MineBridge** Minecraft-to-Discord ecosystem.

If you are a **server owner**, you do not need to download or install this file—**MineBridge-Core** already bundles the API at runtime. This library is intended for **Java developers** writing plugins that integrate with MineBridge.

## What it does

`MineBridge-API` decouples extension plugins from `MineBridge-Core` internals and JDA. Extensions compile against a stable, dependency-free set of interfaces and immutable value types while `MineBridge-Core` handles Discord gateway connectivity, command synchronization, interaction routing, and lifecycle management at runtime.

## Key capabilities

- **Extension lifecycle & bootstrap**: `MineBridgeBootstrap`, `MineBridgeExtension`, `MineBridgeExtensionContext`, `ExtensionDescriptor`, and `MineBridgeCapability` declarations.
- **Semantic versioning & dependencies (`1.2.0`)**: `ExtensionVersion`, `ExtensionVersionRange`, and `ExtensionDependency` for declaring required or optional extension dependencies.
- **Discord slash commands & components**: Immutable builders for slash commands, subcommands, localized options, autocomplete handlers, buttons, select menus, and modals.
- **Discord service contracts (`1.1.0`)**: `DiscordRoleService`, `DiscordDirectMessageService`, and `DiscordGuildEventRegistrar` backed by Core's single JDA instance.

## How it fits into the MineBridge ecosystem

- **MineBridge-API (`1.2.0`)**: The developer foundation and compile-time contract (`compileOnly`).
- **MineBridge-Core (`1.6.0+`)**: The server plugin that bridges Minecraft and Discord and runs extensions.
- **MineBridge-LinkedPlayer (`1.0.0`)**: An example/official extension linking Minecraft and Discord accounts via `MineBridge-API`.

## Requirements and compatibility

- **Java**: Java 21
- **Server API**: Spigot / Paper `1.20.6-R0.1-SNAPSHOT` or newer (`compileOnly`)
- **Runtime**: Requires `MineBridge-Core` on the server (`1.2.0` contracts require `MineBridge-Core 1.6.0+`; `1.0.0` and `1.1.0` extensions remain binary-compatible)

## Installation (for developers)

Build and install locally with Gradle:

```bash
./gradlew clean build publishToMavenLocal
```

Then depend on `com.minebridge:minebridge-api:1.2.0` with `compileOnly` (Gradle) or `provided` (Maven).

## Suggested Modrinth Metadata (Draft)

- **Primary Category**: `Library` (or `Utility` if `Library` is unavailable for the project type)
- **Additional Categories**: `Management`, `Social`
- **Loaders**: `Paper`, `Spigot`, `Purpur` *(Note: library-only; not a standalone plugin)*
