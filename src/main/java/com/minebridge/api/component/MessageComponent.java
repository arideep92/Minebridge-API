package com.minebridge.api.component;

/**
 * Common superinterface for Discord message components placed inside an {@link ActionRow}.
 *
 * <p>Intentionally non-sealed so future Discord component types can be introduced without
 * breaking binary or source compatibility.
 */
public interface MessageComponent {

    /**
     * Returns the {@link ComponentType} of this component.
     *
     * @return the component type; never {@code null}
     */
    ComponentType getType();
}
