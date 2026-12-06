package com.minebridge.api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiVersionTest {

    @Test
    void constructorAcceptsZeroAndPositiveComponents() {
        ApiVersion zero = new ApiVersion(0, 0, 0);
        assertEquals(0, zero.major());
        assertEquals(0, zero.minor());
        assertEquals(0, zero.patch());

        ApiVersion version = new ApiVersion(1, 2, 3);
        assertEquals(1, version.major());
        assertEquals(2, version.minor());
        assertEquals(3, version.patch());
    }

    @ParameterizedTest
    @CsvSource({
        "-1, 0, 0",
        "0, -1, 0",
        "0, 0, -1",
        "-5, -2, -1"
    })
    void constructorRejectsNegativeComponents(int major, int minor, int patch) {
        assertThrows(IllegalArgumentException.class, () -> new ApiVersion(major, minor, patch));
    }

    @ParameterizedTest
    @CsvSource({
        "0.0.0, 0, 0, 0",
        "1.0.0, 1, 0, 0",
        "2.14.37, 2, 14, 37"
    })
    void parseValidStrictSemver(String input, int expectedMajor, int expectedMinor, int expectedPatch) {
        assertEquals(new ApiVersion(expectedMajor, expectedMinor, expectedPatch), ApiVersion.parse(input));
    }

    @Test
    void parseRejectsNull() {
        assertThrows(NullPointerException.class, () -> ApiVersion.parse(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "",
        "   ",
        " 1.0.0",
        "1.0.0 ",
        "v1.0.0",
        "1.0",
        "1",
        "1.0.0.0",
        "01.0.0",
        "1.02.0",
        "1.0.03",
        "1.0.0-SNAPSHOT",
        "1.0.0+build1",
        "1.a.0",
        "-1.0.0",
        "1.-2.0",
        "99999999999.0.0"
    })
    void parseRejectsMalformedVersions(String input) {
        assertThrows(IllegalArgumentException.class, () -> ApiVersion.parse(input));
    }

    @Test
    void compareToOrdersByMajorMinorPatch() {
        ApiVersion v100 = new ApiVersion(1, 0, 0);
        ApiVersion v101 = new ApiVersion(1, 0, 1);
        ApiVersion v110 = new ApiVersion(1, 1, 0);
        ApiVersion v200 = new ApiVersion(2, 0, 0);

        assertEquals(0, v100.compareTo(new ApiVersion(1, 0, 0)));
        assertTrue(v100.compareTo(v101) < 0);
        assertTrue(v101.compareTo(v100) > 0);
        assertTrue(v101.compareTo(v110) < 0);
        assertTrue(v110.compareTo(v200) < 0);
        assertThrows(NullPointerException.class, () -> v100.compareTo(null));
    }

    @Test
    void compatibilityFollowsSemverMajorBoundary() {
        ApiVersion runtime = new ApiVersion(1, 2, 3);

        // Exact match and lower minor/patch within same major are compatible
        assertTrue(runtime.isCompatibleWith(new ApiVersion(1, 2, 3)));
        assertTrue(runtime.isCompatibleWith(new ApiVersion(1, 2, 0)));
        assertTrue(runtime.isCompatibleWith(new ApiVersion(1, 1, 99)));
        assertTrue(runtime.isCompatibleWith(new ApiVersion(1, 0, 0)));

        // Higher patch or minor within same major are incompatible
        assertFalse(runtime.isCompatibleWith(new ApiVersion(1, 2, 4)));
        assertFalse(runtime.isCompatibleWith(new ApiVersion(1, 3, 0)));

        // Different major versions (either direction) are incompatible
        assertFalse(runtime.isCompatibleWith(new ApiVersion(0, 9, 0)));
        assertFalse(runtime.isCompatibleWith(new ApiVersion(2, 0, 0)));
        assertFalse(new ApiVersion(2, 0, 0).isCompatibleWith(new ApiVersion(1, 0, 0)));

        assertThrows(NullPointerException.class, () -> runtime.isCompatibleWith(null));
    }

    @Test
    void recordSemanticsProvideEqualsHashCodeAndToString() {
        ApiVersion a = new ApiVersion(1, 2, 3);
        ApiVersion b = new ApiVersion(1, 2, 3);
        ApiVersion c = new ApiVersion(1, 2, 4);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertEquals("ApiVersion[major=1, minor=2, patch=3]", a.toString());
    }
}
