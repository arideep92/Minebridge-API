package com.minebridge.api.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandChoiceAndLocaleTest {

    private static final String SUPPLEMENTARY_LETTER = "\uD840\uDC00"; // U+20000 (2 UTF-16 chars, 1 code point)

    @Test
    void discordLocaleCoversAllSupportedTagsAndRejectsInvalid() {
        assertEquals(32, DiscordLocale.values().length);
        assertEquals(DiscordLocale.ENGLISH_US, DiscordLocale.fromTag("en-US"));
        assertEquals(DiscordLocale.ENGLISH_US, DiscordLocale.fromTag("  EN-us "));
        assertEquals(DiscordLocale.PORTUGUESE_BRAZILIAN, DiscordLocale.fromTag("pt-br"));

        assertThrows(NullPointerException.class, () -> DiscordLocale.fromTag(null));
        assertThrows(IllegalArgumentException.class, () -> DiscordLocale.fromTag(""));
        assertThrows(IllegalArgumentException.class, () -> DiscordLocale.fromTag("   "));
        assertThrows(IllegalArgumentException.class, () -> DiscordLocale.fromTag("xx-YY"));
    }

    @Test
    void stringChoiceValidatesNameValueAndSupplementaryCodePointLengths() {
        String max100CodePoints = SUPPLEMENTARY_LETTER.repeat(100);
        assertEquals(200, max100CodePoints.length());

        CommandChoice.StringChoice valid = CommandChoice.ofString(max100CodePoints, max100CodePoints);
        assertEquals(CommandOptionType.STRING, valid.optionType());
        assertEquals(max100CodePoints, valid.name());
        assertEquals(max100CodePoints, valid.value());

        String tooLong101 = SUPPLEMENTARY_LETTER.repeat(101);
        assertThrows(IllegalArgumentException.class, () -> CommandChoice.ofString(tooLong101, "ok"));
        assertThrows(IllegalArgumentException.class, () -> CommandChoice.ofString("ok", tooLong101));
        assertThrows(IllegalArgumentException.class, () -> CommandChoice.ofString("   ", "ok"));
        assertThrows(IllegalArgumentException.class, () -> CommandChoice.ofString("ok", ""));
        assertThrows(NullPointerException.class, () -> CommandChoice.ofString(null, "ok"));
        assertThrows(NullPointerException.class, () -> CommandChoice.ofString("ok", null));
    }

    @Test
    void integerChoiceEnforcesDiscordSafe53BitRange() {
        long minSafe = -9_007_199_254_740_991L;
        long maxSafe = 9_007_199_254_740_991L;

        assertEquals(minSafe, CommandChoice.ofInteger("min", minSafe).value());
        assertEquals(maxSafe, CommandChoice.ofInteger("max", maxSafe).value());

        assertThrows(IllegalArgumentException.class,
                () -> CommandChoice.ofInteger("below", minSafe - 1));
        assertThrows(IllegalArgumentException.class,
                () -> CommandChoice.ofInteger("above", maxSafe + 1));
    }

    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void numberChoiceRejectsNonFiniteValues(double nonFinite) {
        assertThrows(IllegalArgumentException.class,
                () -> CommandChoice.ofNumber("bad", nonFinite));
    }

    @Test
    void choiceLocalizationMapIsDefensivelyCopiedAndImmutable() {
        Map<DiscordLocale, String> mutable = new HashMap<>();
        mutable.put(DiscordLocale.GERMAN, "Auswahl");

        CommandChoice.NumberChoice choice = CommandChoice.ofNumber("Choice", 1.5, mutable);
        mutable.put(DiscordLocale.FRENCH, "Choix");

        assertEquals(1, choice.nameLocalizations().size());
        assertTrue(choice.nameLocalizations().containsKey(DiscordLocale.GERMAN));
        assertThrows(UnsupportedOperationException.class,
                () -> choice.nameLocalizations().put(DiscordLocale.SPANISH, "Opción"));

        Map<DiscordLocale, String> withNullValue = new HashMap<>();
        withNullValue.put(DiscordLocale.GERMAN, null);
        assertThrows(NullPointerException.class,
                () -> CommandChoice.ofString("Choice", "val", withNullValue));
    }
}
