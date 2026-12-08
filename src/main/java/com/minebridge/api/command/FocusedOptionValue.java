package com.minebridge.api.command;

import java.util.Objects;

/**
 * Type-safe immutable representation of the currently focused option value in an
 * {@link AutocompleteContext}.
 */
public sealed interface FocusedOptionValue permits
        FocusedOptionValue.StringFocusedValue,
        FocusedOptionValue.IntegerFocusedValue,
        FocusedOptionValue.NumberFocusedValue {

    /**
     * Returns the focused option name.
     *
     * @return the option name; never {@code null}
     */
    String name();

    /**
     * Returns the {@link CommandOptionType} of the focused option.
     *
     * @return the option type; never {@code null}
     */
    CommandOptionType type();

    /**
     * Focused value for {@link CommandOptionType#STRING} autocomplete options.
     *
     * @param name option name
     * @param value current user-entered string value
     */
    record StringFocusedValue(String name, String value) implements FocusedOptionValue {
        /** Validates option name and non-null string value. */
        public StringFocusedValue {
            name = CommandValidation.validateName(name, "option name");
            Objects.requireNonNull(value, "value must not be null");
        }

        @Override
        public CommandOptionType type() {
            return CommandOptionType.STRING;
        }
    }

    /**
     * Focused value for {@link CommandOptionType#INTEGER} autocomplete options.
     *
     * @param name option name
     * @param value current user-entered 53-bit safe integer value
     */
    record IntegerFocusedValue(String name, long value) implements FocusedOptionValue {
        /** Validates option name and 53-bit safe integer range. */
        public IntegerFocusedValue {
            name = CommandValidation.validateName(name, "option name");
            value = CommandValidation.validateSafeInteger(value, "focused integer value");
        }

        @Override
        public CommandOptionType type() {
            return CommandOptionType.INTEGER;
        }
    }

    /**
     * Focused value for {@link CommandOptionType#NUMBER} autocomplete options.
     *
     * @param name option name
     * @param value current user-entered finite floating-point value
     */
    record NumberFocusedValue(String name, double value) implements FocusedOptionValue {
        /** Validates option name and finite number value. */
        public NumberFocusedValue {
            name = CommandValidation.validateName(name, "option name");
            value = CommandValidation.validateFiniteNumber(value, "focused number value");
        }

        @Override
        public CommandOptionType type() {
            return CommandOptionType.NUMBER;
        }
    }
}
