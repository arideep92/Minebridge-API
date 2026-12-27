# MineBridge-API — README Introduction & Positioning

## Proposed README Introduction

```markdown
# MineBridge-API

The public Java API library and extension contract for the **MineBridge** Minecraft-to-Discord ecosystem.

`MineBridge-API` provides the interfaces, immutable value types, lifecycle contracts, and Discord service abstractions that extensions use to integrate with **MineBridge-Core** without depending on Core internals or bundling a separate Discord client.

It is a pure Java 21 library (`compileOnly` / `provided` scope) with zero runtime dependencies and no `plugin.yml`. At runtime, **MineBridge-Core** supplies the API implementation and manages the single Discord connection.

## Who Should Use This

- **Extension developers** building Bukkit, Spigot, or Paper plugins that register Discord slash commands, autocomplete handlers, buttons, select menus, modals, role operations, direct messages, or guild moderation listeners through MineBridge.
- **Not for server owners**: Do not drop `MineBridge-API` into a server `plugins/` folder. Install **MineBridge-Core** on the server instead.

## Ecosystem Overview

- **MineBridge-API** (`com.minebridge:minebridge-api`, currently `1.2.0`): Compile-time developer contract and extension metadata/dependency model.
- **MineBridge-Core** (`1.6.0+`): The Paper/Spigot runtime plugin that connects Minecraft and Discord, hosts the single JDA client, and manages extension loading, dependencies, and lifecycle.
- **MineBridge-LinkedPlayer** (`1.0.0`): An official account-linking extension built on `MineBridge-API` and hosted by `MineBridge-Core`.
```

## Positioning & Structure Recommendations

1. **Remove internal phase labels from public headings**: Replace `(Phase 1)`, `(Phase 2)`, and `(Phase 3A)` in `README.md` with capability-focused headings (e.g., *Core Service Discovery*, *Extension Lifecycle & Dependencies*, *Slash Commands & Components*, *Discord Role, DM & Guild Events*).
2. **Document `1.1.0` and `1.2.0` additions clearly**: Add concise sections for `DiscordRoleService`, `DiscordDirectMessageService`, `DiscordGuildEventRegistrar` (added in `1.1.0`), and `ExtensionVersion`, `ExtensionVersionRange`, `ExtensionDependency`, and `ExtensionDescriptor` dependency/max-API bounds (added in `1.2.0`).
3. **Clarify dependency resolution**: Note that `MineBridge-API` is currently consumed via `mavenLocal()` (`./gradlew publishToMavenLocal`) or Gradle composite builds (`includeBuild`) until a public Maven repository is configured.
4. **Keep the compatibility table explicit**: State Java 21 and `spigot-api:1.20.6-R0.1-SNAPSHOT` (`compileOnly`) alongside runtime compatibility with `MineBridge-Core 1.6.0+`.
