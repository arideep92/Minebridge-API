package com.minebridge.api.component;

import java.util.Objects;
import java.util.Optional;

/**
 * Immutable text input field definition for a {@link ModalDefinition}.
 */
public final class TextInputField {

    private final String localId;
    private final String label;
    private final TextInputStyle style;
    private final int minLength;
    private final int maxLength;
    private final boolean required;
    private final String value;
    private final String placeholder;

    private TextInputField(Builder builder) {
        this.localId = ComponentValidation.validateLocalId(builder.localId, "text input localId");
        this.label = ComponentValidation.validateRequiredText(
                builder.label, ComponentValidation.MAX_TEXT_INPUT_LABEL_LENGTH, "text input label");
        this.style = Objects.requireNonNull(builder.style, "style must not be null");
        ComponentValidation.validateMinMax(
                builder.minLength, builder.maxLength,
                ComponentValidation.MAX_TEXT_INPUT_LENGTH, "minLength", "maxLength");
        this.minLength = builder.minLength;
        this.maxLength = builder.maxLength;
        this.required = builder.required;
        this.value = validateOptionalValue(builder.value, this.minLength, this.maxLength);
        this.placeholder = ComponentValidation.validateOptionalText(
                builder.placeholder, ComponentValidation.MAX_TEXT_INPUT_PLACEHOLDER_LENGTH, "text input placeholder");
    }

    private static String validateOptionalValue(String value, int minLength, int maxLength) {
        if (value == null) {
            return null;
        }
        if (value.length() > ComponentValidation.MAX_TEXT_INPUT_LENGTH) {
            throw new IllegalArgumentException(
                    "text input value length must not exceed "
                            + ComponentValidation.MAX_TEXT_INPUT_LENGTH + " characters, got " + value.length());
        }
        if (!value.isEmpty() && (value.length() < minLength || value.length() > maxLength)) {
            throw new IllegalArgumentException(
                    "non-empty text input value length (" + value.length()
                            + ") must be between minLength (" + minLength + ") and maxLength (" + maxLength + ")");
        }
        return value;
    }

    /**
     * Creates a new {@link Builder} for {@link TextInputField}.
     *
     * @return a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns the extension-local field ID.
     *
     * @return the field local ID
     */
    public String getLocalId() { return localId; }

    /**
     * Returns the field label.
     *
     * @return the field label (1–45 chars)
     */
    public String getLabel() { return label; }

    /**
     * Returns the input style.
     *
     * @return {@link TextInputStyle#SHORT} or {@link TextInputStyle#PARAGRAPH}
     */
    public TextInputStyle getStyle() { return style; }

    /**
     * Returns the minimum required character length.
     *
     * @return minimum length (0–4000)
     */
    public int getMinLength() { return minLength; }

    /**
     * Returns the maximum allowed character length.
     *
     * @return maximum length (1–4000)
     */
    public int getMaxLength() { return maxLength; }

    /**
     * Returns whether input is required before modal submission.
     *
     * @return {@code true} if required
     */
    public boolean isRequired() { return required; }

    /**
     * Returns the optional pre-filled initial value.
     *
     * @return an {@link Optional} containing the initial value
     */
    public Optional<String> getValue() { return Optional.ofNullable(value); }

    /**
     * Returns the optional placeholder hint text.
     *
     * @return an {@link Optional} containing the placeholder
     */
    public Optional<String> getPlaceholder() { return Optional.ofNullable(placeholder); }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TextInputField that)) {
            return false;
        }
        return minLength == that.minLength
                && maxLength == that.maxLength
                && required == that.required
                && localId.equals(that.localId)
                && label.equals(that.label)
                && style == that.style
                && Objects.equals(value, that.value)
                && Objects.equals(placeholder, that.placeholder);
    }

    @Override
    public int hashCode() {
        return Objects.hash(localId, label, style, minLength, maxLength, required, value, placeholder);
    }

    /** Builder for {@link TextInputField}. */
    public static final class Builder {
        private String localId;
        private String label;
        private TextInputStyle style = TextInputStyle.SHORT;
        private int minLength = 0;
        private int maxLength = ComponentValidation.MAX_TEXT_INPUT_LENGTH;
        private boolean required = true;
        private String value;
        private String placeholder;

        private Builder() {
        }

        /**
         * Sets the extension-local field ID.
         *
         * @param localId extension-local field ID (1–95 chars)
         * @return this builder
         */
        public Builder localId(String localId) { this.localId = localId; return this; }
        /**
         * Sets the field label.
         *
         * @param label field label (1–45 chars)
         * @return this builder
         */
        public Builder label(String label) { this.label = label; return this; }
        /**
         * Sets the input style.
         *
         * @param style input style ({@link TextInputStyle#SHORT} or {@link TextInputStyle#PARAGRAPH})
         * @return this builder
         */
        public Builder style(TextInputStyle style) { this.style = style; return this; }
        /**
         * Sets the minimum character length.
         *
         * @param minLength minimum character length (0–4000)
         * @return this builder
         */
        public Builder minLength(int minLength) { this.minLength = minLength; return this; }
        /**
         * Sets the maximum character length.
         *
         * @param maxLength maximum character length (1–4000)
         * @return this builder
         */
        public Builder maxLength(int maxLength) { this.maxLength = maxLength; return this; }
        /**
         * Sets whether input is required.
         *
         * @param required whether input is required
         * @return this builder
         */
        public Builder required(boolean required) { this.required = required; return this; }
        /**
         * Sets the optional pre-filled value.
         *
         * @param value optional pre-filled value (empty/null or within [minLength, maxLength])
         * @return this builder
         */
        public Builder value(String value) { this.value = value; return this; }
        /**
         * Sets the optional placeholder text.
         *
         * @param placeholder optional placeholder text (max 100 chars)
         * @return this builder
         */
        public Builder placeholder(String placeholder) { this.placeholder = placeholder; return this; }

        /**
         * Builds and validates the field.
         *
         * @return the validated immutable {@link TextInputField}
         */
        public TextInputField build() {
            return new TextInputField(this);
        }
    }
}
