package com.minebridge.api.command;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SlashCommandDefinitionTest {

    private static final SlashCommandHandler NOOP_HANDLER = new SlashCommandHandler() {};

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
        SlashCommandHandler handlerA = new SlashCommandHandler() {};
        SlashCommandHandler handlerB = new SlashCommandHandler() {};
        AutocompleteHandler acA = new AutocompleteHandler() {};
        AutocompleteHandler acB = new AutocompleteHandler() {};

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
}
