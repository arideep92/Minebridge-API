package com.minebridge.api.extension;

import java.util.Objects;

/**
 * Public, extension-safe contract for inspecting an extension's Core-managed
 * lifecycle state and triggering a serialized, transactional reload through
 * {@code MineBridge-Core}.
 *
 * <p>Extensions should obtain this service via
 * {@link com.minebridge.api.MineBridgeAPI#getExtensionLifecycleService()} rather
 * than accessing any Core implementation class reflectively.
 */
public interface ExtensionLifecycleService {

    /**
     * Core-managed lifecycle state of a registered extension.
     */
    enum LifecycleState {
        /** Registered with bootstrap, not yet enabled. */
        NOT_ENABLED,
        /** Currently executing its enable callback. */
        ENABLING,
        /** Enabled and eligible to receive dispatches and reload requests. */
        ENABLED,
        /** Currently executing a transactional reload. */
        RELOADING,
        /** Currently executing its disable callback. */
        DISABLING,
        /** Disabled; must not be reloaded until explicitly enabled again. */
        DISABLED,
        /** Extension ID is unknown or state cannot be determined. */
        UNKNOWN
    }

    /**
     * Outcome status of a lifecycle reload request.
     */
    enum ReloadStatus {
        /** The extension reloaded and Core committed the new state. */
        SUCCESS,
        /** No extension with the given ID is registered. */
        NOT_FOUND,
        /** The extension is not in a reloadable state (for example, disabled). */
        INVALID_STATE,
        /** Another lifecycle operation is already in progress for this extension. */
        CONFLICTING_OPERATION,
        /** Core is shutting down and cannot reload extensions. */
        SHUTDOWN_IN_PROGRESS,
        /** Reload failed and Core rolled back registrations and dispatch state. */
        FAILED
    }

    /**
     * Structured result returned by {@link #reloadExtension(String)}.
     *
     * @param status      reload outcome status; never {@code null}
     * @param extensionId target extension ID; never {@code null}
     * @param message     human-readable diagnostic message; never {@code null}
     */
    record ReloadResult(ReloadStatus status, String extensionId, String message) {
        public ReloadResult {
            Objects.requireNonNull(status, "status must not be null");
            Objects.requireNonNull(extensionId, "extensionId must not be null");
            Objects.requireNonNull(message, "message must not be null");
        }

        /**
         * Returns {@code true} only when {@link #status()} is {@link ReloadStatus#SUCCESS}.
         *
         * @return whether the reload succeeded
         */
        public boolean isSuccess() {
            return status == ReloadStatus.SUCCESS;
        }
    }

    /**
     * Returns the current Core-managed lifecycle state for {@code extensionId}.
     *
     * @param extensionId target extension ID; must not be {@code null}
     * @return current {@link LifecycleState}; never {@code null}
     */
    LifecycleState getLifecycleState(String extensionId);

    /**
     * Reloads an enabled extension through Core's serialized lifecycle transaction.
     *
     * <p>Disabled extensions are rejected with {@link ReloadStatus#INVALID_STATE}.
     * Concurrent reloads for the same extension are rejected with
     * {@link ReloadStatus#CONFLICTING_OPERATION}. Failed reload callbacks preserve
     * the previous committed registrations and dispatch state whenever rollback is possible.
     *
     * @param extensionId target extension ID; must not be {@code null}
     * @return structured {@link ReloadResult}; never {@code null}
     */
    ReloadResult reloadExtension(String extensionId);
}
