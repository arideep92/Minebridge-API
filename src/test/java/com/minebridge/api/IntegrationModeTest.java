package com.minebridge.api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IntegrationModeTest {

    @Test
    void containsExpectedModes() {
        IntegrationMode[] modes = IntegrationMode.values();
        assertEquals(3, modes.length);
        assertEquals(IntegrationMode.BOT, IntegrationMode.valueOf("BOT"));
        assertEquals(IntegrationMode.WEBHOOK, IntegrationMode.valueOf("WEBHOOK"));
        assertEquals(IntegrationMode.HYBRID, IntegrationMode.valueOf("HYBRID"));
    }

    @ParameterizedTest
    @CsvSource({
        "BOT, BOT",
        "bot, BOT",
        "Bot, BOT",
        "'  bot  ', BOT",
        "WEBHOOK, WEBHOOK",
        "webhook, WEBHOOK",
        "WebHook, WEBHOOK",
        "HYBRID, HYBRID",
        "hybrid, HYBRID",
        "' Hybrid ', HYBRID"
    })
    void fromStringParsesCaseInsensitivelyAndTrimsWhitespace(String input, IntegrationMode expected) {
        assertEquals(expected, IntegrationMode.fromString(input));
    }

    @Test
    void fromStringRejectsNull() {
        assertThrows(NullPointerException.class, () -> IntegrationMode.fromString(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "DISCORD", "REST", "BOT_HYBRID", "NONE"})
    void fromStringRejectsUnsupportedValues(String input) {
        assertThrows(IllegalArgumentException.class, () -> IntegrationMode.fromString(input));
    }
}
