package com.minebridge.api.command;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable definition of a Discord slash subcommand.
 */
public final class SubcommandDefinition {

    private final String name;
    private final String description;
    private final Map<DiscordLocale, String> nameLocalizations;
    private final Map<DiscordLocale, String> descriptionLocalizations;
    private final List<CommandOption> options;
    private final SlashCommandHandler handler;

    private SubcommandDefinition(Builder builder) {
        this.name = CommandValidation.validateName(builder.name, "subcommand name");
        this.description = CommandValidation.validateDescription(
                builder.description, "subcommand description");
        this.nameLocalizations = CommandValidation.copyNameLocalizations(builder.nameLocalizations);
        this.descriptionLocalizations =
                CommandValidation.copyDescriptionLocalizations(builder.descriptionLocalizations);
        this.options = validateOptions(builder.options);
        this.handler = Objects.requireNonNull(
                builder.handler, "SubcommandDefinition requires a SlashCommandHandler");
    }

    /**
     * Creates a new {@link Builder} for {@link SubcommandDefinition}.
     *
     * @return a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    static List<CommandOption> validateOptions(List<CommandOption> rawOptions) {
        Objects.requireNonNull(rawOptions, "options must not be null");
        if (rawOptions.isEmpty()) {
            return List.of();
        }
        if (rawOptions.size() > CommandValidation.MAX_OPTIONS) {
            throw new IllegalArgumentException(
                    "Cannot define more than " + CommandValidation.MAX_OPTIONS + " options");
        }
        Set<String> seenNames = new HashSet<>(rawOptions.size());
        boolean sawOptional = false;
        List<CommandOption> copy = new ArrayList<>(rawOptions.size());
        for (CommandOption option : rawOptions) {
            Objects.requireNonNull(option, "options must not contain null");
            if (!seenNames.add(option.getName())) {
                throw new IllegalArgumentException("Duplicate option name: '" + option.getName() + "'");
            }
            if (option.isRequired()) {
                if (sawOptional) {
                    throw new IllegalArgumentException(
                            "Required option '" + option.getName()
                                    + "' must appear before optional options");
                }
            } else {
                sawOptional = true;
            }
            copy.add(option);
        }
        return List.copyOf(copy);
    }

    /**
     * Returns the validated subcommand name.
     *
     * @return the validated subcommand name; never {@code null}
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the validated subcommand description.
     *
     * @return the validated subcommand description; never {@code null}
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the localized subcommand names.
     *
     * @return an immutable map of localized subcommand names
     */
    public Map<DiscordLocale, String> getNameLocalizations() {
        return nameLocalizations;
    }

    /**
     * Returns the localized subcommand descriptions.
     *
     * @return an immutable map of localized subcommand descriptions
     */
    public Map<DiscordLocale, String> getDescriptionLocalizations() {
        return descriptionLocalizations;
    }

    /**
     * Returns the options for this subcommand.
     *
     * @return an immutable list of options for this subcommand
     */
    public List<CommandOption> getOptions() {
        return options;
    }

    /**
     * Returns the execution handler for this subcommand.
     *
     * @return the execution handler for this subcommand; never {@code null}
     */
    public SlashCommandHandler getHandler() {
        return handler;
    }

    int characterBudget() {
        int budget = CommandValidation.fieldBudget(name, nameLocalizations)
                + CommandValidation.fieldBudget(description, descriptionLocalizations);
        for (CommandOption option : options) {
            budget += option.characterBudget();
        }
        return budget;
    }

    /**
     * Compares Discord schema properties only, excluding {@link SlashCommandHandler} and
     * option {@link AutocompleteHandler} references.
     *
     * @param other the other subcommand to compare
     * @return {@code true} if the Discord schema matches
     */
    public boolean schemaEquals(SubcommandDefinition other) {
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
                || options.size() != other.options.size()) {
            return false;
        }
        for (int i = 0; i < options.size(); i++) {
            if (!options.get(i).schemaEquals(other.options.get(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Computes a hash code over Discord schema properties only, excluding handlers.
     *
     * @return the schema hash code
     */
    public int schemaHashCode() {
        int optionsHash = 1;
        for (CommandOption option : options) {
            optionsHash = 31 * optionsHash + option.schemaHashCode();
        }
        return Objects.hash(name, description, nameLocalizations, descriptionLocalizations, optionsHash);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SubcommandDefinition that)) {
            return false;
        }
        return name.equals(that.name)
                && description.equals(that.description)
                && nameLocalizations.equals(that.nameLocalizations)
                && descriptionLocalizations.equals(that.descriptionLocalizations)
                && options.equals(that.options)
                && handler.equals(that.handler);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, description, nameLocalizations, descriptionLocalizations, options, handler);
    }

    @Override
    public String toString() {
        return "SubcommandDefinition[name=" + name + ", options=" + options.size() + "]";
    }

    /**
     * Builder for {@link SubcommandDefinition}.
     */
    public static final class Builder {

        private String name;
        private String description;
        private Map<DiscordLocale, String> nameLocalizations = Map.of();
        private Map<DiscordLocale, String> descriptionLocalizations = Map.of();
        private List<CommandOption> options = List.of();
        private SlashCommandHandler handler;

        private Builder() {
        }

        /**
         * Sets the subcommand name.
         *
         * @param name subcommand name (1–32 code points, lowercase)
         * @return this builder
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Sets the subcommand description.
         *
         * @param description subcommand description (1–100 code points)
         * @return this builder
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * Sets localized subcommand names.
         *
         * @param nameLocalizations localized subcommand names
         * @return this builder
         */
        public Builder nameLocalizations(Map<DiscordLocale, String> nameLocalizations) {
            this.nameLocalizations = CommandValidation.copyNameLocalizations(nameLocalizations);
            return this;
        }

        /**
         * Sets localized subcommand descriptions.
         *
         * @param descriptionLocalizations localized subcommand descriptions
         * @return this builder
         */
        public Builder descriptionLocalizations(Map<DiscordLocale, String> descriptionLocalizations) {
            this.descriptionLocalizations =
                    CommandValidation.copyDescriptionLocalizations(descriptionLocalizations);
            return this;
        }

        /**
         * Sets the options for this subcommand.
         *
         * @param options subcommand options (max 25, required before optional)
         * @return this builder
         */
        public Builder options(Collection<CommandOption> options) {
            Objects.requireNonNull(options, "options must not be null");
            this.options = new ArrayList<>(options);
            return this;
        }

        /**
         * Sets the execution handler for this subcommand.
         *
         * @param handler execution handler for this subcommand
         * @return this builder
         */
        public Builder handler(SlashCommandHandler handler) {
            this.handler = handler;
            return this;
        }

        /**
         * Validates all configured properties and builds an immutable {@link SubcommandDefinition}.
         *
         * @return the validated immutable {@link SubcommandDefinition}
         */
        public SubcommandDefinition build() {
            return new SubcommandDefinition(this);
        }
    }
}
