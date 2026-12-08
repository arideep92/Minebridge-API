package com.minebridge.api.command;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Immutable definition of a top-level Discord slash ({@code CHAT_INPUT}) command.
 *
 * <p>Enforces Discord's structural constraints, handler ownership rules (direct-option
 * commands require a top-level {@link SlashCommandHandler}; commands with subcommands or
 * subcommand groups must not carry a top-level handler), and the 8,000-code-point
 * combined character budget.
 */
public final class SlashCommandDefinition {

    private final String name;
    private final String description;
    private final Map<DiscordLocale, String> nameLocalizations;
    private final Map<DiscordLocale, String> descriptionLocalizations;
    private final CommandScope scope;
    private final Set<IntegrationType> integrationTypes;
    private final Set<InteractionContext> contexts;
    private final CommandPermissions permissions;
    private final List<CommandOption> options;
    private final List<SubcommandDefinition> subcommands;
    private final List<SubcommandGroupDefinition> subcommandGroups;
    private final SlashCommandHandler handler;

    private SlashCommandDefinition(Builder builder) {
        this.name = CommandValidation.validateName(builder.name, "command name");
        this.description = CommandValidation.validateDescription(
                builder.description, "command description");
        this.nameLocalizations = CommandValidation.copyNameLocalizations(builder.nameLocalizations);
        this.descriptionLocalizations =
                CommandValidation.copyDescriptionLocalizations(builder.descriptionLocalizations);
        this.scope = Objects.requireNonNull(builder.scope, "scope must not be null");
        this.integrationTypes = copyIntegrationTypes(builder.integrationTypes);
        this.contexts = copyInteractionContexts(builder.contexts);
        this.permissions = Objects.requireNonNull(builder.permissions, "permissions must not be null");
        this.options = SubcommandDefinition.validateOptions(builder.options);
        this.subcommands = copySubcommands(builder.subcommands);
        this.subcommandGroups = copySubcommandGroups(builder.subcommandGroups);
        this.handler = builder.handler;

        validateScopeContexts();
        validateStructureAndHandlerOwnership();
        validateTotalCharacterBudget();
    }

