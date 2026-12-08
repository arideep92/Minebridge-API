package com.minebridge.api.command;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Package-private validation utilities enforcing Discord application-command constraints
 * using Unicode code-point-aware length checks.
 */
final class CommandValidation {

    static final int MAX_NAME_LENGTH = 32;
    static final int MAX_DESCRIPTION_LENGTH = 100;
    static final int MAX_CHOICE_NAME_LENGTH = 100;
    static final int MAX_STRING_CHOICE_VALUE_LENGTH = 100;
    static final int MAX_COMMAND_CHARACTER_BUDGET = 8000;
    static final int MAX_OPTIONS = 25;
    static final int MAX_SUBCOMMANDS = 25;
    static final int MAX_CHOICES = 25;
    static final int MAX_STRING_OPTION_LENGTH = 6000;
    static final int MAX_ATTACHMENT_FILE_TYPES = 10;

    static final long MIN_SAFE_INTEGER = -9_007_199_254_740_991L;
    static final long MAX_SAFE_INTEGER = 9_007_199_254_740_991L;

    private static final Pattern DISCORD_NAME_PATTERN = Pattern.compile(
            "^[-_\\u02BC\\p{L}\\p{N}\\p{sc=Deva}\\p{sc=Thai}]{1,32}$",
            Pattern.UNICODE_CHARACTER_CLASS);

    private CommandValidation() {
    }

    static long validateSnowflakeId(long id, String fieldName) {
        if (id <= 0L) {
            throw new IllegalArgumentException(
                    fieldName + " must be positive, got " + id);
        }
        return id;
    }

    static int codePointLength(String value) {
        return value.codePointCount(0, value.length());
    }

    static String validateName(String name, String fieldName) {
        Objects.requireNonNull(name, fieldName + " must not be null");
        int cpLen = codePointLength(name);
        if (cpLen < 1 || cpLen > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    fieldName + " must be between 1 and " + MAX_NAME_LENGTH
                            + " Unicode code points, got " + cpLen);
        }
        if (!DISCORD_NAME_PATTERN.matcher(name).matches()) {
            throw new IllegalArgumentException(
                    fieldName + " '" + name + "' contains characters disallowed by Discord");
        }
        if (!name.equals(name.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException(
                    fieldName + " '" + name + "' must be lowercase");
        }
        return name;
    }

    static String validateDescription(String description, String fieldName) {
        Objects.requireNonNull(description, fieldName + " must not be null");
        if (description.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        int cpLen = codePointLength(description);
        if (cpLen < 1 || cpLen > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException(
                    fieldName + " must be between 1 and " + MAX_DESCRIPTION_LENGTH
                            + " Unicode code points, got " + cpLen);
        }
        return description;
    }

    static String validateChoiceName(String name) {
        Objects.requireNonNull(name, "choice name must not be null");
        if (name.trim().isEmpty()) {
            throw new IllegalArgumentException("choice name must not be blank");
        }
        int cpLen = codePointLength(name);
        if (cpLen < 1 || cpLen > MAX_CHOICE_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    "choice name must be between 1 and " + MAX_CHOICE_NAME_LENGTH
                            + " Unicode code points, got " + cpLen);
        }
        return name;
    }

    static String validateStringChoiceValue(String value) {
        Objects.requireNonNull(value, "choice value must not be null");
        int cpLen = codePointLength(value);
        if (cpLen < 1 || cpLen > MAX_STRING_CHOICE_VALUE_LENGTH) {
            throw new IllegalArgumentException(
                    "string choice value must be between 1 and " + MAX_STRING_CHOICE_VALUE_LENGTH
                            + " Unicode code points, got " + cpLen);
        }
        return value;
    }

    static long validateSafeInteger(long value, String fieldName) {
        if (value < MIN_SAFE_INTEGER || value > MAX_SAFE_INTEGER) {
            throw new IllegalArgumentException(
                    fieldName + " (" + value + ") must be within Discord's safe integer range ["
                            + MIN_SAFE_INTEGER + ", " + MAX_SAFE_INTEGER + "]");
        }
        return value;
    }

    static double validateFiniteNumber(double value, String fieldName) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(
                    fieldName + " must be a finite number, got " + value);
        }
        return value;
    }

    static Map<DiscordLocale, String> copyNameLocalizations(Map<DiscordLocale, String> source) {
        Objects.requireNonNull(source, "nameLocalizations must not be null");
        if (source.isEmpty()) {
            return Map.of();
        }
        Map<DiscordLocale, String> copy = new EnumMap<>(DiscordLocale.class);
        for (Map.Entry<DiscordLocale, String> entry : source.entrySet()) {
            DiscordLocale locale = Objects.requireNonNull(entry.getKey(), "locale key must not be null");
            String localized = validateName(entry.getValue(), "nameLocalizations[" + locale.getTag() + "]");
            copy.put(locale, localized);
        }
        return Collections.unmodifiableMap(copy);
    }

    static Map<DiscordLocale, String> copyDescriptionLocalizations(Map<DiscordLocale, String> source) {
        Objects.requireNonNull(source, "descriptionLocalizations must not be null");
        if (source.isEmpty()) {
            return Map.of();
        }
        Map<DiscordLocale, String> copy = new EnumMap<>(DiscordLocale.class);
        for (Map.Entry<DiscordLocale, String> entry : source.entrySet()) {
            DiscordLocale locale = Objects.requireNonNull(entry.getKey(), "locale key must not be null");
            String localized = validateDescription(
                    entry.getValue(), "descriptionLocalizations[" + locale.getTag() + "]");
            copy.put(locale, localized);
        }
        return Collections.unmodifiableMap(copy);
    }

    static Map<DiscordLocale, String> copyChoiceNameLocalizations(Map<DiscordLocale, String> source) {
        Objects.requireNonNull(source, "nameLocalizations must not be null");
        if (source.isEmpty()) {
            return Map.of();
        }
        Map<DiscordLocale, String> copy = new EnumMap<>(DiscordLocale.class);
        for (Map.Entry<DiscordLocale, String> entry : source.entrySet()) {
            DiscordLocale locale = Objects.requireNonNull(entry.getKey(), "locale key must not be null");
            String localized = validateChoiceName(entry.getValue());
            copy.put(locale, localized);
        }
        return Collections.unmodifiableMap(copy);
    }

    static int fieldBudget(String defaultValue, Map<DiscordLocale, String> localizations) {
        int longestLocalized = 0;
        for (String localized : localizations.values()) {
            longestLocalized = Math.max(longestLocalized, codePointLength(localized));
        }
        return codePointLength(defaultValue) + longestLocalized;
    }
}
