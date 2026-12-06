package com.minebridge.api.extension;

import com.minebridge.api.ApiVersion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExtensionDescriptorTest {

    private static final ApiVersion V1_0_0 = new ApiVersion(1, 0, 0);

    @Test
    void buildsValidDescriptorWithAndWithoutDescription() {
        ExtensionDescriptor full = ExtensionDescriptor.builder()
                .id("chat-relay")
                .name("  Chat Relay  ")
                .version(" 2.1.0 ")
                .minimumApiVersion(V1_0_0)
                .description("  Relays server chat to Discord  ")
                .build();

        assertEquals("chat-relay", full.getId());
        assertEquals("Chat Relay", full.getName());
        assertEquals("2.1.0", full.getVersion());
        assertEquals(V1_0_0, full.getMinimumApiVersion());
        assertEquals("Relays server chat to Discord", full.getDescription().orElseThrow());

        ExtensionDescriptor minimal = ExtensionDescriptor.builder()
                .id("discord_ranks_1")
                .name("Discord Ranks")
                .version("1.0.0")
                .minimumApiVersion(V1_0_0)
                .description("   ")
                .build();

        assertTrue(minimal.getDescription().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"a", "0", "ab", "a1", "01", "chat-relay", "discord_ranks", "ext-1_2"})
    void acceptsValidExtensionIds(String validId) {
        ExtensionDescriptor descriptor = ExtensionDescriptor.builder()
                .id(validId)
                .name("Valid")
                .version("1.0.0")
                .minimumApiVersion(V1_0_0)
                .build();
        assertEquals(validId, descriptor.getId());
    }

    @Test
    void acceptsMaxLengthExtensionId() {
        String maxLength = "a".repeat(64);
        ExtensionDescriptor descriptor = ExtensionDescriptor.builder()
                .id(maxLength)
                .name("Valid")
                .version("1.0.0")
                .minimumApiVersion(V1_0_0)
                .build();
        assertEquals(maxLength, descriptor.getId());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "",
        "   ",
        "ChatRelay",
        "chat relay",
        "-chat",
        "_chat",
        "chat.relay",
        "chat:relay"
    })
    void rejectsInvalidExtensionIds(String invalidId) {
        ExtensionDescriptor.Builder builder = ExtensionDescriptor.builder()
                .id(invalidId)
                .name("Valid")
                .version("1.0.0")
                .minimumApiVersion(V1_0_0);
        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    void rejectsOverlongExtensionId() {
        String overlong = "a".repeat(65);
        ExtensionDescriptor.Builder builder = ExtensionDescriptor.builder()
                .id(overlong)
                .name("Valid")
                .version("1.0.0")
                .minimumApiVersion(V1_0_0);
        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    void rejectsNullAndBlankRequiredFields() {
        assertThrows(NullPointerException.class, () -> ExtensionDescriptor.builder()
                .name("Name")
                .version("1.0.0")
                .minimumApiVersion(V1_0_0)
                .build());

        assertThrows(NullPointerException.class, () -> ExtensionDescriptor.builder()
                .id("valid-id")
                .version("1.0.0")
                .minimumApiVersion(V1_0_0)
                .build());

        assertThrows(IllegalArgumentException.class, () -> ExtensionDescriptor.builder()
                .id("valid-id")
                .name("   ")
                .version("1.0.0")
                .minimumApiVersion(V1_0_0)
                .build());

        assertThrows(NullPointerException.class, () -> ExtensionDescriptor.builder()
                .id("valid-id")
                .name("Name")
                .minimumApiVersion(V1_0_0)
                .build());

        assertThrows(IllegalArgumentException.class, () -> ExtensionDescriptor.builder()
                .id("valid-id")
                .name("Name")
                .version("")
                .minimumApiVersion(V1_0_0)
                .build());

        assertThrows(NullPointerException.class, () -> ExtensionDescriptor.builder()
                .id("valid-id")
                .name("Name")
                .version("1.0.0")
                .build());
    }

    @Test
    void supportsEqualityHashCodeAndCompatibilityChecks() {
        ExtensionDescriptor a = ExtensionDescriptor.builder()
                .id("chat-relay")
                .name("Chat Relay")
                .version("1.0.0")
                .minimumApiVersion(new ApiVersion(1, 1, 0))
                .description("Relay")
                .build();
        ExtensionDescriptor b = ExtensionDescriptor.builder()
                .id("chat-relay")
                .name("Chat Relay")
                .version("1.0.0")
                .minimumApiVersion(new ApiVersion(1, 1, 0))
                .description("Relay")
                .build();
        ExtensionDescriptor c = ExtensionDescriptor.builder()
                .id("other-ext")
                .name("Chat Relay")
                .version("1.0.0")
                .minimumApiVersion(new ApiVersion(1, 1, 0))
                .build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertTrue(a.toString().contains("chat-relay"));

        assertTrue(new ApiVersion(1, 2, 0).isCompatibleWith(a.getMinimumApiVersion()));
        assertFalse(new ApiVersion(1, 0, 5).isCompatibleWith(a.getMinimumApiVersion()));
    }
}
