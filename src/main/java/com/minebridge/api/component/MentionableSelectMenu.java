package com.minebridge.api.component;

import com.minebridge.api.command.MentionableTargetType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Immutable Discord mentionable (user/role) select menu definition.
 */
public final class MentionableSelectMenu implements SelectMenuDefinition {

    /**
     * Immutable default selection target for a {@link MentionableSelectMenu}.
     *
     * @param id positive Discord user or role snowflake ID
     * @param targetType {@link MentionableTargetType#USER} or {@link MentionableTargetType#ROLE}
     */
    public record DefaultTarget(long id, MentionableTargetType targetType) {
        /** Validates positive ID and USER/ROLE target type. */
        public DefaultTarget {
            ComponentValidation.validatePositiveSnowflake(id, "default target id");
            Objects.requireNonNull(targetType, "targetType must not be null");
            if (targetType != MentionableTargetType.USER && targetType != MentionableTargetType.ROLE) {
                throw new IllegalArgumentException(
                        "Mentionable default targetType must be USER or ROLE, got " + targetType);
            }
        }
    }

    private final String localId;
    private final String placeholder;
    private final int minValues;
    private final int maxValues;
    private final boolean disabled;
    private final List<DefaultTarget> defaultTargets;

    private MentionableSelectMenu(Builder builder) {
        this.localId = ComponentValidation.validateLocalId(builder.localId, "select localId");
        this.placeholder = ComponentValidation.validateOptionalText(
                builder.placeholder, ComponentValidation.MAX_SELECT_PLACEHOLDER_LENGTH, "select placeholder");
        ComponentValidation.validateMinMax(
                builder.minValues, builder.maxValues,
                ComponentValidation.MAX_SELECT_VALUES, "minValues", "maxValues");
        this.minValues = builder.minValues;
        this.maxValues = builder.maxValues;
        this.disabled = builder.disabled;
        List<DefaultTarget> targets = new ArrayList<>();
        Set<Long> seenIds = new HashSet<>();
        for (DefaultTarget target : builder.defaultTargets) {
            Objects.requireNonNull(target, "defaultTargets must not contain null");
            if (!seenIds.add(target.id())) {
                throw new IllegalArgumentException("Duplicate default mentionable target id: " + target.id());
            }
            targets.add(target);
        }
        if (targets.size() > this.maxValues) {
            throw new IllegalArgumentException(
                    "defaultTargets size (" + targets.size() + ") must not exceed maxValues (" + this.maxValues + ")");
        }
        this.defaultTargets = List.copyOf(targets);
    }

    /**
     * Creates a new {@link Builder} for {@link MentionableSelectMenu}.
     *
     * @return a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    @Override public ComponentType getType() { return ComponentType.MENTIONABLE_SELECT; }
    @Override public String getLocalId() { return localId; }
    @Override public Optional<String> getPlaceholder() { return Optional.ofNullable(placeholder); }
    @Override public int getMinValues() { return minValues; }
    @Override public int getMaxValues() { return maxValues; }
    @Override public boolean isDisabled() { return disabled; }

    /**
     * Returns pre-selected default user/role targets.
     *
     * @return an unmodifiable list of {@link DefaultTarget}
     */
    public List<DefaultTarget> getDefaultTargets() {
        return defaultTargets;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof MentionableSelectMenu that)) {
            return false;
        }
        return minValues == that.minValues
                && maxValues == that.maxValues
                && disabled == that.disabled
                && localId.equals(that.localId)
                && Objects.equals(placeholder, that.placeholder)
                && defaultTargets.equals(that.defaultTargets);
    }

    @Override
    public int hashCode() {
        return Objects.hash(localId, placeholder, minValues, maxValues, disabled, defaultTargets);
    }

    /** Builder for {@link MentionableSelectMenu}. */
    public static final class Builder {
        private String localId;
        private String placeholder;
        private int minValues = 1;
        private int maxValues = 1;
        private boolean disabled;
        private List<DefaultTarget> defaultTargets = new ArrayList<>();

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
         * Sets pre-selected default targets.
         *
         * @param defaultTargets unique pre-selected user/role targets (max {@code maxValues})
         * @return this builder
         */
        public Builder defaultTargets(Collection<DefaultTarget> defaultTargets) {
            Objects.requireNonNull(defaultTargets, "defaultTargets must not be null");
            this.defaultTargets = new ArrayList<>(defaultTargets);
            return this;
        }

        /**
         * Builds and validates the mentionable select menu.
         *
         * @return the validated immutable {@link MentionableSelectMenu}
         */
        public MentionableSelectMenu build() {
            return new MentionableSelectMenu(this);
        }
    }
}
