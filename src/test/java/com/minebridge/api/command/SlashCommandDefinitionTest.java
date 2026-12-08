package com.minebridge.api.command;

import org.junit.jupiter.api.Test;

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

class SlashCommandDefinitionTest {

    private static final SlashCommandHandler NOOP_HANDLER =
            ctx -> CompletableFuture.completedFuture(null);

    @Test
    void directOptionCommandRequiresTopLevelHandlerAndOrderedOptions() {
        CommandOption required = CommandOption.builder()
                .type(CommandOptionType.USER)
                .name("target")
                .description("Target user")
                .required(true)
                .build();
        CommandOption optional = CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("reason")
                .description("Reason")
                .required(false)
                .build();

        SlashCommandDefinition command = SlashCommandDefinition.builder()
                .name("warn")
                .description("Warn a user")
                .options(List.of(required, optional))
                .handler(NOOP_HANDLER)
                .build();

        assertTrue(command.getHandler().isPresent());
        assertEquals(2, command.getOptions().size());

        // Missing handler on direct-option command rejected
        assertThrows(IllegalArgumentException.class, () -> SlashCommandDefinition.builder()
                .name("warn")
                .description("Warn a user")
                .options(List.of(required))
                .build());

        // Required after optional rejected
        assertThrows(IllegalArgumentException.class, () -> SlashCommandDefinition.builder()
                .name("warn")
                .description("Warn a user")
                .options(List.of(optional, required))
                .handler(NOOP_HANDLER)
                .build());
    }

    @Test
    void subcommandHierarchyForbidsTopLevelHandlerAndMixingOptions() {
        SubcommandDefinition sub = SubcommandDefinition.builder()
                .name("add")
                .description("Add entry")
                .handler(NOOP_HANDLER)
                .build();

        SubcommandGroupDefinition group = SubcommandGroupDefinition.builder()
                .name("role")
                .description("Role management")
                .subcommands(List.of(sub))
                .build();

        SlashCommandDefinition valid = SlashCommandDefinition.builder()
                .name("admin")
                .description("Admin commands")
                .subcommandGroups(List.of(group))
                .build();

        assertTrue(valid.getHandler().isEmpty());
        assertEquals(1, valid.getSubcommandGroups().size());

        // Top-level handler forbidden when subcommands/groups exist
        assertThrows(IllegalArgumentException.class, () -> SlashCommandDefinition.builder()
                .name("admin")
                .description("Admin commands")
                .subcommands(List.of(sub))
                .handler(NOOP_HANDLER)
                .build());

        // Mixing direct options and subcommands forbidden
        CommandOption opt = CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("key")
                .description("Key")
                .build();
        assertThrows(IllegalArgumentException.class, () -> SlashCommandDefinition.builder()
                .name("admin")
                .description("Admin commands")
                .options(List.of(opt))
                .subcommands(List.of(sub))
                .build());

        // Subcommand without handler rejected
        assertThrows(NullPointerException.class, () -> SubcommandDefinition.builder()
                .name("add")
                .description("Add entry")
                .build());

        // Empty group rejected
        assertThrows(IllegalArgumentException.class, () -> SubcommandGroupDefinition.builder()
                .name("empty")
                .description("Empty group")
                .build());
    }

    @Test
    void enforcesGlobalOnlyIntegrationTypesAndContexts() {
        SlashCommandDefinition global = SlashCommandDefinition.builder()
                .name("profile")
                .description("View profile")
                .scope(CommandScope.global())
                .integrationTypes(Set.of(IntegrationType.GUILD_INSTALL, IntegrationType.USER_INSTALL))
                .contexts(Set.of(InteractionContext.GUILD, InteractionContext.BOT_DM))
                .handler(NOOP_HANDLER)
                .build();

        assertEquals(2, global.getIntegrationTypes().size());
        assertEquals(2, global.getContexts().size());

        assertThrows(IllegalArgumentException.class, () -> SlashCommandDefinition.builder()
                .name("profile")
                .description("View profile")
                .scope(CommandScope.guild(12345L))
                .integrationTypes(Set.of(IntegrationType.USER_INSTALL))
                .handler(NOOP_HANDLER)
                .build());

        assertThrows(IllegalArgumentException.class, () -> SlashCommandDefinition.builder()
                .name("profile")
                .description("View profile")
                .scope(CommandScope.guild(12345L))
                .contexts(Set.of(InteractionContext.BOT_DM))
                .handler(NOOP_HANDLER)
                .build());
    }

