package com.minebridge.api;

import com.minebridge.api.extension.ExtensionLifecycleService;

/**
 * Central public contract for the MineBridge Minecraft-to-Discord ecosystem.
 *
 * <p>This interface is implemented by {@code MineBridge-Core} and registered with Bukkit's
 * {@link org.bukkit.plugin.ServicesManager}. Extensions should obtain the active instance
 * through {@link MineBridgeProvider#get()} or {@link MineBridgeProvider#require()} rather
 * than depending on any core plugin implementation class.
 */
public interface MineBridgeAPI {

    /**
     * Returns the semantic version of the MineBridge API implemented at runtime.
     *
     * <p>Extensions can use {@link ApiVersion#isCompatibleWith(ApiVersion)} to verify
     * runtime compatibility before invoking newer API features.
     *
     * @return the runtime {@link ApiVersion}; never {@code null}
     */
    ApiVersion getApiVersion();

    /**
     * Returns the version string of the running {@code MineBridge-Core} implementation.
     *
     * @return the core implementation version string; never {@code null}
     */
    String getCoreVersion();

    /**
     * Returns the active Discord integration mode configured in {@code MineBridge-Core}.
     *
     * @return the active {@link IntegrationMode}; never {@code null}
     */
    IntegrationMode getIntegrationMode();

    /**
     * Returns the public {@link ExtensionLifecycleService} for inspecting extension
     * lifecycle states and requesting serialized, Core-managed extension reloads.
     *
     * @return the {@link ExtensionLifecycleService}; never {@code null}
     * @throws UnsupportedOperationException if this runtime does not implement
     *         {@code MineBridge-API 1.3.0} lifecycle management
     */
    default ExtensionLifecycleService getExtensionLifecycleService() {
        throw new UnsupportedOperationException(
                "Extension lifecycle service is not supported by this runtime");
    }
}
