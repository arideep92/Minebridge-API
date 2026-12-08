package com.minebridge.api.component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Immutable Discord role select menu definition.
 */
public final class RoleSelectMenu implements SelectMenuDefinition {

    private final String localId;
    private final String placeholder;
    private final int minValues;
    private final int maxValues;
    private final boolean disabled;
    private final List<Long> defaultRoleIds;

    private RoleSelectMenu(Builder builder) {
        this.localId = ComponentValidation.validateLocalId(builder.localId, "select localId");
        this.placeholder = ComponentValidation.validateOptionalText(
                builder.placeholder, ComponentValidation.MAX_SELECT_PLACEHOLDER_LENGTH, "select placeholder");
        ComponentValidation.validateMinMax(
                builder.minValues, builder.maxValues,
                ComponentValidation.MAX_SELECT_VALUES, "minValues", "maxValues");
        this.minValues = builder.minValues;
        this.maxValues = builder.maxValues;
        this.disabled = builder.disabled;
        List<Long> ids = new ArrayList<>();
        Set<Long> seenIds = new HashSet<>();
        for (Long id : builder.defaultRoleIds) {
            Objects.requireNonNull(id, "defaultRoleIds must not contain null");
            long validId = ComponentValidation.validatePositiveSnowflake(id, "defaultRoleId");
            if (!seenIds.add(validId)) {
                throw new IllegalArgumentException("Duplicate defaultRoleId: " + validId);
            }
            ids.add(validId);
        }
        if (ids.size() > this.maxValues) {
            throw new IllegalArgumentException(
                    "defaultRoleIds size (" + ids.size() + ") must not exceed maxValues (" + this.maxValues + ")");
        }
        this.defaultRoleIds = List.copyOf(ids);
    }

    /**
     * Creates a new {@link Builder} for {@link RoleSelectMenu}.
     *
     * @return a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    @Override public ComponentType getType() { return ComponentType.ROLE_SELECT; }
    @Override public String getLocalId() { return localId; }
    @Override public Optional<String> getPlaceholder() { return Optional.ofNullable(placeholder); }
    @Override public int getMinValues() { return minValues; }
    @Override public int getMaxValues() { return maxValues; }
    @Override public boolean isDisabled() { return disabled; }

    /**
     * Returns pre-selected default role snowflake IDs.
     *
     * @return an unmodifiable list of role IDs
     */
    public List<Long> getDefaultRoleIds() {
        return defaultRoleIds;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof RoleSelectMenu that)) {
            return false;
        }
        return minValues == that.minValues
                && maxValues == that.maxValues
                && disabled == that.disabled
                && localId.equals(that.localId)
                && Objects.equals(placeholder, that.placeholder)
                && defaultRoleIds.equals(that.defaultRoleIds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(localId, placeholder, minValues, maxValues, disabled, defaultRoleIds);
    }

    /** Builder for {@link RoleSelectMenu}. */
    public static final class Builder {
        private String localId;
        private String placeholder;
        private int minValues = 1;
        private int maxValues = 1;
        private boolean disabled;
        private List<Long> defaultRoleIds = new ArrayList<>();

        private Builder() {
        }

        /**
         * Sets the extension-local component ID.
         *
         * @param localId extension-local component ID (1–95 chars)
         * @return this builder
         */
        public Builder localId(String localId) { this.localId = localId; return this; }
        /**
         * Sets the optional placeholder text.
         *
         * @param placeholder optional placeholder text (max 150 chars)
         * @return this builder
         */
        public Builder placeholder(String placeholder) { this.placeholder = placeholder; return this; }
        /**
         * Sets the minimum selection count.
         *
         * @param minValues minimum selections (0–25)
         * @return this builder
         */
        public Builder minValues(int minValues) { this.minValues = minValues; return this; }
        /**
         * Sets the maximum selection count.
         *
         * @param maxValues maximum selections (1–25)
         * @return this builder
         */
        public Builder maxValues(int maxValues) { this.maxValues = maxValues; return this; }
        /**
         * Sets whether the menu is disabled.
         *
         * @param disabled whether the menu is disabled
         * @return this builder
         */
        public Builder disabled(boolean disabled) { this.disabled = disabled; return this; }

        /**
         * Sets pre-selected default role IDs.
         *
         * @param defaultRoleIds unique positive default role IDs (max {@code maxValues})
         * @return this builder
         */
        public Builder defaultRoleIds(Collection<Long> defaultRoleIds) {
            Objects.requireNonNull(defaultRoleIds, "defaultRoleIds must not be null");
            this.defaultRoleIds = new ArrayList<>(defaultRoleIds);
            return this;
        }

        /**
         * Builds and validates the role select menu.
         *
         * @return the validated immutable {@link RoleSelectMenu}
         */
        public RoleSelectMenu build() {
            return new RoleSelectMenu(this);
        }
    }
}