    @Test
    void enforces8000CharacterCombinedBudgetIncludingLocalizations() {
        // Build 25 subcommands, each with options/choices totaling just under vs over 8000 code points
        List<SubcommandDefinition> subcommands = new ArrayList<>();
        // 25 subcommands * (4 name + 100 desc + 3 options * (4 name + 100 desc)) = 25 * (104 + 312) = 10400 -> over 8000
        for (int i = 0; i < 25; i++) {
            List<CommandOption> opts = new ArrayList<>();
            for (int j = 0; j < 3; j++) {
                opts.add(CommandOption.builder()
                        .type(CommandOptionType.STRING)
                        .name("opt" + j)
                        .description("d".repeat(100))
                        .build());
            }
            subcommands.add(SubcommandDefinition.builder()
                    .name("sub" + i)
                    .description("d".repeat(100))
                    .options(opts)
                    .handler(NOOP_HANDLER)
                    .build());
        }

        assertThrows(IllegalArgumentException.class, () -> SlashCommandDefinition.builder()
                .name("huge")
                .description("Too large")
                .subcommands(subcommands)
                .build());
    }

    @Test
    void schemaEqualsAndSchemaHashCodeExcludeHandlers() {
        String tagA = "a";
        String tagB = "b";
        SlashCommandHandler handlerA = ctx -> CompletableFuture.completedFuture(null).thenRun(tagA::length);
        SlashCommandHandler handlerB = ctx -> CompletableFuture.completedFuture(null).thenRun(tagB::length);
        AutocompleteHandler acA = ctx -> CompletableFuture.completedFuture(null).thenRun(tagA::length);
        AutocompleteHandler acB = ctx -> CompletableFuture.completedFuture(null).thenRun(tagB::length);

        CommandOption optA = CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("query")
                .description("Query")
                .autocomplete(true)
                .autocompleteHandler(acA)
                .build();
        CommandOption optB = CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("query")
                .description("Query")
                .autocomplete(true)
                .autocompleteHandler(acB)
                .build();

        SlashCommandDefinition cmdA = SlashCommandDefinition.builder()
                .name("search")
                .description("Search records")
                .descriptionLocalizations(Map.of(DiscordLocale.FRENCH, "Rechercher"))
                .options(List.of(optA))
                .handler(handlerA)
                .build();
        SlashCommandDefinition cmdB = SlashCommandDefinition.builder()
                .name("search")
                .description("Search records")
                .descriptionLocalizations(Map.of(DiscordLocale.FRENCH, "Rechercher"))
                .options(List.of(optB))
                .handler(handlerB)
                .build();

        assertNotEquals(cmdA, cmdB);
        assertTrue(cmdA.schemaEquals(cmdB));
        assertEquals(cmdA.schemaHashCode(), cmdB.schemaHashCode());
        assertFalse(cmdA.schemaEquals(null));
    }

    @Test
    void enforcesExact8000CodePointBudgetIncludingLocalizationsAndSupplementaryPlane() {
        String supplementary = "\uD840\uDC00"; // 1 code point, 2 UTF-16 chars
        // Build 20 subcommands: each has name(5) + desc(100) + 2 options * (name(4) + desc(100)) = 313 code points
        // 20 * 313 = 6260; plus top-level name(4) + desc(100) = 6364
        // Remaining budget to reach 8000 = 1636
        List<SubcommandDefinition> subs = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            String subName = String.format("sub%02d", i); // 5 chars
            List<CommandOption> opts = List.of(
                    CommandOption.builder().type(CommandOptionType.STRING).name("opt1").description("d".repeat(100)).build(),
                    CommandOption.builder().type(CommandOptionType.STRING).name("opt2").description("d".repeat(100)).build()
            );
            subs.add(SubcommandDefinition.builder()
                    .name(subName)
                    .description(supplementary.repeat(100)) // 100 code points, 200 UTF-16 chars
                    .options(opts)
                    .handler(NOOP_HANDLER)
                    .build());
        }