    /**
     * Creates a new {@link Builder} for {@link SlashCommandDefinition}.
     *
     * @return a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    private static Set<IntegrationType> copyIntegrationTypes(Set<IntegrationType> raw) {
        Objects.requireNonNull(raw, "integrationTypes must not be null");
        if (raw.isEmpty()) {
            return Set.of();
        }
        EnumSet<IntegrationType> copy = EnumSet.noneOf(IntegrationType.class);
        for (IntegrationType type : raw) {
            copy.add(Objects.requireNonNull(type, "integrationTypes must not contain null"));
        }
        return Set.copyOf(copy);
    }

    private static Set<InteractionContext> copyInteractionContexts(Set<InteractionContext> raw) {
        Objects.requireNonNull(raw, "contexts must not be null");
        if (raw.isEmpty()) {
            return Set.of();
        }
        EnumSet<InteractionContext> copy = EnumSet.noneOf(InteractionContext.class);
        for (InteractionContext context : raw) {
            copy.add(Objects.requireNonNull(context, "contexts must not contain null"));
        }
        return Set.copyOf(copy);
    }

    private static List<SubcommandDefinition> copySubcommands(List<SubcommandDefinition> raw) {
        Objects.requireNonNull(raw, "subcommands must not be null");
        if (raw.isEmpty()) {
            return List.of();
        }
        List<SubcommandDefinition> copy = new ArrayList<>(raw.size());
        for (SubcommandDefinition subcommand : raw) {
            copy.add(Objects.requireNonNull(subcommand, "subcommands must not contain null"));
        }
        return List.copyOf(copy);
    }

    private static List<SubcommandGroupDefinition> copySubcommandGroups(
            List<SubcommandGroupDefinition> raw) {
        Objects.requireNonNull(raw, "subcommandGroups must not be null");
        if (raw.isEmpty()) {
            return List.of();
        }
        List<SubcommandGroupDefinition> copy = new ArrayList<>(raw.size());
        for (SubcommandGroupDefinition group : raw) {
            copy.add(Objects.requireNonNull(group, "subcommandGroups must not contain null"));
        }
        return List.copyOf(copy);
    }

    private void validateScopeContexts() {
        if (!scope.isGlobal() && (!integrationTypes.isEmpty() || !contexts.isEmpty())) {
            throw new IllegalArgumentException(
                    "integrationTypes and contexts are only valid for global commands");
        }
    }

    private void validateStructureAndHandlerOwnership() {
        boolean hasSubStructure = !subcommands.isEmpty() || !subcommandGroups.isEmpty();
        if (hasSubStructure) {
            if (!options.isEmpty()) {
                throw new IllegalArgumentException(
                        "Command '" + name + "' cannot mix direct options with subcommands or groups");
            }
            if (handler != null) {
                throw new IllegalArgumentException(
                        "Command '" + name
                                + "' contains subcommands/groups and must not define a top-level handler");
            }
            int totalChildren = subcommands.size() + subcommandGroups.size();
            if (totalChildren > CommandValidation.MAX_SUBCOMMANDS) {
                throw new IllegalArgumentException(
                        "Command '" + name + "' cannot exceed "
                                + CommandValidation.MAX_SUBCOMMANDS + " subcommands/groups");
            }
            Set<String> seenChildNames = new HashSet<>(totalChildren);
            for (SubcommandDefinition subcommand : subcommands) {
                if (!seenChildNames.add(subcommand.getName())) {
                    throw new IllegalArgumentException(
                            "Duplicate subcommand/group name '" + subcommand.getName()
                                    + "' in command '" + name + "'");
                }
            }
            for (SubcommandGroupDefinition group : subcommandGroups) {
                if (!seenChildNames.add(group.getName())) {
                    throw new IllegalArgumentException(
                            "Duplicate subcommand/group name '" + group.getName()
                                    + "' in command '" + name + "'");
                }
            }
        } else if (handler == null) {
            throw new IllegalArgumentException(
                    "Command '" + name + "' has no subcommands/groups and requires a SlashCommandHandler");
        }
    }

    private void validateTotalCharacterBudget() {
        int budget = CommandValidation.fieldBudget(name, nameLocalizations)
                + CommandValidation.fieldBudget(description, descriptionLocalizations);
        for (CommandOption option : options) {
            budget += option.characterBudget();
        }
        for (SubcommandDefinition subcommand : subcommands) {
            budget += subcommand.characterBudget();
        }
        for (SubcommandGroupDefinition group : subcommandGroups) {
            budget += group.characterBudget();
        }
        if (budget > CommandValidation.MAX_COMMAND_CHARACTER_BUDGET) {
            throw new IllegalArgumentException(
                    "Command '" + name + "' exceeds Discord's "
                            + CommandValidation.MAX_COMMAND_CHARACTER_BUDGET
                            + "-character combined budget (got " + budget + ")");
        }
    }

    /**
     * Returns the validated command name.
     *
     * @return the validated command name; never {@code null}
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the validated command description.
     *
     * @return the validated command description; never {@code null}
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the localized command names.
     *
     * @return an immutable map of localized command names
     */
    public Map<DiscordLocale, String> getNameLocalizations() {
        return nameLocalizations;
    }

    /**
     * Returns the localized command descriptions.
     *
     * @return an immutable map of localized command descriptions
     */
    public Map<DiscordLocale, String> getDescriptionLocalizations() {
        return descriptionLocalizations;
    }

    /**
     * Returns the registration scope for this command.
     *
     * @return the registration scope (global or guild-scoped)
     */
    public CommandScope getScope() {
        return scope;
    }

    /**
     * Returns the installation contexts for a global command.
     *
     * @return an immutable set of installation contexts
     */
    public Set<IntegrationType> getIntegrationTypes() {
        return integrationTypes;
    }

    /**
     * Returns the interaction contexts for a global command.
     *
     * @return an immutable set of interaction contexts
     */
    public Set<InteractionContext> getContexts() {
        return contexts;
    }

    /**
     * Returns the declarative command permissions.
     *
     * @return the declarative command permissions
     */
    public CommandPermissions getPermissions() {
        return permissions;
    }

    /**
     * Returns the direct options on this command.
     *
     * @return an immutable list of direct command options
     */
    public List<CommandOption> getOptions() {
        return options;
    }

