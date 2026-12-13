# MineBridge-API

The official, independent public Java API library for the **MineBridge** Minecraft-to-Discord ecosystem.

## Overview

`MineBridge-API` defines the stable contracts, events, models, and service interfaces used by third-party extensions and integrations to interact with MineBridge without depending on the core plugin's internal implementation.

This repository is a pure Java library (`java-library`). It is **not** a Bukkit/Spigot plugin, contains no `plugin.yml`, and carries zero runtime dependencies.

## Role in the MineBridge Ecosystem

- **MineBridge-API (`com.minebridge:minebridge-api`)**: Public contracts and extension points. Dependency-free at runtime and compiled against `spigot-api` (`compileOnly`).
- **MineBridge Core**: The runtime server plugin that implements these contracts, manages Discord connectivity, persistence, and configuration, and exposes the API to extensions.
- **Extensions**: Independent plugins or modules that compile against `MineBridge-API` (`compileOnly`) and interact with MineBridge Core at runtime.

## Compatibility Targets

| Target | Requirement |
| --- | --- |
| Java | Java 21 (bytecode & toolchain) |
| Server API | Spigot / Paper `1.20.6-R0.1-SNAPSHOT` or newer |
| Build System | Gradle (Groovy DSL) |

## Consuming the API

Extensions should declare `minebridge-api` as a `compileOnly` dependency, because MineBridge Core provides the API classes on the server at runtime.

### Gradle (Groovy DSL)

```groovy
repositories {
    mavenLocal()
}

dependencies {
    compileOnly 'com.minebridge:minebridge-api:1.1.0'
}
```

### Maven

```xml
<dependency>
    <groupId>com.minebridge</groupId>
    <artifactId>minebridge-api</artifactId>
    <version>1.1.0</version>
    <scope>provided</scope>
</dependency>
```

## Public API (Phase 1)

The `com.minebridge.api` package currently provides the foundational contracts:

- `MineBridgeProvider` — Static lookup utility (`get()` and `require()`) backed by Bukkit's `ServicesManager` without static caching.
- `MineBridgeAPI` — Root service interface implemented by MineBridge-Core (`getApiVersion()`, `getCoreVersion()`, `getIntegrationMode()`).
- `ApiVersion` — Immutable `MAJOR.MINOR.PATCH` semantic version record with strict `parse(String)` and `isCompatibleWith(ApiVersion)`.
- `IntegrationMode` — Active Discord transport mode enum (`BOT`, `WEBHOOK`, `HYBRID`) with `fromString(String)`.

### Example Usage

```java
ApiVersion minimumRequired = new ApiVersion(1, 0, 0);

MineBridgeProvider.get().ifPresent(api -> {
    if (!api.getApiVersion().isCompatibleWith(minimumRequired)) {
        return;
    }
    IntegrationMode mode = api.getIntegrationMode();
    String coreVersion = api.getCoreVersion();
});
```

## Extension Lifecycle & Bootstrap (Phase 2)

The `com.minebridge.api.extension` package defines extension identity, capability declarations, and lifecycle contracts:

- `MineBridgeExtension` — Extension lifecycle interface (`onExtensionEnable`, `onExtensionReload`, `onExtensionDisable`), named to avoid collisions with Bukkit's `JavaPlugin` lifecycle.
- `MineBridgeExtensionContext` — Execution context providing access to `MineBridgeAPI`, `ExtensionDescriptor`, the extension's `Path` data directory, and a `Logger`.
- `ExtensionDescriptor` — Immutable metadata DTO with builder validation for extension ID (`^[a-z0-9][a-z0-9_-]{0,63}$`, 1–64 chars), display name, version, minimum `ApiVersion`, and optional description.
- `MineBridgeCapability` — Immutable, extensible `namespace:name` capability declarations (such as `GUILD_MEMBERS`, `GUILD_MESSAGES`, `MESSAGE_CONTENT`, `SLASH_COMMANDS`, `WEBHOOKS`) with no JDA dependencies.
- `MineBridgeBootstrap` — Pre-initialization registration contract used during Bukkit's `onLoad()` phase before MineBridge-Core initializes JDA; declarations become immutable once bootstrap closes.
- `MineBridgeBootstrapProvider` — Static lookup utility (`get()` and `require()`) for discovering `MineBridgeBootstrap` through Bukkit's `ServicesManager` during `onLoad()` without static caching.

### Bootstrap Lifecycle

1. MineBridge-Core registers `MineBridgeBootstrap` with Bukkit's `ServicesManager` during its `onLoad()`.
2. Extensions discover it via `MineBridgeBootstrapProvider` during their own `onLoad()`.
3. Extensions register their `ExtensionDescriptor` and required `MineBridgeCapability` entries.
4. MineBridge-Core closes registration after extension loading completes.
5. MineBridge-Core aggregates capabilities across all registered extensions and initializes JDA only after registration closes.
6. Extensions receive their `MineBridgeExtensionContext` during `onExtensionEnable(...)`.

