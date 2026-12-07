package com.minebridge.api.command;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.Set;

/**
 * Immutable definition of a Discord slash command option.
 *
 * <p>All option properties are validated against {@link CommandOptionType} compatibility
 * rules and Discord platform bounds during {@link Builder#build()}.
 */
public final class CommandOption {

    private final CommandOptionType type;
    private final String name;
    private final String description;
    private final Map<DiscordLocale, String> nameLocalizations;
    private final Map<DiscordLocale, String> descriptionLocalizations;
    private final boolean required;
    private final boolean autocomplete;
    private final AutocompleteHandler autocompleteHandler;
    private final List<CommandChoice> choices;
    private final Long minIntegerValue;
    private final Long maxIntegerValue;
    private final Double minNumberValue;
    private final Double maxNumberValue;
    private final Integer minLength;
    private final Integer maxLength;
    private final Set<DiscordChannelType> allowedChannelTypes;
    private final List<String> attachmentFileTypes;

    private CommandOption(Builder builder) {
        this.type = Objects.requireNonNull(builder.type, "option type must not be null");
        this.name = CommandValidation.validateName(builder.name, "option name");
        this.description = CommandValidation.validateDescription(builder.description, "option description");
        this.nameLocalizations = CommandValidation.copyNameLocalizations(builder.nameLocalizations);
        this.descriptionLocalizations =
                CommandValidation.copyDescriptionLocalizations(builder.descriptionLocalizations);
        this.required = builder.required;
        this.autocomplete = builder.autocomplete;
        this.autocompleteHandler = builder.autocompleteHandler;
        this.choices = validateChoices(this.type, this.autocomplete, builder.choices);
        this.minIntegerValue = validateIntegerBound(this.type, builder.minIntegerValue, "minIntegerValue");
        this.maxIntegerValue = validateIntegerBound(this.type, builder.maxIntegerValue, "maxIntegerValue");
        this.minNumberValue = validateNumberBound(this.type, builder.minNumberValue, "minNumberValue");
        this.maxNumberValue = validateNumberBound(this.type, builder.maxNumberValue, "maxNumberValue");
        this.minLength = validateStringLengthBound(this.type, builder.minLength, 0, "minLength");
        this.maxLength = validateStringLengthBound(this.type, builder.maxLength, 1, "maxLength");
        this.allowedChannelTypes = validateChannelTypes(this.type, builder.allowedChannelTypes);
        this.attachmentFileTypes = validateAttachmentFileTypes(this.type, builder.attachmentFileTypes);

        validateAutocompleteState();
        validateNumericBoundsAndChoices();
        validateStringLengthOrder();
    }

    public static Builder builder() {
        return new Builder();
    }

    private static List<CommandChoice> validateChoices(
            CommandOptionType type, boolean autocomplete, List<CommandChoice> rawChoices) {
        Objects.requireNonNull(rawChoices, "choices must not be null");
        if (rawChoices.isEmpty()) {
            return List.of();
        }
        if (!type.supportsChoices()) {
            throw new IllegalArgumentException(
                    "Option type " + type + " does not support predefined choices");
        }
        if (autocomplete) {
            throw new IllegalArgumentException(
                    "Choices and autocomplete cannot both be enabled on the same option");
        }
        if (rawChoices.size() > CommandValidation.MAX_CHOICES) {
            throw new IllegalArgumentException(
                    "Option cannot define more than " + CommandValidation.MAX_CHOICES + " choices");
        }
        List<CommandChoice> copy = new ArrayList<>(rawChoices.size());
        for (CommandChoice choice : rawChoices) {
            Objects.requireNonNull(choice, "choices must not contain null");
            if (choice.optionType() != type) {
                throw new IllegalArgumentException(
                        "Choice type " + choice.optionType() + " does not match option type " + type);
            }
            copy.add(choice);
        }
        return List.copyOf(copy);
    }

    private static Long validateIntegerBound(CommandOptionType type, Long value, String fieldName) {
        if (value == null) {
            return null;
        }
        if (type != CommandOptionType.INTEGER) {
            throw new IllegalArgumentException(fieldName + " is only valid for INTEGER options");
        }
        return CommandValidation.validateSafeInteger(value, fieldName);
    }

