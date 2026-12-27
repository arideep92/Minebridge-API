package com.minebridge.api.extension;

import java.util.Objects;
import java.util.Optional;

/**
 * Bounded or half-bounded semantic version range ({@code [minInclusive, maxExclusive)})
 * for declaring {@link ExtensionDependency} constraints.
 */
public final class ExtensionVersionRange {

    private static final ExtensionVersionRange ANY = new ExtensionVersionRange(null, null);

    private final ExtensionVersion minimumInclusive;
    private final ExtensionVersion maximumExclusive;

    private ExtensionVersionRange(
            ExtensionVersion minimumInclusive,
            ExtensionVersion maximumExclusive) {
        if (minimumInclusive != null && maximumExclusive != null
                && minimumInclusive.compareTo(maximumExclusive) >= 0) {
            throw new IllegalArgumentException(
                    "minimumInclusive (" + minimumInclusive
                            + ") must be strictly less than maximumExclusive (" + maximumExclusive + ")");
        }
        this.minimumInclusive = minimumInclusive;
        this.maximumExclusive = maximumExclusive;
    }

    /**
     * Returns an unbounded range matching any valid {@link ExtensionVersion}.
     *
     * @return the unbounded range
     */
    public static ExtensionVersionRange any() {
        return ANY;
    }

    /**
     * Creates a range with an optional inclusive minimum and optional exclusive maximum.
     *
     * @param minimumInclusive inclusive lower bound, or {@code null} for unbounded
     * @param maximumExclusive exclusive upper bound, or {@code null} for unbounded
     * @return the {@link ExtensionVersionRange}
     */
    public static ExtensionVersionRange of(
            ExtensionVersion minimumInclusive,
            ExtensionVersion maximumExclusive) {
        if (minimumInclusive == null && maximumExclusive == null) {
            return ANY;
        }
        return new ExtensionVersionRange(minimumInclusive, maximumExclusive);
    }

    /**
     * Parses a version range expression supporting {@code >=X.Y.Z}, {@code <X.Y.Z},
     * or {@code >=X.Y.Z <A.B.C}.
     *
     * @param expression the range expression
     * @return the parsed {@link ExtensionVersionRange}
     * @throws NullPointerException if {@code expression} is {@code null}
     * @throws IllegalArgumentException if {@code expression} is blank or invalid
     */
    public static ExtensionVersionRange parse(String expression) {
        Objects.requireNonNull(expression, "expression must not be null");
        String trimmed = expression.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Version range expression must not be blank");
        }
        String[] tokens = trimmed.split("\\s+");
        if (tokens.length > 2) {
            throw new IllegalArgumentException(
                    "Invalid version range '" + expression
                            + "'; expected '>=min', '<max', or '>=min <max'");
        }
        ExtensionVersion min = null;
        ExtensionVersion max = null;
        for (String token : tokens) {
            if (token.startsWith(">=")) {
                if (min != null) {
                    throw new IllegalArgumentException("Duplicate lower bound in '" + expression + "'");
                }
                min = ExtensionVersion.parse(token.substring(2));
            } else if (token.startsWith("<") && !token.startsWith("<=")) {
                if (max != null) {
                    throw new IllegalArgumentException("Duplicate upper bound in '" + expression + "'");
                }
                max = ExtensionVersion.parse(token.substring(1));
            } else {
                throw new IllegalArgumentException(
                        "Unsupported version constraint '" + token + "' in '" + expression
                                + "'; only '>=' (inclusive) and '<' (exclusive) are supported");
            }
        }
        return of(min, max);
    }

    /**
     * Returns whether the given version satisfies this range.
     *
     * @param version the version to test
     * @return {@code true} if within {@code [minimumInclusive, maximumExclusive)}
     */
    public boolean contains(ExtensionVersion version) {
        Objects.requireNonNull(version, "version must not be null");
        if (minimumInclusive != null && version.compareTo(minimumInclusive) < 0) {
            return false;
        }
        if (maximumExclusive != null && version.compareTo(maximumExclusive) >= 0) {
            return false;
        }
        return true;
    }

    public Optional<ExtensionVersion> minimumInclusive() {
        return Optional.ofNullable(minimumInclusive);
    }

    public Optional<ExtensionVersion> maximumExclusive() {
        return Optional.ofNullable(maximumExclusive);
    }

    public boolean isUnbounded() {
        return minimumInclusive == null && maximumExclusive == null;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ExtensionVersionRange other)) {
            return false;
        }
        return Objects.equals(minimumInclusive, other.minimumInclusive)
                && Objects.equals(maximumExclusive, other.maximumExclusive);
    }

    @Override
    public int hashCode() {
        return Objects.hash(minimumInclusive, maximumExclusive);
    }

    @Override
    public String toString() {
        if (isUnbounded()) {
            return "*";
        }
        if (minimumInclusive != null && maximumExclusive != null) {
            return ">=" + minimumInclusive + " <" + maximumExclusive;
        }
        if (minimumInclusive != null) {
            return ">=" + minimumInclusive;
        }
        return "<" + maximumExclusive;
    }
}
