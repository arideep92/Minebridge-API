package com.minebridge.api.extension;

/**
 * Lifecycle contract implemented by extensions integrating with {@code MineBridge-Core}.
 *
 * <p>Method names are intentionally prefixed with {@code onExtension*} to avoid collisions
 * with Bukkit's {@code JavaPlugin} lifecycle methods ({@code onLoad}, {@code onEnable},
 * {@code onDisable}) when an extension is also a Bukkit plugin.
 */
public interface MineBridgeExtension {

    /**
     * Called by {@code MineBridge-Core} when the extension is enabled and {@code MineBridgeAPI}
     * is ready for use.
     *
     * <p>If this method throws an exception, {@code MineBridge-Core} should log the failure
     * and treat the extension as failed/disabled without crashing other extensions.
     *
     * @param context the immutable extension context; never {@code null}
     * @throws Exception if extension initialization fails
     */
    void onExtensionEnable(MineBridgeExtensionContext context) throws Exception;

    /**
     * Called by {@code MineBridge-Core} when MineBridge configuration or services are reloaded.
     *
     * <p>If this method throws an exception, {@code MineBridge-Core} should log the error and
     * report the reload failure for this extension.
     *
     * @param context the refreshed extension context; never {@code null}
     * @throws Exception if the extension fails to reload cleanly
     */
    void onExtensionReload(MineBridgeExtensionContext context) throws Exception;

    /**
     * Called by {@code MineBridge-Core} when the extension is being disabled or the server
     * is shutting down.
     *
     * <p>Implementations should perform best-effort resource cleanup and handle internal errors
     * gracefully without throwing checked exceptions.
     */
    void onExtensionDisable();
}