*(Actual ordering, service registration, and capability aggregation are responsibilities of MineBridge-Core, not this API.)*

### Example Extension & Bootstrap Declaration

```java
ExtensionDescriptor descriptor = ExtensionDescriptor.builder()
        .id("chat-relay")
        .name("Chat Relay")
        .version("1.0.0")
        .minimumApiVersion(new ApiVersion(1, 0, 0))
        .description("Relays Minecraft chat to Discord")
        .build();

// During Bukkit onLoad(), before Core initializes JDA:
MineBridgeBootstrapProvider.get().ifPresent(bootstrap -> {
    if (bootstrap.isOpen()) {
        bootstrap.register(
                descriptor,
                extension,
                MineBridgeCapability.GUILD_MESSAGES,
                MineBridgeCapability.WEBHOOKS
        );
    }
});
```

## Slash Command Definitions & Value Types (Phase 3A)

The `com.minebridge.api.command` package provides immutable, JDA-independent value types and builders for defining Discord slash commands:

- `SlashCommandDefinition`, `SubcommandGroupDefinition`, `SubcommandDefinition` — Immutable command hierarchy definitions enforcing Discord's naming rules (Unicode code-point-aware), 8,000-character budget, option ordering, and handler ownership (`SlashCommandHandler` required on direct-option commands, forbidden on parent commands with subcommands/groups).
- `CommandOption`, `CommandOptionType`, `CommandChoice` (`StringChoice`, `IntegerChoice`, `NumberChoice`), `AutocompleteHandler` — Type-safe option and choice definitions enforcing Discord's 53-bit integer range, finite numbers, string length bounds (`0..6000`), attachment file-type limits (max 10), and autocomplete handler ownership.
- `DiscordLocale` — Officially supported Discord locale tags for localized names, descriptions, and choices.
- `DiscordChannelType` — Forward-compatible channel type value object supporting known constants and unknown future IDs via `DiscordChannelType.of(int)`.
- `DiscordPermissions` & `CommandPermissions` — Immutable `BigInteger`-backed Discord permission bitfield with decimal-string serialization (`toDecimalString()` / `fromDecimalString(String)`).
- `CommandScope`, `IntegrationType`, `InteractionContext` — Registration scope (`global()` / `guild(id)`) and global command installation/interaction contexts.

### Example Command Definition & Registration

```java
CommandOption targetOption = CommandOption.builder()
        .type(CommandOptionType.USER)
        .name("player")
        .description("Discord user to look up")
        .required(true)
        .build();

SlashCommandDefinition lookupCommand = SlashCommandDefinition.builder()
        .name("lookup")
        .description("Look up a linked Minecraft account")
        .scope(CommandScope.global())
        .integrationTypes(Set.of(IntegrationType.GUILD_INSTALL))
        .contexts(Set.of(InteractionContext.GUILD))
        .permissions(CommandPermissions.builder()
                .defaultMemberPermissions(DiscordPermissions.MANAGE_GUILD)
                .build())
        .options(List.of(targetOption))
        .handler(ctx -> ctx.getResponder().reply(
                CommandReply.text("Lookup complete."), ResponseVisibility.EPHEMERAL))
        .build();

// Inside MineBridgeExtension#onExtensionEnable (requires SLASH_COMMANDS capability):
context.getSlashCommands().registerAll(List.of(lookupCommand));
```

## Binary Compatibility Philosophy

`MineBridge-API` is designed for long-term binary compatibility across minor and patch releases:

- **No leaked internals**: JDA, HTTP clients, JSON serializers, logging facades (SLF4J), database drivers, and Core implementation classes are never exposed on the API classpath.
- **Interface-first design**: Public contracts favor interfaces, value types, and explicit capability checks over concrete implementation classes.
- **Non-breaking evolution**: Existing public method signatures, constants, and package names are preserved within a major version. Deprecated members remain binary-compatible until the next major release.

## Versioning Policy

This project follows [Semantic Versioning 2.0.0](https://semver.org/):

- **MAJOR (`X.0.0`)**: Breaking changes to public API signatures or behavioral contracts.
- **MINOR (`1.X.0`)**: Backwards-compatible additions (new interfaces, methods with defaults, events, or models).
- **PATCH (`1.0.X`)**: Backwards-compatible documentation updates, bug fixes, or non-breaking refinements.

## Building and Testing

Use the included Gradle Wrapper to build, test, and verify dependency purity:

```bash
./gradlew clean build
```

This runs:
- Compilation with Java 21 toolchain (`UTF-8`)
- JUnit 5 test suite (`test`)
- `sourcesJar` and `javadocJar` packaging with reproducible archive settings
- `verifyDependencyPurity` to ensure `runtimeClasspath` is empty and no forbidden libraries are referenced
- `verifyApiJar` to ensure no shaded dependencies or `plugin.yml` are present in the output JAR

To install the artifacts to your local Maven repository for extension development:

```bash
./gradlew publishToMavenLocal
```
