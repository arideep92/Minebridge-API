package com.minebridge.api;

import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.ServicesManager;

import java.util.Objects;
import java.util.Optional;

/**
 * Static lookup utility for obtaining the active {@link MineBridgeAPI} instance from Bukkit's
 * {@link ServicesManager}.
 *
 * <h2>Registration and Lifecycle</h2>
 * <p>{@code MineBridge-Core} is expected to register its {@link MineBridgeAPI} implementation
 * with {@link ServicesManager} during plugin enable ({@code onEnable}) and unregister it during
 * plugin disable ({@code onDisable}).
 *
 * <p>This provider intentionally performs a live {@link ServicesManager} lookup on each call
 * without static caching so that plugin reloads or service replacements never return a stale
 * {@link MineBridgeAPI} instance.
 */
public final class MineBridgeProvider {

    private MineBridgeProvider() {
        throw new UnsupportedOperationException("MineBridgeProvider is a static utility class");
    }

    /**
     * Retrieves the currently registered {@link MineBridgeAPI} instance from Bukkit's
     * {@link ServicesManager}, if present.
     *
     * @return an {@link Optional} containing the active {@link MineBridgeAPI}, or
     *         {@link Optional#empty()} if the server is unavailable or no provider is registered
     */
    public static Optional<MineBridgeAPI> get() {
        if (Bukkit.getServer() == null) {
            return Optional.empty();
        }
        return get(Bukkit.getServicesManager());
    }

    /**
     * Retrieves the currently registered {@link MineBridgeAPI} instance from Bukkit's
     * {@link ServicesManager}, throwing an exception if none is available.
     *
     * @return the active {@link MineBridgeAPI} instance
     * @throws IllegalStateException if no {@link MineBridgeAPI} provider is currently registered
     */
    public static MineBridgeAPI require() {
        return get().orElseThrow(() -> new IllegalStateException(
                "MineBridgeAPI is not registered with Bukkit ServicesManager. "
                        + "Ensure MineBridge-Core is installed and enabled."));
    }

    static Optional<MineBridgeAPI> get(ServicesManager servicesManager) {
        Objects.requireNonNull(servicesManager, "servicesManager must not be null");
        RegisteredServiceProvider<MineBridgeAPI> registration =
                servicesManager.getRegistration(MineBridgeAPI.class);
        if (registration == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(registration.getProvider());
    }

    static MineBridgeAPI require(ServicesManager servicesManager) {
        return get(servicesManager).orElseThrow(() -> new IllegalStateException(
                "MineBridgeAPI is not registered with Bukkit ServicesManager. "
                        + "Ensure MineBridge-Core is installed and enabled."));
    }
}
