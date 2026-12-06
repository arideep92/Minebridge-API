package com.minebridge.api.extension;

import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.ServicesManager;

import java.util.Objects;
import java.util.Optional;

/**
 * Static lookup utility for obtaining the active {@link MineBridgeBootstrap} instance from
 * Bukkit's {@link ServicesManager} during plugin {@code onLoad()}.
 *
 * <h2>Registration and Lifecycle</h2>
 * <p>{@code MineBridge-Core} is responsible for registering {@link MineBridgeBootstrap} with
 * Bukkit's {@link ServicesManager} during its {@code onLoad()} phase, closing registration
 * once extension loading completes, and initializing JDA afterward. Actual lifecycle ordering
 * and service registration are responsibilities of {@code MineBridge-Core}, not this API.
 *
 * <p>This provider intentionally performs a live {@link ServicesManager} lookup on each call
 * without static caching so that plugin reloads or service replacements never return a stale
 * {@link MineBridgeBootstrap} instance.
 */
public final class MineBridgeBootstrapProvider {

    private MineBridgeBootstrapProvider() {
        throw new UnsupportedOperationException("MineBridgeBootstrapProvider is a static utility class");
    }

    /**
     * Retrieves the currently registered {@link MineBridgeBootstrap} instance from Bukkit's
     * {@link ServicesManager}, if present.
     *
     * @return an {@link Optional} containing the active {@link MineBridgeBootstrap}, or
     *         {@link Optional#empty()} if the server is unavailable or no provider is registered
     */
    public static Optional<MineBridgeBootstrap> get() {
        if (Bukkit.getServer() == null) {
            return Optional.empty();
        }
        return get(Bukkit.getServicesManager());
    }

    /**
     * Retrieves the currently registered {@link MineBridgeBootstrap} instance from Bukkit's
     * {@link ServicesManager}, throwing an exception if none is available.
     *
     * @return the active {@link MineBridgeBootstrap} instance
     * @throws IllegalStateException if no {@link MineBridgeBootstrap} provider is currently registered
     */
    public static MineBridgeBootstrap require() {
        return get().orElseThrow(() -> new IllegalStateException(
                "MineBridgeBootstrap is not registered with Bukkit ServicesManager. "
                        + "Ensure MineBridge-Core is installed and that bootstrap lookup is "
                        + "performed during plugin onLoad() before initialization completes."));
    }

    static Optional<MineBridgeBootstrap> get(ServicesManager servicesManager) {
        Objects.requireNonNull(servicesManager, "servicesManager must not be null");
        RegisteredServiceProvider<MineBridgeBootstrap> registration =
                servicesManager.getRegistration(MineBridgeBootstrap.class);
        if (registration == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(registration.getProvider());
    }

    static MineBridgeBootstrap require(ServicesManager servicesManager) {
        return get(servicesManager).orElseThrow(() -> new IllegalStateException(
                "MineBridgeBootstrap is not registered with Bukkit ServicesManager. "
                        + "Ensure MineBridge-Core is installed and that bootstrap lookup is "
                        + "performed during plugin onLoad() before initialization completes."));
    }
}
