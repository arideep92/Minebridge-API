package com.minebridge.api.component;

import java.util.Objects;
import java.util.Optional;

/**
 * Immutable choice option for a {@link StringSelectMenu}.
 */
public final class StringSelectOption {

    private final String label;
    private final String value;
    private final String description;
    private final DiscordEmoji emoji;
    private final boolean defaultSelected;

    private StringSelectOption(Builder builder) {
        this.label = ComponentValidation.validateRequiredText(
                builder.label, ComponentValidation.MAX_OPTION_LABEL_LENGTH, "option label");
        this.value = ComponentValidation.validateRequiredText(
                builder.value, ComponentValidation.MAX_OPTION_VALUE_LENGTH, "option value");
        this.description = ComponentValidation.validateOptionalText(
                builder.description, ComponentValidation.MAX_OPTION_DESCRIPTION_LENGTH, "option description");
        this.emoji = builder.emoji;
        this.defaultSelected = builder.defaultSelected;
    }

    /**
     * Creates a {@link StringSelectOption} with the given display label and value.
     *
     * @param label user-facing option label (1–100 chars)
     * @param value developer-defined option value (1–100 chars)
     * @return the constructed {@link StringSelectOption}
     */
    public static StringSelectOption of(String label, String value) {
        return builder().label(label).value(value).build();
    }

    /**
     * Creates a new {@link Builder} for {@link StringSelectOption}.
     *
     * @return a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns the user-facing option label.
     *
     * @return the option label (1–100 chars)
     */
    public String getLabel() {
        return label;
    }

    /**
     * Returns the developer-defined option value.
     *
     * @return the option value (1–100 chars)
     */
    public String getValue() {
        return value;
    }

    /**
     * Returns the optional option description.
     *
     * @return an {@link Optional} containing the description (max 100 chars)
     */
    public Optional<String> getDescription() {
        return Optional.ofNullable(description);
    }

    /**
     * Returns the optional emoji for this option.
     *
     * @return an {@link Optional} containing the {@link DiscordEmoji}
     */
    public Optional<DiscordEmoji> getEmoji() {
        return Optional.ofNullable(emoji);
    }

    /**
     * Returns whether this option is selected by default.
     *
     * @return {@code true} if selected by default
     */
    public boolean isDefaultSelected() {
        return defaultSelected;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof StringSelectOption that)) {
            return false;
        }
        return defaultSelected == that.defaultSelected
                && label.equals(that.label)
                && value.equals(that.value)
                && Objects.equals(description, that.description)
                && Objects.equals(emoji, that.emoji);
    }

    @Override
    public int hashCode() {
        return Objects.hash(label, value, description, emoji, defaultSelected);
    }

    /** Builder for {@link StringSelectOption}. */
    public static final class Builder {
        private String label;
        private String value;
        private String description;
        private DiscordEmoji emoji;
        private boolean defaultSelected;

        private Builder() {
        }

        /**
         * Sets the user-facing option label.
         *
         * @param label user-facing option label (1–100 chars)
         * @return this builder
         */
        public Builder label(String label) { this.label = label; return this; }
        /**
         * Sets the option value.
         *
         * @param value unique developer-defined option value (1–100 chars)
         * @return this builder
         */
        public Builder value(String value) { this.value = value; return this; }
        /**
         * Sets the optional description.
         *
         * @param description optional option description (max 100 chars)
         * @return this builder
         */
        public Builder description(String description) { this.description = description; return this; }
        /**
         * Sets the optional emoji.
         *
         * @param emoji optional {@link DiscordEmoji}
         * @return this builder
         */
        public Builder emoji(DiscordEmoji emoji) { this.emoji = emoji; return this; }
        /**
         * Sets whether this option is pre-selected.
         *
         * @param defaultSelected whether this option is pre-selected
         * @return this builder
         */
        public Builder defaultSelected(boolean defaultSelected) { this.defaultSelected = defaultSelected; return this; }

        /**
         * Builds and validates the option.
         *
         * @return the validated immutable {@link StringSelectOption}
         */
        public StringSelectOption build() {
            return new StringSelectOption(this);
        }
    }
}
