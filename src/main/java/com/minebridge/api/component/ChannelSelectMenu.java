package com.minebridge.api.component;

import com.minebridge.api.command.DiscordChannelType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Immutable Discord channel select menu definition.
 */
public final class ChannelSelectMenu implements SelectMenuDefinition {

    private final String localId;
    private final String placeholder;
    private final int minValues;
    private final int maxValues;
    private final boolean disabled;
    private final Set<DiscordChannelType> channelTypes;
    private final List<Long> defaultChannelIds;

    private ChannelSelectMenu(Builder builder) {
        this.localId = ComponentValidation.validateLocalId(builder.localId, "select localId");
        this.placeholder = ComponentValidation.validateOptionalText(
                builder.placeholder, ComponentValidation.MAX_SELECT_PLACEHOLDER_LENGTH, "select placeholder");
        ComponentValidation.validateMinMax(
                builder.minValues, builder.maxValues,
                ComponentValidation.MAX_SELECT_VALUES, "minValues", "maxValues");
        this.minValues = builder.minValues;
        this.maxValues = builder.maxValues;
        this.disabled = builder.disabled;
        Set<DiscordChannelType> types = new LinkedHashSet<>();
        for (DiscordChannelType ct : builder.channelTypes) {
            types.add(Objects.requireNonNull(ct, "channelTypes must not contain null"));
        }
        this.channelTypes = Set.copyOf(types);
        List<Long> ids = new ArrayList<>();
        Set<Long> seenIds = new HashSet<>();
        for (Long id : builder.defaultChannelIds) {
            Objects.requireNonNull(id, "defaultChannelIds must not contain null");
            long validId = ComponentValidation.validatePositiveSnowflake(id, "defaultChannelId");
            if (!seenIds.add(validId)) {
                throw new IllegalArgumentException("Duplicate defaultChannelId: " + validId);
            }
            ids.add(validId);
        }
        if (ids.size() > this.maxValues) {
            throw new IllegalArgumentException(
                    "defaultChannelIds size (" + ids.size() + ") must not exceed maxValues (" + this.maxValues + ")");
        }
        this.defaultChannelIds = List.copyOf(ids);
    }

    /**
     * Creates a new {@link Builder} for {@link ChannelSelectMenu}.
     *
     * @return a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    @Override public ComponentType getType() { return ComponentType.CHANNEL_SELECT; }
    @Override public String getLocalId() { return localId; }
    @Override public Optional<String> getPlaceholder() { return Optional.ofNullable(placeholder); }
    @Override public int getMinValues() { return minValues; }
    @Override public int getMaxValues() { return maxValues; }
    @Override public boolean isDisabled() { return disabled; }

    /**
     * Returns allowed {@link DiscordChannelType} filters (empty = any).
     *
     * @return an unmodifiable set of channel types
     */
    public Set<DiscordChannelType> getChannelTypes() {
        return channelTypes;
    }

    /**
     * Returns pre-selected default channel snowflake IDs.
     *
     * @return an unmodifiable list of channel IDs
     */
    public List<Long> getDefaultChannelIds() {
        return defaultChannelIds;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ChannelSelectMenu that)) {
            return false;
        }
        return minValues == that.minValues
                && maxValues == that.maxValues
                && disabled == that.disabled
                && localId.equals(that.localId)
                && Objects.equals(placeholder, that.placeholder)
                && channelTypes.equals(that.channelTypes)
                && defaultChannelIds.equals(that.defaultChannelIds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(localId, placeholder, minValues, maxValues, disabled, channelTypes, defaultChannelIds);
    }

    /** Builder for {@link ChannelSelectMenu}. */
    public static final class Builder {
        private String localId;
        private String placeholder;
        private int minValues = 1;
        private int maxValues = 1;
        private boolean disabled;
        private Set<DiscordChannelType> channelTypes = new LinkedHashSet<>();
        private List<Long> defaultChannelIds = new ArrayList<>();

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
         * Sets the allowed channel types.
         *
         * @param channelTypes allowed {@link DiscordChannelType} filters
         * @return this builder
         */
        public Builder channelTypes(Collection<DiscordChannelType> channelTypes) {
            Objects.requireNonNull(channelTypes, "channelTypes must not be null");
            this.channelTypes = new LinkedHashSet<>(channelTypes);
            return this;
        }

        /**
         * Sets pre-selected default channel IDs.
         *
         * @param defaultChannelIds unique positive default channel IDs (max {@code maxValues})
         * @return this builder
         */
        public Builder defaultChannelIds(Collection<Long> defaultChannelIds) {
            Objects.requireNonNull(defaultChannelIds, "defaultChannelIds must not be null");
            this.defaultChannelIds = new ArrayList<>(defaultChannelIds);
            return this;
        }

        /**
         * Builds and validates the channel select menu.
         *
         * @return the validated immutable {@link ChannelSelectMenu}
         */
        public ChannelSelectMenu build() {
            return new ChannelSelectMenu(this);
        }
    }
}
