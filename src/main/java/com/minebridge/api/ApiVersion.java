package com.minebridge.api;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Immutable semantic version representation ({@code MAJOR.MINOR.PATCH}) for the MineBridge API.
 *
 * <p>Versions follow Semantic Versioning 2.0.0:
 * <ul>
 *   <li>{@code major} — incremented for breaking changes to public API contracts.</li>
 *   <li>{@code minor} — incremented for backwards-compatible feature additions.</li>
 *   <li>{@code patch} — incremented for backwards-compatible fixes and refinements.</li>
 * </ul>
 *
 * @param major non-negative major version component
 * @param minor non-negative minor version component
 * @param patch non-negative patch version component
 */
public record ApiVersion(int major, int minor, int patch) implements Comparable<ApiVersion> {

    private static final Pattern STRICT_SEMVER_PATTERN =
            Pattern.compile("^(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)$");

    /**
     * Validates that all version components are non-negative.
     *
     * @throws IllegalArgumentException if {@code major}, {@code minor}, or {@code patch} is negative
     */
    public ApiVersion {
        if (major < 0 || minor < 0 || patch < 0) {
            throw new IllegalArgumentException(
                    "Version components must be non-negative: " + major + "." + minor + "." + patch);
        }
    }

    /**
     * Parses a strict {@code MAJOR.MINOR.PATCH} semantic version string.
     *
     * <p>Leading/trailing whitespace, {@code v} prefixes, leading zeros (such as {@code 01}),
     * pre-release suffixes, and build metadata are rejected.
     *
     * @param version the version string to parse
     * @return the parsed {@link ApiVersion}
     * @throws NullPointerException if {@code version} is {@code null}
     * @throws IllegalArgumentException if {@code version} does not match {@code MAJOR.MINOR.PATCH}
     *         or any component overflows {@code int}
     */
    public static ApiVersion parse(String version) {
        Objects.requireNonNull(version, "version must not be null");
        Matcher matcher = STRICT_SEMVER_PATTERN.matcher(version);
        if (!matcher.matches()) {
            throw new IllegalArgumentException(
                    "Invalid semantic version '" + version + "'; expected strict MAJOR.MINOR.PATCH format");
        }
        try {
            int major = Integer.parseInt(matcher.group(1));
            int minor = Integer.parseInt(matcher.group(2));
            int patch = Integer.parseInt(matcher.group(3));
            return new ApiVersion(major, minor, patch);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Version component exceeds 32-bit integer range in '" + version + "'", ex);
        }
    }

    /**
     * Checks whether this runtime API version satisfies the specified minimum required version.
     *
     * <p>Compatibility requires:
     * <ul>
     *   <li>The {@code major} version matches {@code minimumRequired.major()}</li>
     *   <li>This {@code minor} version is greater than {@code minimumRequired.minor()}, or equal
     *       with this {@code patch} version greater than or equal to {@code minimumRequired.patch()}</li>
     * </ul>
     *
     * @param minimumRequired the minimum API version required by a caller or extension
     * @return {@code true} if this version is compatible with {@code minimumRequired}
     * @throws NullPointerException if {@code minimumRequired} is {@code null}
     */
    public boolean isCompatibleWith(ApiVersion minimumRequired) {
        Objects.requireNonNull(minimumRequired, "minimumRequired must not be null");
        if (this.major != minimumRequired.major) {
            return false;
        }
        if (this.minor != minimumRequired.minor) {
            return this.minor > minimumRequired.minor;
        }
        return this.patch >= minimumRequired.patch;
    }

    @Override
    public int compareTo(ApiVersion other) {
        Objects.requireNonNull(other, "other must not be null");
        int majorCmp = Integer.compare(this.major, other.major);
        if (majorCmp != 0) {
            return majorCmp;
        }
        int minorCmp = Integer.compare(this.minor, other.minor);
        if (minorCmp != 0) {
            return minorCmp;
        }
        return Integer.compare(this.patch, other.patch);
    }
}
