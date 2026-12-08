package com.minebridge.api.component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * Immutable layout row containing either 1–5 {@link ButtonDefinition} instances OR exactly
 * one {@link SelectMenuDefinition}. Mixed button and select-menu rows are forbidden.
 */
public final class ActionRow {

    private final List<MessageComponent> components;

    private ActionRow(List<MessageComponent> components) {
        Objects.requireNonNull(components, "components must not be null");
        if (components.isEmpty()) {
            throw new IllegalArgumentException("ActionRow must contain at least one component");
        }
        boolean hasButton = false;
        boolean hasSelect = false;
        List<MessageComponent> copy = new ArrayList<>(components.size());
        for (MessageComponent component : components) {
            Objects.requireNonNull(component, "ActionRow must not contain null components");
            if (component instanceof ButtonDefinition) {
                hasButton = true;
            } else if (component instanceof SelectMenuDefinition) {
                hasSelect = true;
            } else {
                throw new IllegalArgumentException(
                        "Unsupported component type in ActionRow: " + component.getClass().getName());
            }
            copy.add(component);
        }
        if (hasButton && hasSelect) {
            throw new IllegalArgumentException("ActionRow cannot mix buttons and select menus");
        }
        if (hasButton && copy.size() > ComponentValidation.MAX_BUTTONS_PER_ROW) {
            throw new IllegalArgumentException(
                    "ActionRow can contain at most " + ComponentValidation.MAX_BUTTONS_PER_ROW
                            + " buttons, got " + copy.size());
        }
        if (hasSelect && copy.size() != 1) {
            throw new IllegalArgumentException(
                    "ActionRow with a select menu must contain exactly 1 component, got " + copy.size());
        }
        this.components = List.copyOf(copy);
    }

    /**
     * Creates an {@link ActionRow} containing 1–5 buttons.
     *
     * @param buttons 1–5 {@link ButtonDefinition} entries
     * @return the constructed {@link ActionRow}
     */
    public static ActionRow of(ButtonDefinition... buttons) {
        Objects.requireNonNull(buttons, "buttons must not be null");
        return new ActionRow(Arrays.asList(buttons));
    }

    /**
     * Creates an {@link ActionRow} containing 1–5 buttons.
     *
     * @param buttons collection of 1–5 {@link ButtonDefinition} entries
     * @return the constructed {@link ActionRow}
     */
    public static ActionRow ofButtons(Collection<ButtonDefinition> buttons) {
        Objects.requireNonNull(buttons, "buttons must not be null");
        return new ActionRow(new ArrayList<>(buttons));
    }

    /**
     * Creates an {@link ActionRow} containing a single select menu.
     *
     * @param selectMenu the {@link SelectMenuDefinition} to place in this row
     * @return the constructed {@link ActionRow}
     */
    public static ActionRow of(SelectMenuDefinition selectMenu) {
        Objects.requireNonNull(selectMenu, "selectMenu must not be null");
        return new ActionRow(List.of(selectMenu));
    }

    /**
     * Creates an {@link ActionRow} from a collection of components.
     *
     * @param components 1–5 buttons or exactly 1 select menu
     * @return the constructed {@link ActionRow}
     */
    public static ActionRow of(Collection<? extends MessageComponent> components) {
        Objects.requireNonNull(components, "components must not be null");
        return new ActionRow(new ArrayList<>(components));
    }

    /**
     * Returns an unmodifiable list of components in this row.
     *
     * @return an unmodifiable {@link List} of {@link MessageComponent}; never {@code null}
     */
    public List<MessageComponent> getComponents() {
        return components;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ActionRow that)) {
            return false;
        }
        return components.equals(that.components);
    }

    @Override
    public int hashCode() {
        return components.hashCode();
    }
}
