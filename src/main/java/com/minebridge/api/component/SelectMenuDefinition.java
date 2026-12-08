package com.minebridge.api.component;

import java.util.Optional;

/**
 * Common non-sealed contract for all Discord select menu components.
 */
public interface SelectMenuDefinition extends MessageComponent {

    /**
     * Returns the extension-local component ID for this select menu.
     *
     * @return the local ID; never {@code null}
     */
    String getLocalId();

    /**
     * Returns the optional placeholder text shown when nothing is selected.
     *
     * @return an {@link Optional} containing the placeholder text
     */
    Optional<String> getPlaceholder();

    /**
     * Returns the minimum number of selections required (0–25).
     *
     * @return minimum selection count
     */
    int getMinValues();

    /**
     * Returns the maximum number of selections allowed (1–25).
     *
     * @return maximum selection count
     */
    int getMaxValues();

    /**
     * Returns whether this select menu is disabled.
     *
     * @return {@code true} if disabled
     */
    boolean isDisabled();
}
