package com.minebridge.api.extension;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Semantic version ({@code MAJOR.MINOR.PATCH[-PRERELEASE][+BUILD]}) for MineBridge extensions.
 *
 * <p>Kept distinct from {@link com.minebridge.api.ApiVersion} so extension release versions
 * and MineBridge API versions remain separate version domains. Precedence follows Semantic
 * Versioning 2.0.0: prerelease identifiers affect ordering, while build metadata does not.
 */
public final class ExtensionVersion implements Comparable<ExtensionVersion> {

    private static final Pattern SEMVER_PATTERN = Pattern.compile(
            "^(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)"
            + "(?:-([0-9A-Za-z-]+(?:\\.[0-9A-Za-z-]+)*))?"
            + "(?:\\+([0-9A-Za-z-]+(?:\\.[0-9A-Za-z-]+)*))?$");

    private static final Pattern NUMERIC_IDENTIFIER = Pattern.compile("^(0|[1-9]\\d*)$");

    private final int major;
    private final int minor;
    private final int patch;
    private final List<String> prerelease;
    private final String buildMetadata;

    private ExtensionVersion(
            int major,
            int minor,
            int patch,
            List<String> prerelease,
            String buildMetadata) {
        if (major < 0 || minor < 0 || patch < 0) {
            throw new IllegalArgumentException(
                    "Version components must be non-negative: " + major + "." + minor + "." + patch);
        }
        this.major = major;
        this.minor = minor;
        this.patch = patch;
        this.prerelease = List.copyOf(prerelease);
        this.buildMetadata = buildMetadata;
    }

    /**
     * Creates a stable {@code MAJOR.MINOR.PATCH} extension version.
     *
     * @param major non-negative major version
     * @param minor non-negative minor version
     * @param patch non-negative patch version
     * @return the {@link ExtensionVersion}
     */
    public static ExtensionVersion of(int major, int minor, int patch) {
        return new ExtensionVersion(major, minor, patch, List.of(), null);
    }

    /**
     * Parses a Semantic Versioning 2.0.0 string ({@code MAJOR.MINOR.PATCH[-PRERELEASE][+BUILD]}).
     *
     * @param raw the version string
     * @return the parsed {@link ExtensionVersion}
     * @throws NullPointerException if {@code raw} is {@code null}
     * @throws IllegalArgumentException if {@code raw} is malformed or any numeric component overflows
     */
    public static ExtensionVersion parse(String raw) {
        Objects.requireNonNull(raw, "version must not be null");
        Matcher matcher = SEMVER_PATTERN.matcher(raw);
        if (!matcher.matches()) {
            throw new IllegalArgumentException(
                    "Invalid semantic extension version '" + raw
                            + "'; expected MAJOR.MINOR.PATCH[-prerelease][+build]");
        }
        int major;
        int minor;
        int patch;
        try {
            major = Integer.parseInt(matcher.group(1));
            minor = Integer.parseInt(matcher.group(2));
            patch = Integer.parseInt(matcher.group(3));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Version component exceeds 32-bit integer range in '" + raw + "'", ex);
        }

        String preGroup = matcher.group(4);
        List<String> prerelease = List.of();
        if (preGroup != null) {
            String[] parts = preGroup.split("\\.", -1);
            for (String part : parts) {
                if (part.isEmpty()) {
                    throw new IllegalArgumentException("Empty prerelease identifier in '" + raw + "'");
                }
                if (isAllDigits(part) && !NUMERIC_IDENTIFIER.matcher(part).matches()) {
                    throw new IllegalArgumentException(
                            "Numeric prerelease identifier must not have leading zeros in '" + raw + "'");
                }
            }
            prerelease = List.of(parts);
        }

        String build = matcher.group(5);
        return new ExtensionVersion(major, minor, patch, prerelease, build);
    }

    private static boolean isAllDigits(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return !s.isEmpty();
    }

    public int major() {
        return major;
    }

    public int minor() {
        return minor;
    }

    public int patch() {
        return patch;
    }

    public List<String> prerelease() {
        return prerelease;
    }

    public Optional<String> buildMetadata() {
        return Optional.ofNullable(buildMetadata);
    }

    @Override
    public int compareTo(ExtensionVersion other) {
        Objects.requireNonNull(other, "other must not be null");
        int cmp = Integer.compare(this.major, other.major);
        if (cmp != 0) {
            return cmp;
        }
        cmp = Integer.compare(this.minor, other.minor);
        if (cmp != 0) {
            return cmp;
        }
        cmp = Integer.compare(this.patch, other.patch);
        if (cmp != 0) {
            return cmp;
        }
        boolean thisPre = !this.prerelease.isEmpty();
        boolean otherPre = !other.prerelease.isEmpty();
        if (!thisPre && !otherPre) {
            return 0;
        }
        if (!thisPre) {
            return 1;
        }
        if (!otherPre) {
            return -1;
        }
        int minLen = Math.min(this.prerelease.size(), other.prerelease.size());
        for (int i = 0; i < minLen; i++) {
            String a = this.prerelease.get(i);
            String b = other.prerelease.get(i);
            boolean aNum = isAllDigits(a);
            boolean bNum = isAllDigits(b);
            if (aNum && bNum) {
                int numCmp = compareNumericStrings(a, b);
                if (numCmp != 0) {
                    return numCmp;
                }
            } else if (aNum) {
                return -1;
            } else if (bNum) {
                return 1;
            } else {
                int lexCmp = a.compareTo(b);
                if (lexCmp != 0) {
                    return lexCmp;
                }
            }
        }
        return Integer.compare(this.prerelease.size(), other.prerelease.size());
    }

    private static int compareNumericStrings(String a, String b) {
        if (a.length() != b.length()) {
            return Integer.compare(a.length(), b.length());
        }
        return a.compareTo(b);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ExtensionVersion other)) {
            return false;
        }
        return this.compareTo(other) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(major, minor, patch, prerelease);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(major).append('.').append(minor).append('.').append(patch);
        if (!prerelease.isEmpty()) {
            sb.append('-').append(String.join(".", prerelease));
        }
        if (buildMetadata != null) {
            sb.append('+').append(buildMetadata);
        }
        return sb.toString();
    }
}
