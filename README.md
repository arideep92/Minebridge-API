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
dependencies {
    compileOnly 'com.minebridge:minebridge-api:1.0.0'
}
```

### Maven

```xml
<dependency>
    <groupId>com.minebridge</groupId>
    <artifactId>minebridge-api</artifactId>
    <version>1.0.0</version>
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
