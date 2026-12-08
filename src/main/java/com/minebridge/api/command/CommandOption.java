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

    /**
     * Creates a new {@link Builder} for {@link CommandOption}.
     *
     * @return a new builder instance
     */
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

    /**
     * Returns the option type.
     *
     * @return the option type; never {@code null}
     */
    public CommandOptionType getType() {
        return type;
    }

    /**
     * Returns the validated option name.
     *
     * @return the validated option name; never {@code null}
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the validated option description.
     *
     * @return the validated option description; never {@code null}
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the localized option names.
     *
     * @return an immutable map of localized option names
     */
    public Map<DiscordLocale, String> getNameLocalizations() {
        return nameLocalizations;
    }

    /**
     * Returns the localized option descriptions.
     *
     * @return an immutable map of localized option descriptions
     */
    public Map<DiscordLocale, String> getDescriptionLocalizations() {
        return descriptionLocalizations;
    }

    /**
     * Returns whether this option is required.
     *
     * @return {@code true} if the option is required
     */
    public boolean isRequired() {
        return required;
    }

    /**
     * Returns whether dynamic autocomplete is enabled.
     *
     * @return {@code true} if dynamic autocomplete is enabled
     */
    public boolean isAutocomplete() {
        return autocomplete;
    }

    /**
     * Returns the configured autocomplete handler, if present.
     *
     * @return the {@link AutocompleteHandler}, if autocomplete is enabled
     */
    public Optional<AutocompleteHandler> getAutocompleteHandler() {
        return Optional.ofNullable(autocompleteHandler);
    }

    /**
     * Returns the predefined choices for this option.
     *
     * @return an immutable list of predefined choices
     */
    public List<CommandChoice> getChoices() {
        return choices;
    }

    /**
     * Returns the minimum safe integer value, if configured.
     *
     * @return the minimum safe integer value, if configured
     */
    public OptionalLong getMinIntegerValue() {
        return minIntegerValue != null ? OptionalLong.of(minIntegerValue) : OptionalLong.empty();
    }

    /**
     * Returns the maximum safe integer value, if configured.
     *
     * @return the maximum safe integer value, if configured
     */
    public OptionalLong getMaxIntegerValue() {
        return maxIntegerValue != null ? OptionalLong.of(maxIntegerValue) : OptionalLong.empty();
    }

    /**
     * Returns the minimum finite number value, if configured.
     *
     * @return the minimum finite number value, if configured
     */
    public OptionalDouble getMinNumberValue() {
        return minNumberValue != null ? OptionalDouble.of(minNumberValue) : OptionalDouble.empty();
    }

    /**
     * Returns the maximum finite number value, if configured.
     *
     * @return the maximum finite number value, if configured
     */
    public OptionalDouble getMaxNumberValue() {
        return maxNumberValue != null ? OptionalDouble.of(maxNumberValue) : OptionalDouble.empty();
    }

    /**
     * Returns the minimum string length (0–6000), if configured.
     *
     * @return the minimum string length (0–6000), if configured
     */
    public OptionalInt getMinLength() {
        return minLength != null ? OptionalInt.of(minLength) : OptionalInt.empty();
    }

    /**
     * Returns the maximum string length (1–6000), if configured.
     *
     * @return the maximum string length (1–6000), if configured
     */
    public OptionalInt getMaxLength() {
        return maxLength != null ? OptionalInt.of(maxLength) : OptionalInt.empty();
    }

    /**
     * Returns the allowed channel types for {@link CommandOptionType#CHANNEL}.
     *
     * @return an immutable set of allowed channel types
     */
    public Set<DiscordChannelType> getAllowedChannelTypes() {
        return allowedChannelTypes;
    }

    /**
     * Returns the allowed file-type filters for {@link CommandOptionType#ATTACHMENT}.
     *
     * @return an immutable list of allowed file-type filters
     */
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
     * <p>Numeric bounds treat {@code -0.0} and {@code +0.0} as equivalent, consistent with
     * {@link #schemaHashCode()}.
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
                && Objects.equals(normalizeZero(minNumberValue), normalizeZero(other.minNumberValue))
                && Objects.equals(normalizeZero(maxNumberValue), normalizeZero(other.maxNumberValue))
                && Objects.equals(minLength, other.minLength)
                && Objects.equals(maxLength, other.maxLength)
                && allowedChannelTypes.equals(other.allowedChannelTypes)
                && attachmentFileTypes.equals(other.attachmentFileTypes);
    }

    /**
     * Computes a hash code over Discord schema properties only, excluding
     * {@link AutocompleteHandler}.
     *
     * <p>Numeric bounds normalize {@code -0.0} to {@code +0.0} to remain consistent with
     * {@link #schemaEquals(CommandOption)}.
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
                normalizeZero(minNumberValue),
                normalizeZero(maxNumberValue),
                minLength,
                maxLength,
                allowedChannelTypes,
                attachmentFileTypes);
    }

    private static Double normalizeZero(Double value) {
        if (value == null) {
            return null;
        }
        return value == 0.0d ? Double.valueOf(0.0d) : value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CommandOption that)) {
            return false;
        }
        return required == that.required
                && autocomplete == that.autocomplete
                && type == that.type
                && name.equals(that.name)
                && description.equals(that.description)
                && nameLocalizations.equals(that.nameLocalizations)
                && descriptionLocalizations.equals(that.descriptionLocalizations)
                && choices.equals(that.choices)
                && Objects.equals(minIntegerValue, that.minIntegerValue)
                && Objects.equals(maxIntegerValue, that.maxIntegerValue)
                && Objects.equals(minNumberValue, that.minNumberValue)
                && Objects.equals(maxNumberValue, that.maxNumberValue)
                && Objects.equals(minLength, that.minLength)
                && Objects.equals(maxLength, that.maxLength)
                && allowedChannelTypes.equals(that.allowedChannelTypes)
                && attachmentFileTypes.equals(that.attachmentFileTypes)
                && Objects.equals(autocompleteHandler, that.autocompleteHandler);
    }

    @Override
    public int hashCode() {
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
                attachmentFileTypes,
                autocompleteHandler);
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

        /**
         * Sets the option type.
         *
         * @param type option type
         * @return this builder
         */
        public Builder type(CommandOptionType type) {
            this.type = type;
            return this;
        }

        /**
         * Sets the option name.
         *
         * @param name option name (1–32 code points, lowercase)
         * @return this builder
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Sets the option description.
         *
         * @param description option description (1–100 code points)
         * @return this builder
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * Sets localized option names.
         *
         * @param nameLocalizations localized option names
         * @return this builder
         */
        public Builder nameLocalizations(Map<DiscordLocale, String> nameLocalizations) {
            this.nameLocalizations = CommandValidation.copyNameLocalizations(nameLocalizations);
            return this;
        }

        /**
         * Sets localized option descriptions.
         *
         * @param descriptionLocalizations localized option descriptions
         * @return this builder
         */
        public Builder descriptionLocalizations(Map<DiscordLocale, String> descriptionLocalizations) {
            this.descriptionLocalizations =
                    CommandValidation.copyDescriptionLocalizations(descriptionLocalizations);
            return this;
        }

        /**
         * Sets whether this option is required.
         *
         * @param required whether the option is required
         * @return this builder
         */
        public Builder required(boolean required) {
            this.required = required;
            return this;
        }

        /**
         * Sets whether dynamic autocomplete is enabled.
         *
         * @param autocomplete whether dynamic autocomplete is enabled
         * @return this builder
         */
        public Builder autocomplete(boolean autocomplete) {
            this.autocomplete = autocomplete;
            return this;
        }

        /**
         * Sets the autocomplete handler for this option.
         *
         * @param autocompleteHandler handler for dynamic autocomplete suggestions
         * @return this builder
         */
        public Builder autocompleteHandler(AutocompleteHandler autocompleteHandler) {
            this.autocompleteHandler = autocompleteHandler;
            return this;
        }

        /**
         * Sets predefined choices for this option.
         *
         * @param choices predefined choices (max 25)
         * @return this builder
         */
        public Builder choices(Collection<? extends CommandChoice> choices) {
            Objects.requireNonNull(choices, "choices must not be null");
            this.choices = new ArrayList<>(choices);
            return this;
        }

        /**
         * Sets the minimum safe integer value.
         *
         * @param minIntegerValue minimum safe 53-bit integer value
         * @return this builder
         */
        public Builder minIntegerValue(long minIntegerValue) {
            this.minIntegerValue = minIntegerValue;
            return this;
        }

        /**
         * Sets the maximum safe integer value.
         *
         * @param maxIntegerValue maximum safe 53-bit integer value
         * @return this builder
         */
        public Builder maxIntegerValue(long maxIntegerValue) {
            this.maxIntegerValue = maxIntegerValue;
            return this;
        }

        /**
         * Sets the minimum finite number value.
         *
         * @param minNumberValue minimum finite number value
         * @return this builder
         */
        public Builder minNumberValue(double minNumberValue) {
            this.minNumberValue = minNumberValue;
            return this;
        }

        /**
         * Sets the maximum finite number value.
         *
         * @param maxNumberValue maximum finite number value
         * @return this builder
         */
        public Builder maxNumberValue(double maxNumberValue) {
            this.maxNumberValue = maxNumberValue;
            return this;
        }

        /**
         * Sets the minimum string length.
         *
         * @param minLength minimum string length (0–6000)
         * @return this builder
         */
        public Builder minLength(int minLength) {
            this.minLength = minLength;
            return this;
        }

        /**
         * Sets the maximum string length.
         *
         * @param maxLength maximum string length (1–6000)
         * @return this builder
         */
        public Builder maxLength(int maxLength) {
            this.maxLength = maxLength;
            return this;
        }

        /**
         * Sets allowed channel types for {@link CommandOptionType#CHANNEL}.
         *
         * @param allowedChannelTypes allowed channel types
         * @return this builder
         */
        public Builder allowedChannelTypes(Collection<DiscordChannelType> allowedChannelTypes) {
            Objects.requireNonNull(allowedChannelTypes, "allowedChannelTypes must not be null");
            this.allowedChannelTypes = new LinkedHashSet<>(allowedChannelTypes);
            return this;
        }

        /**
         * Sets allowed file-type filters for {@link CommandOptionType#ATTACHMENT}.
         *
         * @param attachmentFileTypes allowed file-type filters (max 10)
         * @return this builder
         */
        public Builder attachmentFileTypes(Collection<String> attachmentFileTypes) {
            Objects.requireNonNull(attachmentFileTypes, "attachmentFileTypes must not be null");
            this.attachmentFileTypes = new ArrayList<>(attachmentFileTypes);
            return this;
        }

        /**
         * Validates all configured properties and builds an immutable {@link CommandOption}.
         *
         * @return the validated immutable {@link CommandOption}
         */
        public CommandOption build() {
            return new CommandOption(this);
        }
    }
}
