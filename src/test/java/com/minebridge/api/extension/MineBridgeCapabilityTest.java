package com.minebridge.api.extension;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MineBridgeCapabilityTest {

    @Test
    void builtInCapabilitiesHaveExpectedKeysAndDescriptions() {
        assertEquals("minebridge:guild_members", MineBridgeCapability.GUILD_MEMBERS.getKey());
        assertEquals("minebridge:guild_messages", MineBridgeCapability.GUILD_MESSAGES.getKey());
        assertEquals("minebridge:message_content", MineBridgeCapability.MESSAGE_CONTENT.getKey());
        assertEquals("minebridge:direct_messages", MineBridgeCapability.DIRECT_MESSAGES.getKey());
        assertEquals("minebridge:guild_voice_states", MineBridgeCapability.GUILD_VOICE_STATES.getKey());
        assertEquals("minebridge:slash_commands", MineBridgeCapability.SLASH_COMMANDS.getKey());
        assertEquals("minebridge:webhooks", MineBridgeCapability.WEBHOOKS.getKey());

        assertTrue(MineBridgeCapability.GUILD_MESSAGES.getDescription().isPresent());
    }

    @Test
    void customCapabilityNormalizesOptionalDescription() {
        MineBridgeCapability withoutDesc = MineBridgeCapability.of("myext:custom_feature");
        assertEquals("myext:custom_feature", withoutDesc.getKey());
        assertTrue(withoutDesc.getDescription().isEmpty());

        MineBridgeCapability blankDesc = MineBridgeCapability.of("myext:custom_feature", "   ");
        assertTrue(blankDesc.getDescription().isEmpty());

        MineBridgeCapability withDesc = MineBridgeCapability.of("myext:custom.v2-sync", "  Syncs roles  ");
        assertEquals("Syncs roles", withDesc.getDescription().orElseThrow());
    }

    @Test
    void equalityAndHashCodeAreKeyBased() {
        MineBridgeCapability custom = MineBridgeCapability.of("minebridge:guild_messages", "Custom description");
        assertEquals(MineBridgeCapability.GUILD_MESSAGES, custom);
        assertEquals(MineBridgeCapability.GUILD_MESSAGES.hashCode(), custom.hashCode());
        assertNotEquals(MineBridgeCapability.GUILD_MESSAGES, MineBridgeCapability.WEBHOOKS);
    }

    @Test
    void rejectsNullKey() {
        assertThrows(NullPointerException.class, () -> MineBridgeCapability.of(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "",
        "   ",
        "guild_messages",
        "MineBridge:guild_messages",
        ":guild_messages",
        "minebridge:",
        "-minebridge:guild_messages",
        "minebridge:-guild_messages",
        "minebridge:guild messages",
        "minebridge:a:b"
    })
    void rejectsMalformedCapabilityKeys(String invalidKey) {
        assertThrows(IllegalArgumentException.class, () -> MineBridgeCapability.of(invalidKey));
    }

    @Test
    void rejectsOverlongCapabilityKey() {
        String overlong = "ns:" + "a".repeat(126);
        assertThrows(IllegalArgumentException.class, () -> MineBridgeCapability.of(overlong));
    }
}