    private static Double validateNumberBound(CommandOptionType type, Double value, String fieldName) {
        if (value == null) {
            return null;
        }
        if (type != CommandOptionType.NUMBER) {
            throw new IllegalArgumentException(fieldName + " is only valid for NUMBER options");
        }
        return CommandValidation.validateFiniteNumber(value, fieldName);
    }

    private static Integer validateStringLengthBound(
            CommandOptionType type, Integer value, int minAllowed, String fieldName) {
        if (value == null) {
            return null;
        }
        if (type != CommandOptionType.STRING) {
            throw new IllegalArgumentException(fieldName + " is only valid for STRING options");
        }
        if (value < minAllowed || value > CommandValidation.MAX_STRING_OPTION_LENGTH) {
            throw new IllegalArgumentException(
                    fieldName + " (" + value + ") must be between " + minAllowed
                            + " and " + CommandValidation.MAX_STRING_OPTION_LENGTH);
        }
        return value;
    }

    private static Set<DiscordChannelType> validateChannelTypes(
            CommandOptionType type, Set<DiscordChannelType> rawTypes) {
        Objects.requireNonNull(rawTypes, "allowedChannelTypes must not be null");
        if (rawTypes.isEmpty()) {
            return Set.of();
        }
        if (type != CommandOptionType.CHANNEL) {
            throw new IllegalArgumentException(
                    "allowedChannelTypes is only valid for CHANNEL options");
        }
        Set<DiscordChannelType> copy = new LinkedHashSet<>(rawTypes.size());
        for (DiscordChannelType channelType : rawTypes) {
            copy.add(Objects.requireNonNull(channelType, "allowedChannelTypes must not contain null"));
        }
        return Set.copyOf(copy);
    }

