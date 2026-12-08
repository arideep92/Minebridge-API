package com.minebridge.api.command;

import java.util.Map;

/**
 * Type-safe immutable choice value for a {@link CommandOption} of type
 * {@link CommandOptionType#STRING}, {@link CommandOptionType#INTEGER}, or
 * {@link CommandOptionType#NUMBER}.
 */
public sealed interface CommandChoice permits
        CommandChoice.StringChoice,
        CommandChoice.IntegerChoice,
        CommandChoice.NumberChoice {

    /**
     * Returns the user-facing display name of this choice (1–100 code points).
     *
     * @return the choice name; never {@code null}
     */
    String name();

    /**
     * Returns an immutable map of localized display names for this choice.
     *
     * @return an unmodifiable map of locale to localized name; never {@code null}
     */
    Map<DiscordLocale, String> nameLocalizations();

    /**
     * Returns the option type compatible with this choice.
     *
     * @return the matching {@link CommandOptionType}
     */
    CommandOptionType optionType();

    /**
     * Creates a {@link StringChoice} with no localizations.
     *
     * @param name the choice display name (1–100 code points)
     * @param value the string value (1–100 code points)
     * @return the constructed {@link StringChoice}
     */
    static StringChoice ofString(String name, String value) {
        return new StringChoice(name, value, Map.of());
    }

    /**
     * Creates a {@link StringChoice} with localized display names.
     *
     * @param name the choice display name (1–100 code points)
     * @param value the string value (1–100 code points)
     * @param nameLocalizations localized display names
     * @return the constructed {@link StringChoice}
     */
    static StringChoice ofString(String name, String value, Map<DiscordLocale, String> nameLocalizations) {
        return new StringChoice(name, value, nameLocalizations);
    }

    /**
     * Creates an {@link IntegerChoice} with no localizations.
     *
     * @param name the choice display name (1–100 code points)
     * @param value the 53-bit safe integer value
     * @return the constructed {@link IntegerChoice}
     */
    static IntegerChoice ofInteger(String name, long value) {
        return new IntegerChoice(name, value, Map.of());
    }

    /**
     * Creates an {@link IntegerChoice} with localized display names.
     *
     * @param name the choice display name (1–100 code points)
     * @param value the 53-bit safe integer value
     * @param nameLocalizations localized display names
     * @return the constructed {@link IntegerChoice}
     */
    static IntegerChoice ofInteger(String name, long value, Map<DiscordLocale, String> nameLocalizations) {
        return new IntegerChoice(name, value, nameLocalizations);
    }

    /**
     * Creates a {@link NumberChoice} with no localizations.
     *
     * @param name the choice display name (1–100 code points)
     * @param value the finite floating-point value
     * @return the constructed {@link NumberChoice}
     */
    static NumberChoice ofNumber(String name, double value) {
        return new NumberChoice(name, value, Map.of());
    }

    /**
     * Creates a {@link NumberChoice} with localized display names.
     *
     * @param name the choice display name (1–100 code points)
     * @param value the finite floating-point value
     * @param nameLocalizations localized display names
     * @return the constructed {@link NumberChoice}
     */
    static NumberChoice ofNumber(String name, double value, Map<DiscordLocale, String> nameLocalizations) {
        return new NumberChoice(name, value, nameLocalizations);
    }

    /**
     * Choice for {@link CommandOptionType#STRING} options.
     *
     * @param name user-facing display name (1–100 code points)
     * @param value string payload value (1–100 code points)
     * @param nameLocalizations localized display names keyed by {@link DiscordLocale}
     */
    record StringChoice(
            String name,
            String value,
            Map<DiscordLocale, String> nameLocalizations) implements CommandChoice {

        /**
         * Validates choice name, string value, and localization map.
         */
        public StringChoice {
            name = CommandValidation.validateChoiceName(name);
            value = CommandValidation.validateStringChoiceValue(value);
            nameLocalizations = CommandValidation.copyChoiceNameLocalizations(nameLocalizations);
        }

        /**
         * Creates a {@link StringChoice} without localizations.
         *
         * @param name user-facing display name (1–100 code points)
         * @param value string payload value (1–100 code points)
         */
        public StringChoice(String name, String value) {
            this(name, value, Map.of());
        }

        @Override
        public CommandOptionType optionType() {
            return CommandOptionType.STRING;
        }
    }

    /**
     * Choice for {@link CommandOptionType#INTEGER} options.
     *
     * @param name user-facing display name (1–100 code points)
     * @param value 53-bit safe integer value
     * @param nameLocalizations localized display names keyed by {@link DiscordLocale}
     */
    record IntegerChoice(
            String name,
            long value,
            Map<DiscordLocale, String> nameLocalizations) implements CommandChoice {

        /**
         * Validates choice name, 53-bit integer range, and localization map.
         */
        public IntegerChoice {
            name = CommandValidation.validateChoiceName(name);
            value = CommandValidation.validateSafeInteger(value, "choice value");
            nameLocalizations = CommandValidation.copyChoiceNameLocalizations(nameLocalizations);
        }

        /**
         * Creates an {@link IntegerChoice} without localizations.
         *
         * @param name user-facing display name (1–100 code points)
         * @param value 53-bit safe integer value
         */
        public IntegerChoice(String name, long value) {
            this(name, value, Map.of());
        }

        @Override
        public CommandOptionType optionType() {
            return CommandOptionType.INTEGER;
        }
    }

    /**
     * Choice for {@link CommandOptionType#NUMBER} options.
     *
     * @param name user-facing display name (1–100 code points)
     * @param value finite floating-point value
     * @param nameLocalizations localized display names keyed by {@link DiscordLocale}
     */
    record NumberChoice(
            String name,
            double value,
            Map<DiscordLocale, String> nameLocalizations) implements CommandChoice {

        /**
         * Validates choice name, finite number value, and localization map.
         */
        public NumberChoice {
            name = CommandValidation.validateChoiceName(name);
            value = CommandValidation.validateFiniteNumber(value, "choice value");
            nameLocalizations = CommandValidation.copyChoiceNameLocalizations(nameLocalizations);
        }

        /**
         * Creates a {@link NumberChoice} without localizations.
         *
         * @param name user-facing display name (1–100 code points)
         * @param value finite floating-point value
         */
        public NumberChoice(String name, double value) {
            this(name, value, Map.of());
        }

        @Override
        public CommandOptionType optionType() {
            return CommandOptionType.NUMBER;
        }
    }
}
