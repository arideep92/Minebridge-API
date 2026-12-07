package com.minebridge.api.command;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable definition of a Discord slash subcommand group containing 1 to 25
 * {@link SubcommandDefinition} entries.
 */
public final class SubcommandGroupDefinition {

    private final String name;
    private final String description;
    private final Map<DiscordLocale, String> nameLocalizations;
    private final Map<DiscordLocale, String> descriptionLocalizations;
    private final List<SubcommandDefinition> subcommands;

    private SubcommandGroupDefinition(Builder builder) {
        this.name = CommandValidation.validateName(builder.name, "subcommand group name");
        this.description = CommandValidation.validateDescription(
                builder.description, "subcommand group description");
        this.nameLocalizations = CommandValidation.copyNameLocalizations(builder.nameLocalizations);
        this.descriptionLocalizations =
                CommandValidation.copyDescriptionLocalizations(builder.descriptionLocalizations);
        this.subcommands = validateSubcommands(builder.subcommands);
    }

    public static Builder builder() {
        return new Builder();
    }

    private static List<SubcommandDefinition> validateSubcommands(List<SubcommandDefinition> raw) {
        Objects.requireNonNull(raw, "subcommands must not be null");
        if (raw.isEmpty()) {
            throw new IllegalArgumentException("SubcommandGroupDefinition must contain at least 1 subcommand");
        }
        if (raw.size() > CommandValidation.MAX_SUBCOMMANDS) {
            throw new IllegalArgumentException(
                    "SubcommandGroupDefinition cannot contain more than "
                            + CommandValidation.MAX_SUBCOMMANDS + " subcommands");
        }
        Set<String> seenNames = new HashSet<>(raw.size());
        List<SubcommandDefinition> copy = new ArrayList<>(raw.size());
        for (SubcommandDefinition subcommand : raw) {
            Objects.requireNonNull(subcommand, "subcommands must not contain null");
            if (!seenNames.add(subcommand.getName())) {
                throw new IllegalArgumentException(
                        "Duplicate subcommand name in group: '" + subcommand.getName() + "'");
            }
            copy.add(subcommand);
        }
        return List.copyOf(copy);
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Map<DiscordLocale, String> getNameLocalizations() {
        return nameLocalizations;
    }

    public Map<DiscordLocale, String> getDescriptionLocalizations() {
        return descriptionLocalizations;
    }

    public List<SubcommandDefinition> getSubcommands() {
        return subcommands;
    }

    int characterBudget() {
        int budget = CommandValidation.fieldBudget(name, nameLocalizations)
                + CommandValidation.fieldBudget(description, descriptionLocalizations);
        for (SubcommandDefinition subcommand : subcommands) {
            budget += subcommand.characterBudget();
        }
        return budget;
    }

    /**
     * Compares Discord schema properties only, excluding handler references.
     *
     * @param other the other group to compare
     * @return {@code true} if the Discord schema matches
     */
    public boolean schemaEquals(SubcommandGroupDefinition other) {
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
                || subcommands.size() != other.subcommands.size()) {
            return false;
        }
        for (int i = 0; i < subcommands.size(); i++) {
            if (!subcommands.get(i).schemaEquals(other.subcommands.get(i))) {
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
        int subHash = 1;
        for (SubcommandDefinition subcommand : subcommands) {
            subHash = 31 * subHash + subcommand.schemaHashCode();
        }
        return Objects.hash(name, description, nameLocalizations, descriptionLocalizations, subHash);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SubcommandGroupDefinition that)) {
            return false;
        }
        return name.equals(that.name)
                && description.equals(that.description)
                && nameLocalizations.equals(that.nameLocalizations)
                && descriptionLocalizations.equals(that.descriptionLocalizations)
                && subcommands.equals(that.subcommands);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, description, nameLocalizations, descriptionLocalizations, subcommands);
    }

    @Override
    public String toString() {
        return "SubcommandGroupDefinition[name=" + name + ", subcommands=" + subcommands.size() + "]";
    }

    /**
     * Builder for {@link SubcommandGroupDefinition}.
     */
    public static final class Builder {

        private String name;
        private String description;
        private Map<DiscordLocale, String> nameLocalizations = Map.of();
        private Map<DiscordLocale, String> descriptionLocalizations = Map.of();
        private List<SubcommandDefinition> subcommands = List.of();

        private Builder() {
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder nameLocalizations(Map<DiscordLocale, String> nameLocalizations) {
            this.nameLocalizations = nameLocalizations;
            return this;
        }

        public Builder descriptionLocalizations(Map<DiscordLocale, String> descriptionLocalizations) {
            this.descriptionLocalizations = descriptionLocalizations;
            return this;
        }

        public Builder subcommands(Collection<SubcommandDefinition> subcommands) {
            Objects.requireNonNull(subcommands, "subcommands must not be null");
            this.subcommands = new ArrayList<>(subcommands);
            return this;
        }

        public SubcommandGroupDefinition build() {
            return new SubcommandGroupDefinition(this);
        }
    }
}
