package com.minebridge.api.extension;

import com.minebridge.api.ApiVersion;

import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Immutable metadata descriptor identifying a MineBridge extension.
 *
 * <h2>ID Formatting Rules</h2>
 * <p>Extension IDs must be unique, lowercase, 1 to 64 characters long, start with a lowercase
 * ASCII letter or digit, and contain only lowercase ASCII letters, digits, hyphens ({@code -}),
 * or underscores ({@code _}): {@code ^[a-z0-9][a-z0-9_-]{0,63}$}.
 *
 * <h2>Version Requirements</h2>
 * <p>{@link #getMinimumApiVersion()} specifies the minimum {@link ApiVersion} required by this
 * extension. {@code MineBridge-Core} uses {@link ApiVersion#isCompatibleWith(ApiVersion)} to
 * verify runtime compatibility before enabling the extension.
 */
public final class ExtensionDescriptor {

    private static final Pattern ID_PATTERN = Pattern.compile("^[a-z0-9][a-z0-9_-]{0,63}$");

    private final String id;
    private final String name;
    private final String version;
    private final ApiVersion minimumApiVersion;
    private final String description;

    private ExtensionDescriptor(Builder builder) {
        this.id = validateId(builder.id);
        this.name = validateRequiredText(builder.name, "name");
        this.version = validateRequiredText(builder.version, "version");
        this.minimumApiVersion = Objects.requireNonNull(
                builder.minimumApiVersion, "minimumApiVersion must not be null");
        this.description = normalizeOptional(builder.description);
    }

    /**
     * Creates a new {@link Builder} for constructing an {@link ExtensionDescriptor}.
     *
     * @return a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns the unique extension identifier.
     *
     * @return the validated extension ID; never {@code null}
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the human-readable display name of the extension.
     *
     * @return the display name; never {@code null} or blank
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the extension's own version string.
     *
     * @return the extension version; never {@code null} or blank
     */
    public String getVersion() {
        return version;
    }

    /**
     * Returns the minimum {@link ApiVersion} required by this extension.
     *
     * @return the minimum required API version; never {@code null}
     */
    public ApiVersion getMinimumApiVersion() {
        return minimumApiVersion;
    }

    /**
     * Returns the optional description of this extension.
     *
     * @return an {@link Optional} containing the trimmed description, or {@link Optional#empty()}
     */
    public Optional<String> getDescription() {
        return Optional.ofNullable(description);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ExtensionDescriptor that)) {
            return false;
        }
        return id.equals(that.id)
                && name.equals(that.name)
                && version.equals(that.version)
                && minimumApiVersion.equals(that.minimumApiVersion)
                && Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, version, minimumApiVersion, description);
    }

    @Override
    public String toString() {
        return "ExtensionDescriptor["
                + "id=" + id
                + ", name=" + name
                + ", version=" + version
                + ", minimumApiVersion=" + minimumApiVersion
                + (description != null ? ", description=" + description : "")
                + "]";
    }

    private static String validateId(String id) {
        Objects.requireNonNull(id, "id must not be null");
        if (!ID_PATTERN.matcher(id).matches()) {
            throw new IllegalArgumentException(
                    "Invalid extension id '" + id
                            + "'; expected 1-64 chars matching ^[a-z0-9][a-z0-9_-]{0,63}$");
        }
        return id;
    }

    private static String validateRequiredText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return trimmed;
    }

    private static String normalizeOptional(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /**
     * Builder for {@link ExtensionDescriptor}.
     */
    public static final class Builder {

        private String id;
        private String name;
        private String version;
        private ApiVersion minimumApiVersion;
        private String description;

        private Builder() {
        }

        /**
         * Sets the unique extension ID.
         *
         * @param id the extension ID matching {@code ^[a-z0-9][a-z0-9_-]{0,63}$}
         * @return this builder
         */
        public Builder id(String id) {
            this.id = id;
            return this;
        }

        /**
         * Sets the human-readable display name.
         *
         * @param name the display name
         * @return this builder
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Sets the extension version string.
         *
         * @param version the extension version
         * @return this builder
         */
        public Builder version(String version) {
            this.version = version;
            return this;
        }

        /**
         * Sets the minimum required {@link ApiVersion}.
         *
         * @param minimumApiVersion the minimum required MineBridge API version
         * @return this builder
         */
        public Builder minimumApiVersion(ApiVersion minimumApiVersion) {
            this.minimumApiVersion = minimumApiVersion;
            return this;
        }

        /**
         * Sets an optional description for the extension.
         *
         * @param description the description, or {@code null}
         * @return this builder
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * Validates all fields and builds an immutable {@link ExtensionDescriptor}.
         *
         * @return the constructed {@link ExtensionDescriptor}
         * @throws NullPointerException if a required field is {@code null}
         * @throws IllegalArgumentException if any field fails validation
         */
        public ExtensionDescriptor build() {
            return new ExtensionDescriptor(this);
        }
    }
}