    /**
     * Returns the direct subcommands on this command.
     *
     * @return an immutable list of direct subcommands
     */
    public List<SubcommandDefinition> getSubcommands() {
        return subcommands;
    }

    /**
     * Returns the subcommand groups on this command.
     *
     * @return an immutable list of subcommand groups
     */
    public List<SubcommandGroupDefinition> getSubcommandGroups() {
        return subcommandGroups;
    }

    /**
     * Returns the top-level handler when this command has no subcommands or groups.
     *
     * @return the top-level handler, or {@link Optional#empty()} for subcommand parents
     */
    public Optional<SlashCommandHandler> getHandler() {
        return Optional.ofNullable(handler);
    }

    /**
     * Compares Discord schema properties only, excluding all {@link SlashCommandHandler} and
     * {@link AutocompleteHandler} references.
     *
     * @param other the other command definition to compare
     * @return {@code true} if the Discord schema representation matches
     */
    public boolean schemaEquals(SlashCommandDefinition other) {
        if (this == other) {
            return true;
        }
        if (other == null) {
            return false;
        }
        if (!name.equals(other.name)
                || !description.equals(other.description)
                || !nameLocalizations.equals(other.nameLocalizations)
                || !descriptionLocalizations.equals(other.descriptionLocalizations)
                || !scope.equals(other.scope)
                || !integrationTypes.equals(other.integrationTypes)
                || !contexts.equals(other.contexts)
                || !permissions.equals(other.permissions)
                || options.size() != other.options.size()
                || subcommands.size() != other.subcommands.size()
                || subcommandGroups.size() != other.subcommandGroups.size()) {
            return false;
        }
        for (int i = 0; i < options.size(); i++) {
            if (!options.get(i).schemaEquals(other.options.get(i))) {
                return false;
            }
        }
        for (int i = 0; i < subcommands.size(); i++) {
            if (!subcommands.get(i).schemaEquals(other.subcommands.get(i))) {
                return false;
            }
        }
        for (int i = 0; i < subcommandGroups.size(); i++) {
            if (!subcommandGroups.get(i).schemaEquals(other.subcommandGroups.get(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Computes a hash code over Discord schema properties only, excluding all
     * {@link SlashCommandHandler} and {@link AutocompleteHandler} references.
     *
     * @return the schema hash code
     */
    public int schemaHashCode() {
        int optionsHash = 1;
        for (CommandOption option : options) {
            optionsHash = 31 * optionsHash + option.schemaHashCode();
        }
        int subcommandsHash = 1;
        for (SubcommandDefinition subcommand : subcommands) {
            subcommandsHash = 31 * subcommandsHash + subcommand.schemaHashCode();
        }
        int groupsHash = 1;
        for (SubcommandGroupDefinition group : subcommandGroups) {
            groupsHash = 31 * groupsHash + group.schemaHashCode();
        }
        return Objects.hash(
                name,
                description,
                nameLocalizations,
                descriptionLocalizations,
                scope,
                integrationTypes,
                contexts,
                permissions,
                optionsHash,
                subcommandsHash,
                groupsHash);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SlashCommandDefinition that)) {
            return false;
        }
        return name.equals(that.name)
                && description.equals(that.description)
                && nameLocalizations.equals(that.nameLocalizations)
                && descriptionLocalizations.equals(that.descriptionLocalizations)
                && scope.equals(that.scope)
                && integrationTypes.equals(that.integrationTypes)
                && contexts.equals(that.contexts)
                && permissions.equals(that.permissions)
                && options.equals(that.options)
                && subcommands.equals(that.subcommands)
                && subcommandGroups.equals(that.subcommandGroups)
                && Objects.equals(handler, that.handler);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                name,
                description,
                nameLocalizations,
                descriptionLocalizations,
                scope,
                integrationTypes,
                contexts,
                permissions,
                options,
                subcommands,
                subcommandGroups,
                handler);
    }

    @Override
    public String toString() {
        return "SlashCommandDefinition[name=" + name + ", scope=" + scope + "]";
    }

    /**
     * Builder for {@link SlashCommandDefinition}.
     */
    public static final class Builder {

        private String name;
        private String description;
        private Map<DiscordLocale, String> nameLocalizations = Map.of();
        private Map<DiscordLocale, String> descriptionLocalizations = Map.of();
        private CommandScope scope = CommandScope.global();
        private Set<IntegrationType> integrationTypes = Set.of();
        private Set<InteractionContext> contexts = Set.of();
        private CommandPermissions permissions = CommandPermissions.unrestricted();
        private List<CommandOption> options = List.of();
        private List<SubcommandDefinition> subcommands = List.of();
        private List<SubcommandGroupDefinition> subcommandGroups = List.of();
        private SlashCommandHandler handler;

        private Builder() {
        }

        /**
         * Sets the command name.
         *
         * @param name command name (1–32 code points, lowercase)
         * @return this builder
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Sets the command description.
         *
         * @param description command description (1–100 code points)
         * @return this builder
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * Sets localized command names.
         *
         * @param nameLocalizations localized command names
         * @return this builder
         */
        public Builder nameLocalizations(Map<DiscordLocale, String> nameLocalizations) {
            this.nameLocalizations = CommandValidation.copyNameLocalizations(nameLocalizations);
            return this;
        }

        /**
         * Sets localized command descriptions.
         *
         * @param descriptionLocalizations localized command descriptions
         * @return this builder
         */
        public Builder descriptionLocalizations(Map<DiscordLocale, String> descriptionLocalizations) {
            this.descriptionLocalizations =
                    CommandValidation.copyDescriptionLocalizations(descriptionLocalizations);
            return this;
        }

        /**
         * Sets the registration target scope.
         *
         * @param scope registration target scope
         * @return this builder
         */
        public Builder scope(CommandScope scope) {
            this.scope = scope;
            return this;
        }

        /**
         * Sets installation contexts for global commands.
         *
         * @param integrationTypes global installation contexts
         * @return this builder
         */
        public Builder integrationTypes(Collection<IntegrationType> integrationTypes) {
            Objects.requireNonNull(integrationTypes, "integrationTypes must not be null");
            this.integrationTypes = EnumSet.copyOf(
                    integrationTypes.isEmpty()
                            ? EnumSet.noneOf(IntegrationType.class)
                            : integrationTypes);
            return this;
        }

        /**
         * Sets interaction contexts for global commands.
         *
         * @param contexts global interaction contexts
         * @return this builder
         */
        public Builder contexts(Collection<InteractionContext> contexts) {
            Objects.requireNonNull(contexts, "contexts must not be null");
            this.contexts = EnumSet.copyOf(
                    contexts.isEmpty()
                            ? EnumSet.noneOf(InteractionContext.class)
                            : contexts);
            return this;
        }

        /**
         * Sets declarative command permissions.
         *
         * @param permissions declarative command permissions
         * @return this builder
         */
        public Builder permissions(CommandPermissions permissions) {
            this.permissions = permissions;
            return this;
        }

        /**
         * Sets direct command options.
         *
         * @param options direct command options (max 25)
         * @return this builder
         */
        public Builder options(Collection<CommandOption> options) {
            Objects.requireNonNull(options, "options must not be null");
            this.options = new ArrayList<>(options);
            return this;
        }

        /**
         * Sets direct subcommands.
         *
         * @param subcommands direct subcommands
         * @return this builder
         */
        public Builder subcommands(Collection<SubcommandDefinition> subcommands) {
            Objects.requireNonNull(subcommands, "subcommands must not be null");
            this.subcommands = new ArrayList<>(subcommands);
            return this;
        }

        /**
         * Sets subcommand groups.
         *
         * @param subcommandGroups subcommand groups
         * @return this builder
         */
        public Builder subcommandGroups(Collection<SubcommandGroupDefinition> subcommandGroups) {
            Objects.requireNonNull(subcommandGroups, "subcommandGroups must not be null");
            this.subcommandGroups = new ArrayList<>(subcommandGroups);
            return this;
        }

        /**
         * Sets the top-level execution handler.
         *
         * @param handler top-level execution handler (forbidden when subcommands/groups exist)
         * @return this builder
         */
        public Builder handler(SlashCommandHandler handler) {
            this.handler = handler;
            return this;
        }

        /**
         * Validates all configured properties and builds an immutable {@link SlashCommandDefinition}.
         *
         * @return the validated immutable {@link SlashCommandDefinition}
         */
        public SlashCommandDefinition build() {
            return new SlashCommandDefinition(this);
        }
    }
}
