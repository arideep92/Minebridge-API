package com.minebridge.api.component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Immutable Discord string select menu definition (1–25 {@link StringSelectOption} entries).
 */
public final class StringSelectMenu implements SelectMenuDefinition {

    private final String localId;
    private final String placeholder;
    private final int minValues;
    private final int maxValues;
    private final boolean disabled;
    private final List<StringSelectOption> options;

    private StringSelectMenu(Builder builder) {
        this.localId = ComponentValidation.validateLocalId(builder.localId, "select localId");
        this.placeholder = ComponentValidation.validateOptionalText(
                builder.placeholder, ComponentValidation.MAX_SELECT_PLACEHOLDER_LENGTH, "select placeholder");
        ComponentValidation.validateMinMax(
                builder.minValues, builder.maxValues,
                ComponentValidation.MAX_SELECT_VALUES, "minValues", "maxValues");
        this.minValues = builder.minValues;
        this.maxValues = builder.maxValues;
        this.disabled = builder.disabled;
        Objects.requireNonNull(builder.options, "options must not be null");
        if (builder.options.isEmpty() || builder.options.size() > ComponentValidation.MAX_STRING_SELECT_OPTIONS) {
            throw new IllegalArgumentException(
                    "StringSelectMenu must contain between 1 and "
                            + ComponentValidation.MAX_STRING_SELECT_OPTIONS + " options, got "
                            + builder.options.size());
        }
        List<StringSelectOption> copy = new ArrayList<>(builder.options.size());
        Set<String> seenValues = new HashSet<>();
        int defaultSelectedCount = 0;
        for (StringSelectOption option : builder.options) {
            Objects.requireNonNull(option, "options must not contain null");
            if (!seenValues.add(option.getValue())) {
                throw new IllegalArgumentException(
                        "Duplicate StringSelectOption value '" + option.getValue() + "'");
            }
            if (option.isDefaultSelected()) {
                defaultSelectedCount++;
            }
            copy.add(option);
        }
        if (defaultSelectedCount > this.maxValues) {
            throw new IllegalArgumentException(
                    "Default selected option count (" + defaultSelectedCount
                            + ") must not exceed maxValues (" + this.maxValues + ")");
        }
        this.options = List.copyOf(copy);
    }

    /**
     * Creates a new {@link Builder} for {@link StringSelectMenu}.
     *
     * @return a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    @Override public ComponentType getType() { return ComponentType.STRING_SELECT; }
    @Override public String getLocalId() { return localId; }
    @Override public Optional<String> getPlaceholder() { return Optional.ofNullable(placeholder); }
    @Override public int getMinValues() { return minValues; }
    @Override public int getMaxValues() { return maxValues; }
    @Override public boolean isDisabled() { return disabled; }

    /**
     * Returns options in declaration order (1–25 entries).
     *
     * @return an unmodifiable list of {@link StringSelectOption}
     */
    public List<StringSelectOption> getOptions() {
        return options;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof StringSelectMenu that)) {
            return false;
        }
        return minValues == that.minValues
                && maxValues == that.maxValues
                && disabled == that.disabled
                && localId.equals(that.localId)
                && Objects.equals(placeholder, that.placeholder)
                && options.equals(that.options);
    }

    @Override
    public int hashCode() {
        return Objects.hash(localId, placeholder, minValues, maxValues, disabled, options);
    }

    /** Builder for {@link StringSelectMenu}. */
    public static final class Builder {
        private String localId;
        private String placeholder;
        private int minValues = 1;
        private int maxValues = 1;
        private boolean disabled;
        private List<StringSelectOption> options = new ArrayList<>();

        private Builder() {
        }

        /**
         * Sets the extension-local component ID.
         *
         * @param localId extension-local component ID (1–95 chars)
         * @return this builder
         */
        public Builder localId(String localId) { this.localId = localId; return this; }
        /**
         * Sets the optional placeholder text.
         *
         * @param placeholder optional placeholder text (max 150 chars)
         * @return this builder
         */
        public Builder placeholder(String placeholder) { this.placeholder = placeholder; return this; }
        /**
         * Sets the minimum selection count.
         *
         * @param minValues minimum selections (0–25)
         * @return this builder
         */
        public Builder minValues(int minValues) { this.minValues = minValues; return this; }
        /**
         * Sets the maximum selection count.
         *
         * @param maxValues maximum selections (1–25)
         * @return this builder
         */
        public Builder maxValues(int maxValues) { this.maxValues = maxValues; return this; }
        /**
         * Sets whether the menu is disabled.
         *
         * @param disabled whether the menu is disabled
         * @return this builder
         */
        public Builder disabled(boolean disabled) { this.disabled = disabled; return this; }

        /**
         * Replaces the menu options.
         *
         * @param options 1–25 {@link StringSelectOption} entries with unique values
         * @return this builder
         */
        public Builder options(Collection<StringSelectOption> options) {
            Objects.requireNonNull(options, "options must not be null");
            this.options = new ArrayList<>(options);
            return this;
        }

        /**
         * Appends a single option.
         *
         * @param option a single {@link StringSelectOption} to append
         * @return this builder
         */
        public Builder addOption(StringSelectOption option) {
            Objects.requireNonNull(option, "option must not be null");
            this.options.add(option);
            return this;
        }

        /**
         * Builds and validates the string select menu.
         *
         * @return the validated immutable {@link StringSelectMenu}
         */
        public StringSelectMenu build() {
            return new StringSelectMenu(this);
        }
    }
}
