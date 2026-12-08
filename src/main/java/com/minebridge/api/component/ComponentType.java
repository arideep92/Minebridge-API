package com.minebridge.api.component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Forward-compatible value object representing a Discord message component type.
 *
 * <p>Known Discord component types are exposed as constants. Unknown or future numeric
 * component type IDs can be represented via {@link #of(int)}.
 */
public final class ComponentType {

    private static final Map<Integer, ComponentType> KNOWN_BY_ID = new HashMap<>();

    /** Button component ({@code 2}). */
    public static final ComponentType BUTTON = register(2, "BUTTON");
    /** String select menu component ({@code 3}). */
    public static final ComponentType STRING_SELECT = register(3, "STRING_SELECT");
    /** Modal text input component ({@code 4}). */
    public static final ComponentType TEXT_INPUT = register(4, "TEXT_INPUT");
    /** User select menu component ({@code 5}). */
    public static final ComponentType USER_SELECT = register(5, "USER_SELECT");
    /** Role select menu component ({@code 6}). */
    public static final ComponentType ROLE_SELECT = register(6, "ROLE_SELECT");
    /** Mentionable (user/role) select menu component ({@code 7}). */
    public static final ComponentType MENTIONABLE_SELECT = register(7, "MENTIONABLE_SELECT");
    /** Channel select menu component ({@code 8}). */
    public static final ComponentType CHANNEL_SELECT = register(8, "CHANNEL_SELECT");

    private static final Map<Integer, ComponentType> KNOWN_VIEW =
            Collections.unmodifiableMap(new HashMap<>(KNOWN_BY_ID));

    private final int id;
    private final String name;

    private ComponentType(int id, String name) {
        this.id = id;
        this.name = name;
    }

    private static ComponentType register(int id, String name) {
        ComponentType type = new ComponentType(id, name);
        KNOWN_BY_ID.put(id, type);
        return type;
    }

    /**
     * Returns the {@link ComponentType} for the given Discord numeric component type ID.
     *
     * @param id Discord's numeric component type ID
     * @return the corresponding {@link ComponentType}; never {@code null}
     */
    public static ComponentType of(int id) {
        ComponentType known = KNOWN_VIEW.get(id);
        return known != null ? known : new ComponentType(id, null);
    }

    /**
     * Returns Discord's numeric component type ID.
     *
     * @return the numeric component type ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the symbolic name for known component types, or {@link Optional#empty()} for
     * unknown/future IDs.
     *
     * @return an {@link Optional} containing the symbolic name
     */
    public Optional<String> getName() {
        return Optional.ofNullable(name);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ComponentType that)) {
            return false;
        }
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return name != null
                ? "ComponentType[" + name + "(" + id + ")]"
                : "ComponentType[" + id + "]";
    }
}
