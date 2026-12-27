package com.minebridge.api.extension;

import com.minebridge.api.ApiVersion;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExtensionVersionAndDependencyTest {

    @Test
    void parsesValidSemanticVersions() {
        ExtensionVersion plain = ExtensionVersion.parse("1.2.3");
        assertEquals(1, plain.major());
        assertEquals(2, plain.minor());
        assertEquals(3, plain.patch());
        assertTrue(plain.prerelease().isEmpty());
        assertTrue(plain.buildMetadata().isEmpty());
        assertEquals("1.2.3", plain.toString());

        ExtensionVersion preBuild = ExtensionVersion.parse("2.0.0-rc.1+build.42");
        assertEquals(2, preBuild.major());
        assertEquals(0, preBuild.minor());
        assertEquals(0, preBuild.patch());
        assertEquals(List.of("rc", "1"), preBuild.prerelease());
        assertEquals("build.42", preBuild.buildMetadata().orElseThrow());
        assertEquals("2.0.0-rc.1+build.42", preBuild.toString());
    }

    @Test
    void rejectsMalformedSemanticVersions() {
        assertThrows(NullPointerException.class, () -> ExtensionVersion.parse(null));
        for (String invalid : List.of("", "  ", "1", "1.2", "v1.0.0", "01.0.0", "1.02.0", "1.0.03",
                "1.0.0-", "1.0.0+", "1.0.0-01", "1.0.0-alpha..1", "1.0.0+bad_meta")) {
            assertThrows(IllegalArgumentException.class, () -> ExtensionVersion.parse(invalid),
                    "Expected rejection for: " + invalid);
        }
    }

    @Test
    void semverPrereleasePrecedenceMatchesSpec() {
        List<String> ordered = List.of(
                "1.0.0-alpha",
                "1.0.0-alpha.1",
                "1.0.0-alpha.beta",
                "1.0.0-beta",
                "1.0.0-beta.2",
                "1.0.0-beta.11",
                "1.0.0-rc.1",
                "1.0.0"
        );
        for (int i = 0; i < ordered.size() - 1; i++) {
            ExtensionVersion lower = ExtensionVersion.parse(ordered.get(i));
            ExtensionVersion higher = ExtensionVersion.parse(ordered.get(i + 1));
            assertTrue(lower.compareTo(higher) < 0, lower + " should be < " + higher);
            assertTrue(higher.compareTo(lower) > 0, higher + " should be > " + lower);
        }
    }

    @Test
    void buildMetadataDoesNotAffectPrecedence() {
        ExtensionVersion a = ExtensionVersion.parse("1.2.3+build.1");
        ExtensionVersion b = ExtensionVersion.parse("1.2.3+build.99");
        assertEquals(0, a.compareTo(b));
    }

    @Test
    void versionRangeSupportsInclusiveMinAndExclusiveMax() {
        ExtensionVersionRange range = ExtensionVersionRange.parse(">=1.0.0 <2.0.0");
        assertTrue(range.contains(ExtensionVersion.parse("1.0.0")));
        assertTrue(range.contains(ExtensionVersion.parse("1.9.9")));
        assertFalse(range.contains(ExtensionVersion.parse("1.0.0-rc.1")));
        assertFalse(range.contains(ExtensionVersion.parse("2.0.0")));
        assertFalse(range.contains(ExtensionVersion.parse("0.9.9")));

        ExtensionVersionRange minOnly = ExtensionVersionRange.parse(">=1.2.0");
        assertTrue(minOnly.contains(ExtensionVersion.parse("1.2.0")));
        assertTrue(minOnly.contains(ExtensionVersion.parse("5.0.0")));
        assertFalse(minOnly.contains(ExtensionVersion.parse("1.1.9")));

        ExtensionVersionRange maxOnly = ExtensionVersionRange.parse("<2.0.0");
        assertTrue(maxOnly.contains(ExtensionVersion.parse("0.1.0")));
        assertFalse(maxOnly.contains(ExtensionVersion.parse("2.0.0")));

        assertTrue(ExtensionVersionRange.any().contains(ExtensionVersion.parse("0.0.1-alpha")));
    }

    @Test
    void versionRangeRejectsInvalidBoundsAndSyntax() {
        assertThrows(IllegalArgumentException.class, () -> ExtensionVersionRange.parse(""));
        assertThrows(IllegalArgumentException.class, () -> ExtensionVersionRange.parse("==1.0.0"));
        assertThrows(IllegalArgumentException.class, () -> ExtensionVersionRange.parse(">=2.0.0 <1.0.0"));
        assertThrows(IllegalArgumentException.class, () -> ExtensionVersionRange.parse(">=1.0.0 <1.0.0"));
    }

    @Test
    void descriptorPreservesBackwardCompatibilityAndValidatesNewFields() {
        ExtensionDescriptor legacy = ExtensionDescriptor.builder()
                .id("linked-player")
                .name("LinkedPlayer")
                .version("1.0.0")
                .minimumApiVersion(new ApiVersion(1, 1, 0))
                .build();
        assertTrue(legacy.getMaximumApiVersion().isEmpty());
        assertTrue(legacy.getDependencies().isEmpty());

        ExtensionDescriptor full = ExtensionDescriptor.builder()
                .id("linked-player")
                .name("LinkedPlayer")
                .version("1.0.0")
                .minimumApiVersion(new ApiVersion(1, 1, 0))
                .maximumApiVersion(new ApiVersion(1, 2, 0))
                .requiredDependency("permissions", ">=1.0.0 <2.0.0")
                .optionalDependency("economy", ">=1.0.0")
                .build();
        assertEquals(new ApiVersion(1, 2, 0), full.getMaximumApiVersion().orElseThrow());
        assertEquals(2, full.getDependencies().size());
        assertThrows(UnsupportedOperationException.class,
                () -> full.getDependencies().add(ExtensionDependency.optional("other")));

        assertThrows(IllegalArgumentException.class, () -> ExtensionDescriptor.builder()
                .id("bad-max")
                .name("Bad")
                .version("1.0.0")
                .minimumApiVersion(new ApiVersion(1, 2, 0))
                .maximumApiVersion(new ApiVersion(1, 1, 0))
                .build());

        assertThrows(IllegalArgumentException.class, () -> ExtensionDescriptor.builder()
                .id("self-dep")
                .name("Self")
                .version("1.0.0")
                .minimumApiVersion(new ApiVersion(1, 1, 0))
                .requiredDependency("self-dep")
                .build());

        assertThrows(IllegalArgumentException.class, () -> ExtensionDescriptor.builder()
                .id("dup-dep")
                .name("Dup")
                .version("1.0.0")
                .minimumApiVersion(new ApiVersion(1, 1, 0))
                .requiredDependency("permissions")
                .optionalDependency("permissions")
                .build());
    }
}
