package com.minebridge.api.component;

import com.minebridge.api.MineBridgeAPI;
import com.minebridge.api.command.DiscordChannelType;
import com.minebridge.api.command.MentionableTargetType;
import com.minebridge.api.command.SlashCommandRegistrar;
import com.minebridge.api.extension.ExtensionDescriptor;
import com.minebridge.api.extension.MineBridgeCapability;
import com.minebridge.api.extension.MineBridgeExtensionContext;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ComponentContractsTest {

    @Test
    void componentTypeSupportsKnownConstantsAndFutureUnknownIds() {
        assertEquals(2, ComponentType.BUTTON.getId());
        assertEquals(3, ComponentType.STRING_SELECT.getId());
        assertEquals(4, ComponentType.TEXT_INPUT.getId());
        assertEquals(5, ComponentType.USER_SELECT.getId());
        assertEquals(6, ComponentType.ROLE_SELECT.getId());
        assertEquals(7, ComponentType.MENTIONABLE_SELECT.getId());
        assertEquals(8, ComponentType.CHANNEL_SELECT.getId());

        ComponentType future = ComponentType.of(99);
        assertEquals(99, future.getId());
        assertTrue(future.getName().isEmpty());
        assertEquals(future, ComponentType.of(99));
    }

    @Test
    void localIdValidationEnforces95CharBoundWhitespaceControlCharsAndPrefix() {
        String max95 = "a".repeat(95);
        ButtonDefinition ok = ButtonDefinition.primary(max95, "Go");
        assertEquals(max95, ok.getLocalId().orElseThrow());

        assertThrows(IllegalArgumentException.class, () -> ButtonDefinition.primary("a".repeat(96), "Go"));
        assertThrows(IllegalArgumentException.class, () -> ButtonDefinition.primary("", "Go"));
        assertThrows(IllegalArgumentException.class, () -> ButtonDefinition.primary("   ", "Go"));
        assertThrows(IllegalArgumentException.class, () -> ButtonDefinition.primary(" id", "Go"));
        assertThrows(IllegalArgumentException.class, () -> ButtonDefinition.primary("id ", "Go"));
        assertThrows(IllegalArgumentException.class, () -> ButtonDefinition.primary("id\nline", "Go"));
        assertThrows(IllegalArgumentException.class, () -> ButtonDefinition.primary("mb:ext:id", "Go"));
        assertThrows(NullPointerException.class, () -> ButtonDefinition.primary(null, "Go"));
    }

    @Test
    void buttonAndEmojiValidationEnforcesStylesUrlsAndLabels() {
        DiscordEmoji unicode = DiscordEmoji.unicode("✅");
        DiscordEmoji custom = DiscordEmoji.custom(123456L, "check", true);
        assertFalse(unicode.isCustom());
        assertTrue(custom.isCustom());
        assertTrue(custom.isAnimated());
        assertThrows(IllegalArgumentException.class, () -> DiscordEmoji.custom(0L, "bad", false));
        assertThrows(IllegalArgumentException.class, () -> DiscordEmoji.unicode("   "));

        ButtonDefinition emojiOnly = ButtonDefinition.builder()
                .style(ButtonStyle.SUCCESS)
                .localId("confirm")
                .emoji(unicode)
                .build();
        assertTrue(emojiOnly.getLabel().isEmpty());
        assertEquals(unicode, emojiOnly.getEmoji().orElseThrow());

        ButtonDefinition link = ButtonDefinition.link("https://example.com", "Docs");
        assertEquals(ButtonStyle.LINK, link.getStyle());
        assertTrue(link.getLocalId().isEmpty());
        assertEquals("https://example.com", link.getUrl().orElseThrow());

        assertThrows(IllegalArgumentException.class, () -> ButtonDefinition.builder()
                .style(ButtonStyle.LINK).localId("bad").url("https://example.com").label("L").build());
        assertThrows(IllegalArgumentException.class, () -> ButtonDefinition.builder()
                .style(ButtonStyle.PRIMARY).localId("bad").url("https://example.com").label("L").build());
        assertThrows(IllegalArgumentException.class, () -> ButtonDefinition.builder()
                .style(ButtonStyle.PRIMARY).localId("empty").build());
        assertEquals("x".repeat(80), ButtonDefinition.primary("ok80", "x".repeat(80)).getLabel().orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> ButtonDefinition.primary("long", "x".repeat(81)));

        String url512 = "https://example.com/" + "a".repeat(512 - "https://example.com/".length());
        assertEquals(512, url512.length());
        assertEquals(url512, ButtonDefinition.link(url512, "L").getUrl().orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> ButtonDefinition.link(url512 + "x", "L"));

        ButtonDefinition disabledBtn = ButtonDefinition.builder()
                .style(ButtonStyle.DANGER).localId("del").label("Delete").disabled(true).build();
        assertTrue(disabledBtn.isDisabled());
    }

    @Test
    void actionRowEnforcesButtonAndSelectExclusivityAndCounts() {
        ButtonDefinition b = ButtonDefinition.secondary("b", "B");
        ActionRow fiveButtons = ActionRow.of(b, b, b, b, b);
        assertEquals(5, fiveButtons.getComponents().size());
        assertThrows(UnsupportedOperationException.class, () -> fiveButtons.getComponents().add(b));

        List<ButtonDefinition> mutableButtons = new ArrayList<>(List.of(b, b));
        ActionRow fromList = ActionRow.ofButtons(mutableButtons);
        mutableButtons.clear();
        assertEquals(2, fromList.getComponents().size());
        assertThrows(UnsupportedOperationException.class, () -> fromList.getComponents().add(b));

        assertThrows(IllegalArgumentException.class, ActionRow::of);
        assertThrows(IllegalArgumentException.class, () -> ActionRow.of(b, b, b, b, b, b));

        StringSelectMenu select = StringSelectMenu.builder()
                .localId("menu")
                .addOption(StringSelectOption.of("One", "1"))
                .build();
        ActionRow selectRow = ActionRow.of(select);
        assertEquals(1, selectRow.getComponents().size());

        assertThrows(IllegalArgumentException.class, () -> ActionRow.of(List.of(b, select)));
        assertThrows(IllegalArgumentException.class, () -> ActionRow.of(List.of(select, select)));
    }

    @Test
    void allFiveSelectMenuTypesValidateConstraintsAndDefensiveCopies() {
        List<StringSelectOption> opts = new ArrayList<>();
        for (int i = 0; i < 25; i++) {
            opts.add(StringSelectOption.builder()
                    .label("L" + i)
                    .value("v" + i)
                    .description("desc")
                    .defaultSelected(i == 0)
                    .build());
        }
        StringSelectMenu stringMenu = StringSelectMenu.builder()
                .localId("str")
                .placeholder("Pick")
                .minValues(0)
                .maxValues(25)
                .options(opts)
                .build();
        assertEquals(25, stringMenu.getOptions().size());
        opts.clear();
        assertEquals(25, stringMenu.getOptions().size());

        opts.addAll(stringMenu.getOptions());
        opts.add(StringSelectOption.of("Extra", "26"));
        assertThrows(IllegalArgumentException.class, () -> StringSelectMenu.builder()
                .localId("str26").options(opts).build());
        assertThrows(IllegalArgumentException.class, () -> StringSelectMenu.builder()
                .localId("str0").build());
        assertThrows(IllegalArgumentException.class, () -> StringSelectMenu.builder()
                .localId("minmax").minValues(3).maxValues(2).addOption(StringSelectOption.of("A", "a")).build());
        assertThrows(IllegalArgumentException.class, () -> StringSelectOption.of("x".repeat(101), "v"));
        assertEquals("v".repeat(100), StringSelectOption.of("L", "v".repeat(100)).getValue());
        assertThrows(IllegalArgumentException.class, () -> StringSelectOption.of("L", "v".repeat(101)));
        assertEquals("d".repeat(100), StringSelectOption.builder()
                .label("L").value("v").description("d".repeat(100)).build().getDescription().orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> StringSelectOption.builder()
                .label("L").value("v").description("d".repeat(101)).build());

        // Placeholder 150/151 and minValues/maxValues 25/26
        assertEquals("p".repeat(150), StringSelectMenu.builder()
                .localId("p150").placeholder("p".repeat(150)).minValues(25).maxValues(25)
                .addOption(StringSelectOption.of("A", "a")).build().getPlaceholder().orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> StringSelectMenu.builder()
                .localId("p151").placeholder("p".repeat(151)).addOption(StringSelectOption.of("A", "a")).build());
        assertThrows(IllegalArgumentException.class, () -> StringSelectMenu.builder()
                .localId("max26").maxValues(26).addOption(StringSelectOption.of("A", "a")).build());

        // Duplicate option values rejected; duplicate labels with distinct values allowed
        assertThrows(IllegalArgumentException.class, () -> StringSelectMenu.builder()
                .localId("dupval")
                .addOption(StringSelectOption.of("Label 1", "same"))
                .addOption(StringSelectOption.of("Label 2", "same"))
                .build());
        StringSelectMenu dupLabels = StringSelectMenu.builder()
                .localId("duplabel")
                .addOption(StringSelectOption.of("Same", "v1"))
                .addOption(StringSelectOption.of("Same", "v2"))
                .build();
        assertEquals(2, dupLabels.getOptions().size());

        // Default-selected count == maxValues allowed; > maxValues rejected
        StringSelectMenu defaultAtMax = StringSelectMenu.builder()
                .localId("defmax")
                .maxValues(2)
                .addOption(StringSelectOption.builder().label("A").value("a").defaultSelected(true).build())
                .addOption(StringSelectOption.builder().label("B").value("b").defaultSelected(true).build())
                .build();
        assertEquals(2, defaultAtMax.getOptions().size());
        assertThrows(IllegalArgumentException.class, () -> StringSelectMenu.builder()
                .localId("defover")
                .maxValues(1)
                .addOption(StringSelectOption.builder().label("A").value("a").defaultSelected(true).build())
                .addOption(StringSelectOption.builder().label("B").value("b").defaultSelected(true).build())
                .build());

        UserSelectMenu userMenu = UserSelectMenu.builder()
                .localId("users").maxValues(2).defaultUserIds(List.of(10L, 20L)).build();
        assertEquals(List.of(10L, 20L), userMenu.getDefaultUserIds());
        assertThrows(UnsupportedOperationException.class, () -> userMenu.getDefaultUserIds().add(30L));
        assertThrows(IllegalArgumentException.class, () -> UserSelectMenu.builder()
                .localId("u2").maxValues(1).defaultUserIds(List.of(10L, 20L)).build());
        assertThrows(IllegalArgumentException.class, () -> UserSelectMenu.builder()
                .localId("udup").maxValues(2).defaultUserIds(List.of(10L, 10L)).build());

        RoleSelectMenu roleMenu = RoleSelectMenu.builder()
                .localId("roles").maxValues(2).defaultRoleIds(List.of(30L, 31L)).build();
        assertEquals(List.of(30L, 31L), roleMenu.getDefaultRoleIds());
        assertThrows(IllegalArgumentException.class, () -> RoleSelectMenu.builder()
                .localId("r2").maxValues(1).defaultRoleIds(List.of(30L, 31L)).build());
        assertThrows(IllegalArgumentException.class, () -> RoleSelectMenu.builder()
                .localId("rdup").maxValues(2).defaultRoleIds(List.of(30L, 30L)).build());

        ChannelSelectMenu channelMenu = ChannelSelectMenu.builder()
                .localId("channels")
                .maxValues(2)
                .channelTypes(Set.of(DiscordChannelType.GUILD_TEXT))
                .defaultChannelIds(List.of(40L, 41L))
                .build();
        assertEquals(Set.of(DiscordChannelType.GUILD_TEXT), channelMenu.getChannelTypes());
        assertEquals(List.of(40L, 41L), channelMenu.getDefaultChannelIds());
        assertThrows(IllegalArgumentException.class, () -> ChannelSelectMenu.builder()
                .localId("c2").maxValues(1).defaultChannelIds(List.of(40L, 41L)).build());
        assertThrows(IllegalArgumentException.class, () -> ChannelSelectMenu.builder()
                .localId("cdup").maxValues(2).defaultChannelIds(List.of(40L, 40L)).build());

        MentionableSelectMenu mentionMenu = MentionableSelectMenu.builder()
                .localId("mentions")
                .maxValues(2)
                .defaultTargets(List.of(
                        new MentionableSelectMenu.DefaultTarget(50L, MentionableTargetType.USER),
                        new MentionableSelectMenu.DefaultTarget(51L, MentionableTargetType.ROLE)))
                .build();
        assertEquals(2, mentionMenu.getDefaultTargets().size());
        assertThrows(IllegalArgumentException.class, () -> MentionableSelectMenu.builder()
                .localId("mdup")
                .maxValues(2)
                .defaultTargets(List.of(
                        new MentionableSelectMenu.DefaultTarget(50L, MentionableTargetType.USER),
                        new MentionableSelectMenu.DefaultTarget(50L, MentionableTargetType.USER)))
                .build());
        assertThrows(IllegalArgumentException.class, () ->
                new MentionableSelectMenu.DefaultTarget(50L, MentionableTargetType.UNKNOWN));
    }

    @Test
    void modalAndTextInputValidateOrderLimitsAndDuplicates() {
        TextInputField f1 = TextInputField.builder()
                .localId("f1").label("First").style(TextInputStyle.SHORT).minLength(1).maxLength(50).build();
        TextInputField f2 = TextInputField.builder()
                .localId("f2").label("Second").style(TextInputStyle.PARAGRAPH).required(false)
                .value("init").placeholder("hint").build();
        ModalDefinition modal = ModalDefinition.builder()
                .localId("m1")
                .title("Feedback")
                .addField(f1)
                .addField(f2)
                .build();
        assertEquals(List.of(f1, f2), modal.getFields());
        assertThrows(UnsupportedOperationException.class, () -> modal.getFields().add(f1));

        // 5 fields accepted, 6 rejected, and defensive copy of fields(list)
        List<TextInputField> fiveFields = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            fiveFields.add(TextInputField.builder().localId("fld" + i).label("L" + i).build());
        }
        ModalDefinition fiveModal = ModalDefinition.builder()
                .localId("m5").title("Five").fields(fiveFields).build();
        fiveFields.clear();
        assertEquals(5, fiveModal.getFields().size());

        List<TextInputField> sixFields = new ArrayList<>(fiveModal.getFields());
        sixFields.add(TextInputField.builder().localId("fld6").label("L6").build());
        assertThrows(IllegalArgumentException.class, () -> ModalDefinition.builder()
                .localId("m6").title("Six").fields(sixFields).build());

        assertThrows(IllegalArgumentException.class, () -> ModalDefinition.builder()
                .localId("m2").title("Dup").addField(f1).addField(f1).build());
        assertThrows(IllegalArgumentException.class, () -> ModalDefinition.builder()
                .localId("m3").title("Empty").build());
        assertThrows(IllegalArgumentException.class, () -> ModalDefinition.builder()
                .localId("m4").title("x".repeat(46)).addField(f1).build());
        assertThrows(IllegalArgumentException.class, () -> TextInputField.builder()
                .localId("f").label("L").minLength(10).maxLength(5).build());
        assertThrows(IllegalArgumentException.class, () -> TextInputField.builder()
                .localId("f").label("L").maxLength(4001).build());

        // TextInputField initial value vs [minLength, maxLength], empty/null, 4000/4001, placeholder 100/101
        assertEquals("abc", TextInputField.builder()
                .localId("vmin").label("L").minLength(3).maxLength(5).value("abc").build().getValue().orElseThrow());
        assertEquals("abcde", TextInputField.builder()
                .localId("vmax").label("L").minLength(3).maxLength(5).value("abcde").build().getValue().orElseThrow());
        assertEquals("", TextInputField.builder()
                .localId("vempty").label("L").minLength(3).maxLength(5).value("").build().getValue().orElseThrow());
        assertTrue(TextInputField.builder()
                .localId("vnull").label("L").minLength(3).maxLength(5).value(null).build().getValue().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> TextInputField.builder()
                .localId("vshort").label("L").minLength(3).maxLength(5).value("ab").build());
        assertThrows(IllegalArgumentException.class, () -> TextInputField.builder()
                .localId("vlong").label("L").minLength(3).maxLength(5).value("abcdef").build());
        assertEquals("v".repeat(4000), TextInputField.builder()
                .localId("v4000").label("L").value("v".repeat(4000)).build().getValue().orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> TextInputField.builder()
                .localId("v4001").label("L").value("v".repeat(4001)).build());
        assertEquals("p".repeat(100), TextInputField.builder()
                .localId("p100").label("L").placeholder("p".repeat(100)).build().getPlaceholder().orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> TextInputField.builder()
                .localId("p101").label("L").placeholder("p".repeat(101)).build());
    }

    @Test
    void capabilityAndExtensionContextDefaultPreserveBackwardCompatibility() {
        assertEquals("minebridge:interactive_components", MineBridgeCapability.INTERACTIVE_COMPONENTS.getKey());

        MineBridgeExtensionContext legacyStub = new MineBridgeExtensionContext() {
            @Override public MineBridgeAPI getApi() { return null; }
            @Override public ExtensionDescriptor getDescriptor() { return null; }
            @Override public Path getDataDirectory() { return Path.of("."); }
            @Override public Logger getLogger() { return Logger.getAnonymousLogger(); }
            @Override public SlashCommandRegistrar getSlashCommands() { return null; }
        };
        assertThrows(UnsupportedOperationException.class, legacyStub::getComponents);
    }
}
