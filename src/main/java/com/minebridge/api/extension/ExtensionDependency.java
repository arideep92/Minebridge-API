package com.minebridge.api.extension;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Immutable declaration of an extension-to-extension dependency and its
 * {@link ExtensionVersionRange} constraint.
 */
public final class ExtensionDependency {

    private static final Pattern ID_PATTERN = Pattern.compile("^[a-z0-9][a-z0-9_-]{0,63}$");

    private final String extensionId;
    private final boolean required;
    private final ExtensionVersionRange versionRange;

    private ExtensionDependency(
            String extensionId,
            boolean required,
            ExtensionVersionRange versionRange) {
        Objects.requireNonNull(extensionId, "extensionId must not be null");
        if (!ID_PATTERN.matcher(extensionId).matches()) {
            throw new IllegalArgumentException(
                    "Invalid dependency extensionId '" + extensionId
                            + "'; expected 1-64 chars matching ^[a-z0-9][a-z0-9_-]{0,63}$");
        }
        this.extensionId = extensionId;
        this.required = required;
        this.versionRange = Objects.requireNonNull(versionRange, "versionRange must not be null");
    }

    public static ExtensionDependency required(String extensionId) {
        return new ExtensionDependency(extensionId, true, ExtensionVersionRange.any());
    }

    public static ExtensionDependency required(String extensionId, ExtensionVersionRange versionRange) {
        return new ExtensionDependency(extensionId, true, versionRange);
    }

    public static ExtensionDependency required(String extensionId, String versionRange) {
        return new ExtensionDependency(extensionId, true, ExtensionVersionRange.parse(versionRange));
    }

    public static ExtensionDependency optional(String extensionId) {
        return new ExtensionDependency(extensionId, false, ExtensionVersionRange.any());
    }

    public static ExtensionDependency optional(String extensionId, ExtensionVersionRange versionRange) {
        return new ExtensionDependency(extensionId, false, versionRange);
    }

    public static ExtensionDependency optional(String extensionId, String versionRange) {
        return new ExtensionDependency(extensionId, false, ExtensionVersionRange.parse(versionRange));
    }

    public String extensionId() {
        return extensionId;
    }

    public boolean isRequired() {
        return required;
    }

    public ExtensionVersionRange versionRange() {
        return versionRange;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ExtensionDependency other)) {
            return false;
        }
        return required == other.required
                && extensionId.equals(other.extensionId)
                && versionRange.equals(other.versionRange);
    }

    @Override
    public int hashCode() {
        return Objects.hash(extensionId, required, versionRange);
    }

    @Override
    public String toString() {
        return (required ? "required:" : "optional:") + extensionId
                + (versionRange.isUnbounded() ? "" : " (" + versionRange + ")");
    }
}
