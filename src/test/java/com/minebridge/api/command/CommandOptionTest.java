package com.minebridge.api.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandOptionTest {

    private static final String SUPPLEMENTARY_LETTER = "\uD840\uDC00"; // 1 code point, 2 UTF-16 chars
    private static final AutocompleteHandler NOOP_AUTOCOMPLETE =
            ctx -> CompletableFuture.completedFuture(null);

    @ParameterizedTest
    @ValueSource(strings = {
        "ping",
        "don\u02BCt",
        "caf\u00e9",
        "привет",
        "コマンド",
        "a-b_1"
    })
    void acceptsValidDiscordUnicodeNamesIncludingU02BC(String validName) {
        CommandOption option = CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name(validName)
                .description("Valid option")
                .build();
        assertEquals(validName, option.getName());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "",
        "Upper",
        "has space",
        "bad!name",
        "a.b"
    })
    void rejectsInvalidOptionNames(String invalidName) {
        CommandOption.Builder builder = CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name(invalidName)
                .description("Desc");
        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    void enforcesUnicodeCodePointLengthForNamesAndDescriptions() {
        String max32CodePoints = SUPPLEMENTARY_LETTER.repeat(32);
        String over33CodePoints = SUPPLEMENTARY_LETTER.repeat(33);
        String max100CodePoints = SUPPLEMENTARY_LETTER.repeat(100);
        String over101CodePoints = SUPPLEMENTARY_LETTER.repeat(101);

        CommandOption valid = CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name(max32CodePoints)
                .description(max100CodePoints)
                .build();
        assertEquals(max32CodePoints, valid.getName());

        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name(over33CodePoints)
                .description("ok")
                .build());

        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("ok")
                .description(over101CodePoints)
                .build());
    }

    @Test
    void enforcesIntegerSafeRangeAndChoiceBounds() {
        long minSafe = -9_007_199_254_740_991L;
        long maxSafe = 9_007_199_254_740_991L;

        CommandOption valid = CommandOption.builder()
                .type(CommandOptionType.INTEGER)
                .name("amount")
                .description("Amount")
                .minIntegerValue(minSafe)
                .maxIntegerValue(maxSafe)
                .choices(List.of(CommandChoice.ofInteger("Ten", 10L)))
                .build();
        assertEquals(minSafe, valid.getMinIntegerValue().orElseThrow());
        assertEquals(maxSafe, valid.getMaxIntegerValue().orElseThrow());

        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.INTEGER)
                .name("amount")
                .description("Amount")
                .minIntegerValue(minSafe - 1)
                .build());

        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.INTEGER)
                .name("amount")
                .description("Amount")
                .minIntegerValue(10)
                .maxIntegerValue(5)
                .build());

        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.INTEGER)
                .name("amount")
                .description("Amount")
                .minIntegerValue(10)
                .choices(List.of(CommandChoice.ofInteger("TooLow", 5L)))
                .build());
    }

    @Test
    void enforcesNumberFiniteBoundsAndStringLengthBounds() {
        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.NUMBER)
                .name("ratio")
                .description("Ratio")
                .minNumberValue(Double.NaN)
                .build());

        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.NUMBER)
                .name("ratio")
                .description("Ratio")
                .maxNumberValue(Double.POSITIVE_INFINITY)
                .build());

        CommandOption stringOpt = CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("msg")
                .description("Message")
                .minLength(0)
                .maxLength(6000)
                .build();
        assertEquals(0, stringOpt.getMinLength().orElseThrow());
        assertEquals(6000, stringOpt.getMaxLength().orElseThrow());

        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("msg")
                .description("Message")
                .minLength(-1)
                .build());

        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("msg")
                .description("Message")
                .maxLength(0)
                .build());

        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("msg")
                .description("Message")
                .maxLength(6001)
                .build());

        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("msg")
                .description("Message")
                .minLength(10)
                .maxLength(5)
                .build());
    }

    @Test
    void enforcesOptionTypeCompatibilityMatrixAndAttachmentLimits() {
        // Choices rejected on non-choice types
        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.BOOLEAN)
                .name("flag")
                .description("Flag")
                .choices(List.of(CommandChoice.ofString("Yes", "yes")))
                .build());

        // Mismatched choice type rejected
        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("text")
                .description("Text")
                .choices(List.of(CommandChoice.ofInteger("One", 1)))
                .build());

        // String bounds rejected on INTEGER
        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.INTEGER)
                .name("num")
                .description("Num")
                .minLength(1)
                .build());

        // Channel types only on CHANNEL
        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("str")
                .description("Str")
                .allowedChannelTypes(Set.of(DiscordChannelType.GUILD_TEXT))
                .build());

        // Attachment file types max 10, only on ATTACHMENT
        List<String> tenTypes = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            tenTypes.add(".ext" + i);
        }
        CommandOption attachment = CommandOption.builder()
                .type(CommandOptionType.ATTACHMENT)
                .name("file")
                .description("File")
                .attachmentFileTypes(tenTypes)
                .build();
        assertEquals(10, attachment.getAttachmentFileTypes().size());

        tenTypes.add(".ext10");
        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.ATTACHMENT)
                .name("file")
                .description("File")
                .attachmentFileTypes(tenTypes)
                .build());
    }

    @Test
    void enforcesAutocompleteHandlerOwnershipAndSchemaEquality() {
        // autocomplete=true without handler rejected
        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("query")
                .description("Query")
                .autocomplete(true)
                .build());

        // autocomplete=false with handler rejected
        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("query")
                .description("Query")
                .autocomplete(false)
                .autocompleteHandler(NOOP_AUTOCOMPLETE)
                .build());

        // autocomplete=true + choices rejected
        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("query")
                .description("Query")
                .autocomplete(true)
                .autocompleteHandler(NOOP_AUTOCOMPLETE)
                .choices(List.of(CommandChoice.ofString("A", "a")))
                .build());

        String tagA = "a";
        String tagB = "b";
        AutocompleteHandler handlerA = ctx -> CompletableFuture.completedFuture(null).thenRun(tagA::length);
        AutocompleteHandler handlerB = ctx -> CompletableFuture.completedFuture(null).thenRun(tagB::length);

        CommandOption optA = CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("query")
                .description("Query")
                .nameLocalizations(Map.of(DiscordLocale.GERMAN, "suche"))
                .autocomplete(true)
                .autocompleteHandler(handlerA)
                .build();
        CommandOption optB = CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("query")
                .description("Query")
                .nameLocalizations(Map.of(DiscordLocale.GERMAN, "suche"))
                .autocomplete(true)
                .autocompleteHandler(handlerB)
                .build();

        assertNotEquals(optA, optB);
        assertTrue(optA.schemaEquals(optB));
        assertEquals(optA.schemaHashCode(), optB.schemaHashCode());
        assertFalse(optA.schemaEquals(null));
    }

    @Test
    void builderDefensivelyCopiesLocalizationMapsAndValidatesEntries() {
        Map<DiscordLocale, String> mutableNames = new java.util.HashMap<>();
        mutableNames.put(DiscordLocale.GERMAN, "ziel");
        Map<DiscordLocale, String> mutableDescs = new java.util.HashMap<>();
        mutableDescs.put(DiscordLocale.GERMAN, "Zielbeschreibung");

        CommandOption.Builder builder = CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("target")
                .description("Target")
                .nameLocalizations(mutableNames)
                .descriptionLocalizations(mutableDescs);

        // Mutate original maps after setter invocation
        mutableNames.put(DiscordLocale.FRENCH, "cible");
        mutableDescs.put(DiscordLocale.FRENCH, "Cible");

        CommandOption built = builder.build();
        assertEquals(1, built.getNameLocalizations().size());
        assertEquals(1, built.getDescriptionLocalizations().size());
        assertThrows(UnsupportedOperationException.class,
                () -> built.getNameLocalizations().put(DiscordLocale.SPANISH, "objetivo"));

        // Invalid localizations rejected
        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .nameLocalizations(Map.of(DiscordLocale.GERMAN, "Uppercase")));
        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .descriptionLocalizations(Map.of(DiscordLocale.GERMAN, "   ")));

        Map<DiscordLocale, String> nullKey = new java.util.HashMap<>();
        nullKey.put(null, "ziel");
        assertThrows(NullPointerException.class, () -> CommandOption.builder().nameLocalizations(nullKey));

        Map<DiscordLocale, String> nullVal = new java.util.HashMap<>();
        nullVal.put(DiscordLocale.GERMAN, null);
        assertThrows(NullPointerException.class, () -> CommandOption.builder().descriptionLocalizations(nullVal));
    }

    @Test
    void enforcesNumberChoiceBoundsOrderAndSignedZeroSchemaEquivalence() {
        CommandOption valid = CommandOption.builder()
                .type(CommandOptionType.NUMBER)
                .name("weight")
                .description("Weight")
                .minNumberValue(0.0d)
                .maxNumberValue(10.0d)
                .choices(List.of(CommandChoice.ofNumber("Half", 0.5d)))
                .build();
        assertEquals(0.0d, valid.getMinNumberValue().orElseThrow());

        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.NUMBER)
                .name("weight")
                .description("Weight")
                .minNumberValue(10.0d)
                .maxNumberValue(5.0d)
                .build());

        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.NUMBER)
                .name("weight")
                .description("Weight")
                .minNumberValue(1.0d)
                .choices(List.of(CommandChoice.ofNumber("TooLow", 0.5d)))
                .build());

        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.NUMBER)
                .name("weight")
                .description("Weight")
                .maxNumberValue(1.0d)
                .choices(List.of(CommandChoice.ofNumber("TooHigh", 1.5d)))
                .build());

        CommandOption negZero = CommandOption.builder()
                .type(CommandOptionType.NUMBER)
                .name("weight")
                .description("Weight")
                .minNumberValue(-0.0d)
                .maxNumberValue(1.0d)
                .build();
        CommandOption posZero = CommandOption.builder()
                .type(CommandOptionType.NUMBER)
                .name("weight")
                .description("Weight")
                .minNumberValue(+0.0d)
                .maxNumberValue(1.0d)
                .build();

        assertNotEquals(negZero, posZero);
        assertTrue(negZero.schemaEquals(posZero));
        assertEquals(negZero.schemaHashCode(), posZero.schemaHashCode());
    }

    @Test
    void enforces25ChoiceBoundaryAndValidChannelOptionTypes() {
        List<CommandChoice> choices25 = new ArrayList<>();
        for (int i = 0; i < 25; i++) {
            choices25.add(CommandChoice.ofString("Choice " + i, "v" + i));
        }
        CommandOption with25 = CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("pick")
                .description("Pick")
                .choices(choices25)
                .build();
        assertEquals(25, with25.getChoices().size());

        choices25.add(CommandChoice.ofString("Choice 25", "v25"));
        assertThrows(IllegalArgumentException.class, () -> CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("pick")
                .description("Pick")
                .choices(choices25)
                .build());

        DiscordChannelType unknownFuture = DiscordChannelType.of(777);
        CommandOption channelOption = CommandOption.builder()
                .type(CommandOptionType.CHANNEL)
                .name("chan")
                .description("Channel")
                .allowedChannelTypes(List.of(
                        DiscordChannelType.GUILD_TEXT,
                        DiscordChannelType.GUILD_TEXT,
                        unknownFuture))
                .build();
        assertEquals(2, channelOption.getAllowedChannelTypes().size());
        assertTrue(channelOption.getAllowedChannelTypes().contains(DiscordChannelType.GUILD_TEXT));
        assertTrue(channelOption.getAllowedChannelTypes().contains(unknownFuture));

        List<DiscordChannelType> withNullChannel = new ArrayList<>();
        withNullChannel.add(DiscordChannelType.GUILD_TEXT);
        withNullChannel.add(null);
        assertThrows(NullPointerException.class, () -> CommandOption.builder()
                .type(CommandOptionType.CHANNEL)
                .name("chan")
                .description("Channel")
                .allowedChannelTypes(withNullChannel)
                .build());
    }
}
