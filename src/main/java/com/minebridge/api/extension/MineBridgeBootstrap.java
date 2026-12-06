package com.minebridge.api.extension;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Bootstrap contract allowing extensions to register themselves and declare required
 * {@link MineBridgeCapability} entries during Bukkit's {@code onLoad()} phase, before
 * {@code MineBridge-Core} initializes JDA.
 *
 * <h2>Intended Bootstrap Lifecycle</h2>
 * <ol>
 *   <li>{@code MineBridge-Core} registers {@link MineBridgeBootstrap} with Bukkit's
 *       {@link org.bukkit.plugin.ServicesManager} during its {@code onLoad()}.</li>
 *   <li>Extensions discover the service via {@link MineBridgeBootstrapProvider} during their own
 *       {@code onLoad()}.</li>
 *   <li>Extensions register their {@link ExtensionDescriptor} and required
 *       {@link MineBridgeCapability} declarations.</li>
 *   <li>{@code MineBridge-Core} closes registration ({@link #isOpen()} becomes {@code false})
 *       after extension registration completes.</li>
 *   <li>{@code MineBridge-Core} aggregates capabilities across all registered extensions and
 *       initializes JDA only after registration closes.</li>
 *   <li>Extensions receive their {@link MineBridgeExtensionContext} during their
 *       {@link MineBridgeExtension#onExtensionEnable(MineBridgeExtensionContext)} callback.</li>
 * </ol>
 *
 * <p>Actual lifecycle ordering, service registration, and capability aggregation across extensions
 * are responsibilities of {@code MineBridge-Core}, not this API.
 *
 * <h2>Capability Aggregation and Immutability</h2>
 * <p>Duplicate capabilities are rejected only within a single extension's registration. Multiple
 * extensions may independently request the same {@link MineBridgeCapability}; {@code MineBridge-Core}
 * aggregates all requested capabilities before starting JDA. Once {@link #isOpen()} returns
 * {@code false}, further {@code register(...)} calls must fail with {@link IllegalStateException},
 * and all accepted {@link Registration} snapshots are immutable.
 */
public interface MineBridgeBootstrap {

    /**
     * Returns whether bootstrap registration is currently open.
     *
     * @return {@code true} if extensions may still register capabilities; {@code false} once
     *         bootstrap registration has been closed
     */
    boolean isOpen();

    /**
     * Registers an extension and its required capabilities for the upcoming MineBridge startup.
     *
     * @param descriptor the immutable extension descriptor; must not be {@code null}
     * @param extension the extension lifecycle implementation; must not be {@code null}
     * @param requiredCapabilities the capabilities required by the extension; must not be
     *        {@code null} or contain {@code null} or duplicate entries
     * @return an immutable {@link Registration} snapshot of the accepted declaration
     * @throws NullPointerException if any argument or capability element is {@code null}
     * @throws IllegalArgumentException if {@code requiredCapabilities} contains duplicates
     * @throws IllegalStateException if bootstrap registration is closed ({@code !isOpen()}) or
     *         an extension with the same {@link ExtensionDescriptor#getId()} is already registered
     */
    Registration register(
            ExtensionDescriptor descriptor,
            MineBridgeExtension extension,
            Collection<MineBridgeCapability> requiredCapabilities);

    /**
     * Convenience overload for registering an extension with varargs capabilities.
     *
     * @param descriptor the immutable extension descriptor; must not be {@code null}
     * @param extension the extension lifecycle implementation; must not be {@code null}
     * @param requiredCapabilities zero or more required capabilities; must not be {@code null}
     *        or contain {@code null} or duplicate entries
     * @return an immutable {@link Registration} snapshot of the accepted declaration
     * @throws NullPointerException if any argument or capability element is {@code null}
     * @throws IllegalArgumentException if {@code requiredCapabilities} contains duplicates
     * @throws IllegalStateException if bootstrap registration is closed or the extension ID
     *         is already registered
     */
    default Registration register(
            ExtensionDescriptor descriptor,
            MineBridgeExtension extension,
            MineBridgeCapability... requiredCapabilities) {
        Objects.requireNonNull(requiredCapabilities, "requiredCapabilities must not be null");
        return register(descriptor, extension, Arrays.asList(requiredCapabilities));
    }

    /**
     * Immutable snapshot of a completed extension bootstrap registration.
     *
     * <p>Once created, a {@link Registration} cannot be modified. The capability set returned
     * by {@link #getRequiredCapabilities()} is unmodifiable.
     */
    final class Registration {

        private final ExtensionDescriptor descriptor;
        private final MineBridgeExtension extension;
        private final Set<MineBridgeCapability> requiredCapabilities;

        private Registration(
                ExtensionDescriptor descriptor,
                MineBridgeExtension extension,
                Set<MineBridgeCapability> requiredCapabilities) {
            this.descriptor = descriptor;
            this.extension = extension;
            this.requiredCapabilities = requiredCapabilities;
        }

        /**
         * Creates an immutable {@link Registration} from the given declaration inputs,
         * validating non-nullness and rejecting duplicate capabilities.
         *
         * @param descriptor the extension descriptor
         * @param extension the extension instance
         * @param requiredCapabilities the declared capabilities
         * @return an immutable {@link Registration}
         * @throws NullPointerException if any argument or capability element is {@code null}
         * @throws IllegalArgumentException if {@code requiredCapabilities} contains duplicates
         */
        public static Registration of(
                ExtensionDescriptor descriptor,
                MineBridgeExtension extension,
                Collection<MineBridgeCapability> requiredCapabilities) {
            Objects.requireNonNull(descriptor, "descriptor must not be null");
            Objects.requireNonNull(extension, "extension must not be null");
            Objects.requireNonNull(requiredCapabilities, "requiredCapabilities must not be null");

            Set<MineBridgeCapability> deduplicated = new LinkedHashSet<>(requiredCapabilities.size());
            for (MineBridgeCapability capability : requiredCapabilities) {
                Objects.requireNonNull(capability, "requiredCapabilities must not contain null");
                if (!deduplicated.add(capability)) {
                    throw new IllegalArgumentException(
                            "Duplicate capability declared: " + capability.getKey());
                }
            }
            return new Registration(descriptor, extension, Collections.unmodifiableSet(deduplicated));
        }

        /**
         * Returns the extension's immutable metadata descriptor.
         *
         * @return the {@link ExtensionDescriptor}; never {@code null}
         */
        public ExtensionDescriptor getDescriptor() {
            return descriptor;
        }

        /**
         * Returns the registered extension instance.
         *
         * @return the {@link MineBridgeExtension}; never {@code null}
         */
        public MineBridgeExtension getExtension() {
            return extension;
        }

        /**
         * Returns an unmodifiable set of capabilities declared by this extension.
         *
         * @return an unmodifiable {@link Set} of {@link MineBridgeCapability}; never {@code null}
         */
        public Set<MineBridgeCapability> getRequiredCapabilities() {
            return requiredCapabilities;
        }
    }
}