    private static List<String> validateAttachmentFileTypes(
            CommandOptionType type, List<String> rawFileTypes) {
        Objects.requireNonNull(rawFileTypes, "attachmentFileTypes must not be null");
        if (rawFileTypes.isEmpty()) {
            return List.of();
        }
        if (type != CommandOptionType.ATTACHMENT) {
            throw new IllegalArgumentException(
                    "attachmentFileTypes is only valid for ATTACHMENT options");
        }
        if (rawFileTypes.size() > CommandValidation.MAX_ATTACHMENT_FILE_TYPES) {
            throw new IllegalArgumentException(
                    "attachmentFileTypes cannot exceed "
                            + CommandValidation.MAX_ATTACHMENT_FILE_TYPES + " entries");
        }
        List<String> copy = new ArrayList<>(rawFileTypes.size());
        for (String filter : rawFileTypes) {
            Objects.requireNonNull(filter, "attachmentFileTypes must not contain null");
            String trimmed = filter.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("attachmentFileTypes must not contain blank entries");
            }
            copy.add(trimmed);
        }
        return List.copyOf(copy);
    }

    private void validateAutocompleteState() {
        if (autocomplete) {
            if (!type.supportsAutocomplete()) {
                throw new IllegalArgumentException(
                        "Option type " + type + " does not support autocomplete");
            }
            if (autocompleteHandler == null) {
                throw new IllegalArgumentException(
                        "Autocomplete-enabled option '" + name + "' requires an AutocompleteHandler");
            }
        } else if (autocompleteHandler != null) {
            throw new IllegalArgumentException(
                    "AutocompleteHandler cannot be set when autocomplete is disabled on option '" + name + "'");
        }
    }

    private void validateNumericBoundsAndChoices() {
        if (minIntegerValue != null && maxIntegerValue != null && minIntegerValue > maxIntegerValue) {
            throw new IllegalArgumentException(
                    "minIntegerValue (" + minIntegerValue + ") must not exceed maxIntegerValue ("
                            + maxIntegerValue + ")");
        }
        if (minNumberValue != null && maxNumberValue != null && minNumberValue > maxNumberValue) {
            throw new IllegalArgumentException(
                    "minNumberValue (" + minNumberValue + ") must not exceed maxNumberValue ("
                            + maxNumberValue + ")");
        }
        for (CommandChoice choice : choices) {
            if (choice instanceof CommandChoice.IntegerChoice ic) {
                if (minIntegerValue != null && ic.value() < minIntegerValue) {
                    throw new IllegalArgumentException(
                            "IntegerChoice " + ic.value() + " is below minIntegerValue " + minIntegerValue);
                }
                if (maxIntegerValue != null && ic.value() > maxIntegerValue) {
                    throw new IllegalArgumentException(
                            "IntegerChoice " + ic.value() + " exceeds maxIntegerValue " + maxIntegerValue);
                }
            } else if (choice instanceof CommandChoice.NumberChoice nc) {
                if (minNumberValue != null && nc.value() < minNumberValue) {
                    throw new IllegalArgumentException(
                            "NumberChoice " + nc.value() + " is below minNumberValue " + minNumberValue);
                }
                if (maxNumberValue != null && nc.value() > maxNumberValue) {
                    throw new IllegalArgumentException(
                            "NumberChoice " + nc.value() + " exceeds maxNumberValue " + maxNumberValue);
                }
            }
        }
    }

    private void validateStringLengthOrder() {
        if (minLength != null && maxLength != null && minLength > maxLength) {
            throw new IllegalArgumentException(
                    "minLength (" + minLength + ") must not exceed maxLength (" + maxLength + ")");
        }
    }

    public CommandOptionType getType() {
        return type;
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

    public boolean isRequired() {
        return required;
    }

    public boolean isAutocomplete() {
        return autocomplete;
    }

    public Optional<AutocompleteHandler> getAutocompleteHandler() {
        return Optional.ofNullable(autocompleteHandler);
    }

    public List<CommandChoice> getChoices() {
        return choices;
    }

    public OptionalLong getMinIntegerValue() {
        return minIntegerValue != null ? OptionalLong.of(minIntegerValue) : OptionalLong.empty();
    }

    public OptionalLong getMaxIntegerValue() {
        return maxIntegerValue != null ? OptionalLong.of(maxIntegerValue) : OptionalLong.empty();
    }

    public OptionalDouble getMinNumberValue() {
        return minNumberValue != null ? OptionalDouble.of(minNumberValue) : OptionalDouble.empty();
    }

    public OptionalDouble getMaxNumberValue() {
        return maxNumberValue != null ? OptionalDouble.of(maxNumberValue) : OptionalDouble.empty();
    }

    public OptionalInt getMinLength() {
        return minLength != null ? OptionalInt.of(minLength) : OptionalInt.empty();
    }

    public OptionalInt getMaxLength() {
        return maxLength != null ? OptionalInt.of(maxLength) : OptionalInt.empty();
    }

    public Set<DiscordChannelType> getAllowedChannelTypes() {
        return allowedChannelTypes;
    }

    public List<String> getAttachmentFileTypes() {
        return attachmentFileTypes;
    }

    int characterBudget() {
        int budget = CommandValidation.fieldBudget(name, nameLocalizations)
                + CommandValidation.fieldBudget(description, descriptionLocalizations);
        for (CommandChoice choice : choices) {
            budget += CommandValidation.fieldBudget(choice.name(), choice.nameLocalizations());
            if (choice instanceof CommandChoice.StringChoice sc) {
                budget += CommandValidation.codePointLength(sc.value());
            }
        }
        return budget;
    }

    /**
     * Compares Discord schema properties only, excluding {@link AutocompleteHandler}.
     *
     * @param other the other option to compare
     * @return {@code true} if the Discord schema representation matches
     */
    public boolean schemaEquals(CommandOption other) {
        if (this == other) {
            return true;
        }
        if (other == null) {
            return false;
        }
        return required == other.required
                && autocomplete == other.autocomplete
                && type == other.type
                && name.equals(other.name)
                && description.equals(other.description)
                && nameLocalizations.equals(other.nameLocalizations)
                && descriptionLocalizations.equals(other.descriptionLocalizations)
                && choices.equals(other.choices)
                && Objects.equals(minIntegerValue, other.minIntegerValue)
                && Objects.equals(maxIntegerValue, other.maxIntegerValue)
                && Objects.equals(minNumberValue, other.minNumberValue)
                && Objects.equals(maxNumberValue, other.maxNumberValue)
                && Objects.equals(minLength, other.minLength)
                && Objects.equals(maxLength, other.maxLength)
                && allowedChannelTypes.equals(other.allowedChannelTypes)
                && attachmentFileTypes.equals(other.attachmentFileTypes);
    }

    /**
     * Computes a hash code over Discord schema properties only, excluding
     * {@link AutocompleteHandler}.
     *
     * @return the schema hash code
     */
    public int schemaHashCode() {
        return Objects.hash(
                type,
                name,
                description,
                nameLocalizations,
                descriptionLocalizations,
                required,
                autocomplete,
                choices,
                minIntegerValue,
                maxIntegerValue,
                minNumberValue,
                maxNumberValue,
                minLength,
                maxLength,
                allowedChannelTypes,
                attachmentFileTypes);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CommandOption that)) {
            return false;
        }
        return schemaEquals(that) && Objects.equals(autocompleteHandler, that.autocompleteHandler);
    }

    @Override
    public int hashCode() {
        return Objects.hash(schemaHashCode(), autocompleteHandler);
    }

    @Override
    public String toString() {
        return "CommandOption[type=" + type + ", name=" + name + ", required=" + required + "]";
    }

    /**
     * Builder for {@link CommandOption}.
     */
    public static final class Builder {

        private CommandOptionType type;
        private String name;
        private String description;
        private Map<DiscordLocale, String> nameLocalizations = Map.of();
        private Map<DiscordLocale, String> descriptionLocalizations = Map.of();
        private boolean required;
        private boolean autocomplete;
        private AutocompleteHandler autocompleteHandler;
        private List<CommandChoice> choices = List.of();
        private Long minIntegerValue;
        private Long maxIntegerValue;
        private Double minNumberValue;
        private Double maxNumberValue;
        private Integer minLength;
        private Integer maxLength;
        private Set<DiscordChannelType> allowedChannelTypes = Set.of();
        private List<String> attachmentFileTypes = List.of();

        private Builder() {
        }

        public Builder type(CommandOptionType type) {
            this.type = type;
            return this;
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

        public Builder required(boolean required) {
            this.required = required;
            return this;
        }

        public Builder autocomplete(boolean autocomplete) {
            this.autocomplete = autocomplete;
            return this;
        }

        public Builder autocompleteHandler(AutocompleteHandler autocompleteHandler) {
            this.autocompleteHandler = autocompleteHandler;
            return this;
        }

        public Builder choices(Collection<? extends CommandChoice> choices) {
            Objects.requireNonNull(choices, "choices must not be null");
            this.choices = new ArrayList<>(choices);
            return this;
        }

        public Builder minIntegerValue(long minIntegerValue) {
            this.minIntegerValue = minIntegerValue;
            return this;
        }

        public Builder maxIntegerValue(long maxIntegerValue) {
            this.maxIntegerValue = maxIntegerValue;
            return this;
        }

        public Builder minNumberValue(double minNumberValue) {
            this.minNumberValue = minNumberValue;
            return this;
        }

        public Builder maxNumberValue(double maxNumberValue) {
            this.maxNumberValue = maxNumberValue;
            return this;
        }

        public Builder minLength(int minLength) {
            this.minLength = minLength;
            return this;
        }

        public Builder maxLength(int maxLength) {
            this.maxLength = maxLength;
            return this;
        }

        public Builder allowedChannelTypes(Collection<DiscordChannelType> allowedChannelTypes) {
            Objects.requireNonNull(allowedChannelTypes, "allowedChannelTypes must not be null");
            this.allowedChannelTypes = new LinkedHashSet<>(allowedChannelTypes);
            return this;
        }

        public Builder attachmentFileTypes(Collection<String> attachmentFileTypes) {
            Objects.requireNonNull(attachmentFileTypes, "attachmentFileTypes must not be null");
            this.attachmentFileTypes = new ArrayList<>(attachmentFileTypes);
            return this;
        }

        public CommandOption build() {
            return new CommandOption(this);
        }
    }
}