        // Add 17 options across 5 more subcommands or localizations to hit exact 8000 vs 8001
        // Let's add 1 more subcommand with 15 options of length 100+4 = 1560 + 5 + 71 = 1636 total!
        List<CommandOption> extraOpts = new ArrayList<>();
        for (int j = 0; j < 15; j++) {
            extraOpts.add(CommandOption.builder()
                    .type(CommandOptionType.STRING)
                    .name(String.format("op%02d", j)) // 4 chars
                    .description("d".repeat(100))
                    .build());
        }
        subs.add(SubcommandDefinition.builder()
                .name("sub20")
                .description("d".repeat(71))
                .options(extraOpts)
                .handler(NOOP_HANDLER)
                .build());

        SlashCommandDefinition exact8000 = SlashCommandDefinition.builder()
                .name("root")
                .description("d".repeat(100))
                .subcommands(subs)
                .build();
        assertEquals(21, exact8000.getSubcommands().size());

        // Adding a 1-code-point localization on root name pushes total to 8001 -> must fail
        assertThrows(IllegalArgumentException.class, () -> SlashCommandDefinition.builder()
                .name("root")
                .nameLocalizations(Map.of(DiscordLocale.GERMAN, supplementary))
                .description("d".repeat(100))
                .subcommands(subs)
                .build());
    }

    @Test
    void enforces25CollectionBoundariesForOptionsSubcommandsAndGroups() {
        List<CommandOption> opts25 = new ArrayList<>();
        for (int i = 0; i < 25; i++) {
            opts25.add(CommandOption.builder()
                    .type(CommandOptionType.STRING)
                    .name("opt" + i)
                    .description("Opt " + i)
                    .build());
        }
        SubcommandDefinition sub25 = SubcommandDefinition.builder()
                .name("sub")
                .description("Sub")
                .options(opts25)
                .handler(NOOP_HANDLER)
                .build();
        assertEquals(25, sub25.getOptions().size());

        opts25.add(CommandOption.builder().type(CommandOptionType.STRING).name("opt25").description("Opt 25").build());
        assertThrows(IllegalArgumentException.class, () -> SubcommandDefinition.builder()
                .name("sub")
                .description("Sub")
                .options(opts25)
                .handler(NOOP_HANDLER)
                .build());

        List<SubcommandDefinition> subs25 = new ArrayList<>();
        for (int i = 0; i < 25; i++) {
            subs25.add(SubcommandDefinition.builder()
                    .name("s" + i)
                    .description("Sub " + i)
                    .handler(NOOP_HANDLER)
                    .build());
        }
        SubcommandGroupDefinition group25 = SubcommandGroupDefinition.builder()
                .name("grp")
                .description("Group")
                .subcommands(subs25)
                .build();
        assertEquals(25, group25.getSubcommands().size());

        subs25.add(SubcommandDefinition.builder().name("s25").description("Sub 25").handler(NOOP_HANDLER).build());
        assertThrows(IllegalArgumentException.class, () -> SubcommandGroupDefinition.builder()
                .name("grp")
                .description("Group")
                .subcommands(subs25)
                .build());

        // Combined subcommands + subcommandGroups max 25
        List<SubcommandDefinition> fifteenSubs = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            fifteenSubs.add(SubcommandDefinition.builder().name("s" + i).description("S").handler(NOOP_HANDLER).build());
        }
        List<SubcommandGroupDefinition> tenGroups = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            tenGroups.add(SubcommandGroupDefinition.builder()
                    .name("g" + i)
                    .description("G")
                    .subcommands(List.of(SubcommandDefinition.builder()
                            .name("inner").description("I").handler(NOOP_HANDLER).build()))
                    .build());
        }
        SlashCommandDefinition combined25 = SlashCommandDefinition.builder()
                .name("cmd")
                .description("Cmd")
                .subcommands(fifteenSubs)
                .subcommandGroups(tenGroups)
                .build();
        assertEquals(25, combined25.getSubcommands().size() + combined25.getSubcommandGroups().size());

        tenGroups.add(SubcommandGroupDefinition.builder()
                .name("g10")
                .description("G")
                .subcommands(List.of(SubcommandDefinition.builder()
                        .name("inner").description("I").handler(NOOP_HANDLER).build()))
                .build());
        assertThrows(IllegalArgumentException.class, () -> SlashCommandDefinition.builder()
                .name("cmd")
                .description("Cmd")
                .subcommands(fifteenSubs)
                .subcommandGroups(tenGroups)
                .build());
    }

    @Test
    void enforcesDuplicateNamesDefensiveCopyAndLocalizationValidation() {
        // Duplicate option names (including Unicode)
        CommandOption cafeOpt = CommandOption.builder()
                .type(CommandOptionType.STRING)
                .name("caf\u00e9")
                .description("Cafe")
                .build();
        assertThrows(IllegalArgumentException.class, () -> SlashCommandDefinition.builder()
                .name("order")
                .description("Order")
                .options(List.of(cafeOpt, cafeOpt))
                .handler(NOOP_HANDLER)
                .build());

        // Duplicate subcommand names in group
        SubcommandDefinition subA = SubcommandDefinition.builder()
                .name("dup").description("A").handler(NOOP_HANDLER).build();
        assertThrows(IllegalArgumentException.class, () -> SubcommandGroupDefinition.builder()
                .name("grp")
                .description("Grp")
                .subcommands(List.of(subA, subA))
                .build());

        // Duplicate subcommand vs group name in command
        SubcommandGroupDefinition dupGroup = SubcommandGroupDefinition.builder()
                .name("dup")
                .description("Grp")
                .subcommands(List.of(subA))
                .build();
        assertThrows(IllegalArgumentException.class, () -> SlashCommandDefinition.builder()
                .name("cmd")
                .description("Cmd")
                .subcommands(List.of(subA))
                .subcommandGroups(List.of(dupGroup))
                .build());

        // Builder defensive copy for localizations
        Map<DiscordLocale, String> mutableNames = new java.util.HashMap<>();
        mutableNames.put(DiscordLocale.GERMAN, "befehl");
        Map<DiscordLocale, String> mutableDescs = new java.util.HashMap<>();
        mutableDescs.put(DiscordLocale.GERMAN, "Beschreibung");

        SlashCommandDefinition.Builder builder = SlashCommandDefinition.builder()
                .name("cmd")
                .description("Cmd")
                .nameLocalizations(mutableNames)
                .descriptionLocalizations(mutableDescs)
                .handler(NOOP_HANDLER);
        mutableNames.put(DiscordLocale.FRENCH, "commande");
        mutableDescs.put(DiscordLocale.FRENCH, "Description");

        SlashCommandDefinition built = builder.build();
        assertEquals(1, built.getNameLocalizations().size());
        assertEquals(1, built.getDescriptionLocalizations().size());

        // Invalid localizations
        assertThrows(IllegalArgumentException.class, () -> SlashCommandDefinition.builder()
                .nameLocalizations(Map.of(DiscordLocale.GERMAN, "InvalidUpper")));
        assertThrows(IllegalArgumentException.class, () -> SlashCommandDefinition.builder()
                .descriptionLocalizations(Map.of(DiscordLocale.GERMAN, "   ")));
        Map<DiscordLocale, String> nullKey = new java.util.HashMap<>();
        nullKey.put(null, "ok");
        assertThrows(NullPointerException.class, () -> SlashCommandDefinition.builder().nameLocalizations(nullKey));
    }

    @Test
    void schemaEqualsDetectsDifferencesAcrossAllSchemaFields() {
        SlashCommandDefinition base = SlashCommandDefinition.builder()
                .name("manage")
                .description("Manage")
                .nameLocalizations(Map.of(DiscordLocale.GERMAN, "verwalten"))
                .descriptionLocalizations(Map.of(DiscordLocale.GERMAN, "Verwalten"))
                .scope(CommandScope.global())
                .integrationTypes(Set.of(IntegrationType.GUILD_INSTALL))
                .contexts(Set.of(InteractionContext.GUILD))
                .permissions(CommandPermissions.builder()
                        .defaultMemberPermissions(DiscordPermissions.MANAGE_GUILD)
                        .build())
                .subcommandGroups(List.of(SubcommandGroupDefinition.builder()
                        .name("user")
                        .description("User")
                        .subcommands(List.of(SubcommandDefinition.builder()
                                .name("info")
                                .description("Info")
                                .options(List.of(CommandOption.builder()
                                        .type(CommandOptionType.STRING)
                                        .name("name")
                                        .description("Name")
                                        .minLength(1)
                                        .build()))
                                .handler(NOOP_HANDLER)
                                .build()))
                        .build()))
                .build();

        assertFalse(base.schemaEquals(SlashCommandDefinition.builder()
                .name("manage")
                .description("Manage")
                .nameLocalizations(Map.of(DiscordLocale.GERMAN, "verwalten"))
                .descriptionLocalizations(Map.of(DiscordLocale.GERMAN, "Verwalten"))
                .scope(CommandScope.global())
                .integrationTypes(Set.of(IntegrationType.GUILD_INSTALL))
                .contexts(Set.of(InteractionContext.GUILD))
                .permissions(CommandPermissions.unrestricted())
                .subcommandGroups(base.getSubcommandGroups())
                .build()));

        assertFalse(base.schemaEquals(SlashCommandDefinition.builder()
                .name("manage")
                .description("Manage")
                .nameLocalizations(Map.of(DiscordLocale.GERMAN, "verwalten"))
                .descriptionLocalizations(Map.of(DiscordLocale.GERMAN, "Verwalten"))
                .scope(CommandScope.global())
                .integrationTypes(Set.of(IntegrationType.GUILD_INSTALL))
                .contexts(Set.of(InteractionContext.GUILD, InteractionContext.BOT_DM))
                .permissions(base.getPermissions())
                .subcommandGroups(base.getSubcommandGroups())
                .build()));

        assertFalse(base.schemaEquals(SlashCommandDefinition.builder()
                .name("manage")
                .description("Manage")
                .nameLocalizations(Map.of(DiscordLocale.GERMAN, "verwalten"))
                .descriptionLocalizations(Map.of(DiscordLocale.GERMAN, "Verwalten"))
                .scope(CommandScope.global())
                .integrationTypes(Set.of(IntegrationType.USER_INSTALL))
                .contexts(Set.of(InteractionContext.GUILD))
                .permissions(base.getPermissions())
                .subcommandGroups(base.getSubcommandGroups())
                .build()));

        assertFalse(base.schemaEquals(SlashCommandDefinition.builder()
                .name("manage")
                .description("Manage")
                .nameLocalizations(Map.of(DiscordLocale.GERMAN, "verwalten"))
                .descriptionLocalizations(Map.of(DiscordLocale.GERMAN, "Verwalten"))
                .scope(CommandScope.guild(100L))
                .permissions(base.getPermissions())
                .subcommandGroups(base.getSubcommandGroups())
                .build()));

        assertFalse(base.schemaEquals(SlashCommandDefinition.builder()
                .name("manage")
                .description("Manage")
                .nameLocalizations(Map.of(DiscordLocale.FRENCH, "gerer"))
                .descriptionLocalizations(Map.of(DiscordLocale.GERMAN, "Verwalten"))
                .scope(CommandScope.global())
                .integrationTypes(Set.of(IntegrationType.GUILD_INSTALL))
                .contexts(Set.of(InteractionContext.GUILD))
                .permissions(base.getPermissions())
                .subcommandGroups(base.getSubcommandGroups())
                .build()));

        assertFalse(base.schemaEquals(SlashCommandDefinition.builder()
                .name("manage")
                .description("Manage")
                .nameLocalizations(Map.of(DiscordLocale.GERMAN, "verwalten"))
                .descriptionLocalizations(Map.of(DiscordLocale.GERMAN, "Verwalten"))
                .scope(CommandScope.global())
                .integrationTypes(Set.of(IntegrationType.GUILD_INSTALL))
                .contexts(Set.of(InteractionContext.GUILD))
                .permissions(base.getPermissions())
                .subcommandGroups(List.of(SubcommandGroupDefinition.builder()
                        .name("user")
                        .description("User")
                        .subcommands(List.of(SubcommandDefinition.builder()
                                .name("info")
                                .description("Info")
                                .options(List.of(CommandOption.builder()
                                        .type(CommandOptionType.STRING)
                                        .name("name")
                                        .description("Name")
                                        .minLength(2)
                                        .build()))
                                .handler(NOOP_HANDLER)
                                .build()))
                        .build()))
                .build()));

        // Nested subcommand group and subcommand localization changes must affect schemaEquals
        assertFalse(base.schemaEquals(SlashCommandDefinition.builder()
                .name("manage")
                .description("Manage")
                .nameLocalizations(Map.of(DiscordLocale.GERMAN, "verwalten"))
                .descriptionLocalizations(Map.of(DiscordLocale.GERMAN, "Verwalten"))
                .scope(CommandScope.global())
                .integrationTypes(Set.of(IntegrationType.GUILD_INSTALL))
                .contexts(Set.of(InteractionContext.GUILD))
                .permissions(base.getPermissions())
                .subcommandGroups(List.of(SubcommandGroupDefinition.builder()
                        .name("user")
                        .nameLocalizations(Map.of(DiscordLocale.GERMAN, "benutzer"))
                        .description("User")
                        .subcommands(List.of(SubcommandDefinition.builder()
                                .name("info")
                                .description("Info")
                                .options(List.of(CommandOption.builder()
                                        .type(CommandOptionType.STRING)
                                        .name("name")
                                        .description("Name")
                                        .minLength(1)
                                        .build()))
                                .handler(NOOP_HANDLER)
                                .build()))
                        .build()))
                .build()));

        assertFalse(base.schemaEquals(SlashCommandDefinition.builder()
                .name("manage")
                .description("Manage")
                .nameLocalizations(Map.of(DiscordLocale.GERMAN, "verwalten"))
                .descriptionLocalizations(Map.of(DiscordLocale.GERMAN, "Verwalten"))
                .scope(CommandScope.global())
                .integrationTypes(Set.of(IntegrationType.GUILD_INSTALL))
                .contexts(Set.of(InteractionContext.GUILD))
                .permissions(base.getPermissions())
                .subcommandGroups(List.of(SubcommandGroupDefinition.builder()
                        .name("user")
                        .description("User")
                        .subcommands(List.of(SubcommandDefinition.builder()
                                .name("info")
                                .nameLocalizations(Map.of(DiscordLocale.GERMAN, "auskunft"))
                                .description("Info")
                                .options(List.of(CommandOption.builder()
                                        .type(CommandOptionType.STRING)
                                        .name("name")
                                        .description("Name")
                                        .minLength(1)
                                        .build()))
                                .handler(NOOP_HANDLER)
                                .build()))
                        .build()))
                .build()));

        // Different subcommandGroups count/structure
        assertFalse(base.schemaEquals(SlashCommandDefinition.builder()
                .name("manage")
                .description("Manage")
                .nameLocalizations(Map.of(DiscordLocale.GERMAN, "verwalten"))
                .descriptionLocalizations(Map.of(DiscordLocale.GERMAN, "Verwalten"))
                .scope(CommandScope.global())
                .integrationTypes(Set.of(IntegrationType.GUILD_INSTALL))
                .contexts(Set.of(InteractionContext.GUILD))
                .permissions(base.getPermissions())
                .subcommands(List.of(SubcommandDefinition.builder()
                        .name("info")
                        .description("Info")
                        .handler(NOOP_HANDLER)
                        .build()))
                .build()));

        // Identical schema with a different handler must have matching schemaHashCode
        SlashCommandDefinition sameSchemaDifferentHandler = SlashCommandDefinition.builder()
                .name("manage")
                .description("Manage")
                .nameLocalizations(Map.of(DiscordLocale.GERMAN, "verwalten"))
                .descriptionLocalizations(Map.of(DiscordLocale.GERMAN, "Verwalten"))
                .scope(CommandScope.global())
                .integrationTypes(Set.of(IntegrationType.GUILD_INSTALL))
                .contexts(Set.of(InteractionContext.GUILD))
                .permissions(base.getPermissions())
                .subcommandGroups(List.of(SubcommandGroupDefinition.builder()
                        .name("user")
                        .description("User")
                        .subcommands(List.of(SubcommandDefinition.builder()
                                .name("info")
                                .description("Info")
                                .options(List.of(CommandOption.builder()
                                        .type(CommandOptionType.STRING)
                                        .name("name")
                                        .description("Name")
                                        .minLength(1)
                                        .build()))
                                .handler(ctx -> CompletableFuture.completedFuture(null))
                                .build()))
                        .build()))
                .build();

        assertTrue(base.schemaEquals(sameSchemaDifferentHandler));
        assertEquals(base.schemaHashCode(), sameSchemaDifferentHandler.schemaHashCode());
    }

    @Test
    void subcommandAndGroupBuildersDefensivelyCopyLocalizationMaps() {
        Map<DiscordLocale, String> subNames = new java.util.HashMap<>();
        subNames.put(DiscordLocale.GERMAN, "hinzufuegen");
        Map<DiscordLocale, String> subDescs = new java.util.HashMap<>();
        subDescs.put(DiscordLocale.GERMAN, "Hinzufuegen");

        SubcommandDefinition.Builder subBuilder = SubcommandDefinition.builder()
                .name("add")
                .description("Add")
                .nameLocalizations(subNames)
                .descriptionLocalizations(subDescs)
                .handler(NOOP_HANDLER);

        subNames.put(DiscordLocale.FRENCH, "ajouter");
        subDescs.put(DiscordLocale.FRENCH, "Ajouter");

        SubcommandDefinition sub = subBuilder.build();
        assertEquals(1, sub.getNameLocalizations().size());
        assertEquals(1, sub.getDescriptionLocalizations().size());
        assertEquals("hinzufuegen", sub.getNameLocalizations().get(DiscordLocale.GERMAN));
        assertThrows(UnsupportedOperationException.class,
                () -> sub.getNameLocalizations().put(DiscordLocale.SPANISH, "agregar"));

        Map<DiscordLocale, String> groupNames = new java.util.HashMap<>();
        groupNames.put(DiscordLocale.GERMAN, "rollen");
        Map<DiscordLocale, String> groupDescs = new java.util.HashMap<>();
        groupDescs.put(DiscordLocale.GERMAN, "Rollenverwaltung");

        SubcommandGroupDefinition.Builder groupBuilder = SubcommandGroupDefinition.builder()
                .name("roles")
                .description("Role management")
                .nameLocalizations(groupNames)
                .descriptionLocalizations(groupDescs)
                .subcommands(List.of(sub));

        groupNames.put(DiscordLocale.FRENCH, "roles");
        groupDescs.put(DiscordLocale.FRENCH, "Gestion des roles");

        SubcommandGroupDefinition group = groupBuilder.build();
        assertEquals(1, group.getNameLocalizations().size());
        assertEquals(1, group.getDescriptionLocalizations().size());
        assertEquals("rollen", group.getNameLocalizations().get(DiscordLocale.GERMAN));
        assertThrows(UnsupportedOperationException.class,
                () -> group.getDescriptionLocalizations().put(DiscordLocale.SPANISH, "Roles"));
    }
}
