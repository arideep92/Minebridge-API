package com.minebridge.api.component;

import java.util.Objects;

/**
 * Package-private validation helpers for Discord interactive component and modal constraints.
 */
final class ComponentValidation {

    static final int MAX_LOCAL_ID_LENGTH = 95;
    static final int MAX_ACTION_ROWS = 5;
    static final int MAX_BUTTONS_PER_ROW = 5;
    static final int MAX_BUTTON_LABEL_LENGTH = 80;
    static final int MAX_BUTTON_URL_LENGTH = 512;
    static final int MAX_SELECT_PLACEHOLDER_LENGTH = 150;
    static final int MAX_SELECT_VALUES = 25;
    static final int MAX_STRING_SELECT_OPTIONS = 25;
    static final int MAX_OPTION_LABEL_LENGTH = 100;
    static final int MAX_OPTION_VALUE_LENGTH = 100;
    static final int MAX_OPTION_DESCRIPTION_LENGTH = 100;
    static final int MAX_MODAL_TITLE_LENGTH = 45;
    static final int MAX_MODAL_FIELDS = 5;
    static final int MAX_TEXT_INPUT_LABEL_LENGTH = 45;
    static final int MAX_TEXT_INPUT_LENGTH = 4000;
    static final int MAX_TEXT_INPUT_PLACEHOLDER_LENGTH = 100;

    private ComponentValidation() {
    }

    /**
     * Validates an extension-local component, modal, route, or field identifier.
     *
     * <p>Uses UTF-16 {@link String#length()} matching Discord's 100-character {@code custom_id}
     * limit minus the Core {@code mb:<extensionId>:} namespace overhead (minimum 5 characters).
     * Rejects {@code null}, blank strings, leading/trailing whitespace, ISO control characters,
     * and the reserved {@code mb:} namespace prefix.
     */
    static String validateLocalId(String localId, String fieldName) {
        Objects.requireNonNull(localId, fieldName + " must not be null");
        if (localId.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        if (!localId.equals(localId.trim())) {
            throw new IllegalArgumentException(fieldName + " must not have leading or trailing whitespace");
        }
        if (localId.startsWith("mb:")) {
            throw new IllegalArgumentException(
                    fieldName + " must not start with reserved Core namespace prefix 'mb:'");
        }
        for (int i = 0; i < localId.length(); ) {
            int cp = localId.codePointAt(i);
            if (Character.isISOControl(cp)) {
                throw new IllegalArgumentException(fieldName + " must not contain control characters");
            }
            i += Character.charCount(cp);
        }
        if (localId.length() > MAX_LOCAL_ID_LENGTH) {
            throw new IllegalArgumentException(
                    fieldName + " length must not exceed " + MAX_LOCAL_ID_LENGTH
                            + " characters, got " + localId.length());
        }
        return localId;
    }

    static String validateRequiredText(String value, int maxLength, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        if (value.length() > maxLength) {
            throw new IllegalArgumentException(
                    fieldName + " length must not exceed " + maxLength
                            + " characters, got " + value.length());
        }
        return value;
    }

    static String validateOptionalText(String value, int maxLength, String fieldName) {
        if (value == null) {
            return null;
        }
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank when provided");
        }
        if (value.length() > maxLength) {
            throw new IllegalArgumentException(
                    fieldName + " length must not exceed " + maxLength
                            + " characters, got " + value.length());
        }
        return value;
    }

    static long validatePositiveSnowflake(long id, String fieldName) {
        if (id <= 0L) {
            throw new IllegalArgumentException(fieldName + " must be positive, got " + id);
        }
        return id;
    }

    static void validateMinMax(int min, int max, int upperBound, String minName, String maxName) {
        if (min < 0 || min > upperBound) {
            throw new IllegalArgumentException(minName + " must be between 0 and " + upperBound + ", got " + min);
        }
        if (max < 1 || max > upperBound) {
            throw new IllegalArgumentException(maxName + " must be between 1 and " + upperBound + ", got " + max);
        }
        if (min > max) {
            throw new IllegalArgumentException(minName + " (" + min + ") must not exceed " + maxName + " (" + max + ")");
        }
    }
}
