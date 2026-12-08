package com.minebridge.api.component;

import java.util.Objects;
import java.util.Optional;

/**
 * Immutable Discord button component definition.
 *
 * <p>Interactive buttons ({@link ButtonStyle#PRIMARY}, {@link ButtonStyle#SECONDARY},
 * {@link ButtonStyle#SUCCESS}, {@link ButtonStyle#DANGER}) require an extension-local ID
 * and forbid a URL. {@link ButtonStyle#LINK} buttons require a URL and forbid a local ID.
 */
public final class ButtonDefinition implements MessageComponent {

    private final ButtonStyle style;
    private final String localId;
    private final String url;
    private final String label;
    private final DiscordEmoji emoji;
    private final boolean disabled;

    private ButtonDefinition(Builder builder) {
        this.style = Objects.requireNonNull(builder.style, "style must not be null");
        if (this.style == ButtonStyle.LINK) {
            if (builder.localId != null) {
                throw new IllegalArgumentException("LINK buttons must not have a localId");
            }
            this.localId = null;
            this.url = ComponentValidation.validateRequiredText(
                    builder.url, ComponentValidation.MAX_BUTTON_URL_LENGTH, "button url");
        } else {
            if (builder.url != null) {
                throw new IllegalArgumentException("Interactive buttons must not have a url");
            }
            this.localId = ComponentValidation.validateLocalId(builder.localId, "button localId");
            this.url = null;
        }
        this.label = ComponentValidation.validateOptionalText(
                builder.label, ComponentValidation.MAX_BUTTON_LABEL_LENGTH, "button label");
        this.emoji = builder.emoji;
        if (this.label == null && this.emoji == null) {
            throw new IllegalArgumentException("Button must have at least a label or an emoji");
        }
        this.disabled = builder.disabled;
    }

    /**
     * Creates a {@link ButtonStyle#PRIMARY} button with a text label.
     *
     * @param localId extension-local component ID (1–95 characters)
     * @param label button text label (1–80 characters)
     * @return the constructed {@link ButtonDefinition}
     */
    public static ButtonDefinition primary(String localId, String label) {
        return builder().style(ButtonStyle.PRIMARY).localId(localId).label(label).build();
    }

    /**
     * Creates a {@link ButtonStyle#SECONDARY} button with a text label.
     *
     * @param localId extension-local component ID (1–95 characters)
     * @param label button text label (1–80 characters)
     * @return the constructed {@link ButtonDefinition}
     */
    public static ButtonDefinition secondary(String localId, String label) {
        return builder().style(ButtonStyle.SECONDARY).localId(localId).label(label).build();
    }

    /**
     * Creates a {@link ButtonStyle#SUCCESS} button with a text label.
     *
     * @param localId extension-local component ID (1–95 characters)
     * @param label button text label (1–80 characters)
     * @return the constructed {@link ButtonDefinition}
     */
    public static ButtonDefinition success(String localId, String label) {
        return builder().style(ButtonStyle.SUCCESS).localId(localId).label(label).build();
    }

    /**
     * Creates a {@link ButtonStyle#DANGER} button with a text label.
     *
     * @param localId extension-local component ID (1–95 characters)
     * @param label button text label (1–80 characters)
     * @return the constructed {@link ButtonDefinition}
     */
    public static ButtonDefinition danger(String localId, String label) {
        return builder().style(ButtonStyle.DANGER).localId(localId).label(label).build();
    }

    /**
     * Creates a {@link ButtonStyle#LINK} button with a target URL and text label.
     *
     * @param url target URL (1–512 characters)
     * @param label button text label (1–80 characters)
     * @return the constructed {@link ButtonDefinition}
     */
    public static ButtonDefinition link(String url, String label) {
        return builder().style(ButtonStyle.LINK).url(url).label(label).build();
    }

    /**
     * Creates a new {@link Builder} for {@link ButtonDefinition}.
     *
     * @return a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    @Override
    public ComponentType getType() {
        return ComponentType.BUTTON;
    }

    /**
     * Returns the button style.
     *
     * @return the {@link ButtonStyle}; never {@code null}
     */
    public ButtonStyle getStyle() {
        return style;
    }

    /**
     * Returns the extension-local ID for interactive buttons, or empty for link buttons.
     *
     * @return an {@link Optional} containing the local ID
     */
    public Optional<String> getLocalId() {
        return Optional.ofNullable(localId);
    }

    /**
     * Returns the target URL for {@link ButtonStyle#LINK} buttons, or empty for interactive buttons.
     *
     * @return an {@link Optional} containing the URL
     */
    public Optional<String> getUrl() {
        return Optional.ofNullable(url);
    }

    /**
     * Returns the button text label, if present.
     *
     * @return an {@link Optional} containing the label
     */
    public Optional<String> getLabel() {
        return Optional.ofNullable(label);
    }

    /**
     * Returns the button emoji, if present.
     *
     * @return an {@link Optional} containing the {@link DiscordEmoji}
     */
    public Optional<DiscordEmoji> getEmoji() {
        return Optional.ofNullable(emoji);
    }

    /**
     * Returns whether the button is disabled.
     *
     * @return {@code true} if disabled
     */
    public boolean isDisabled() {
        return disabled;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ButtonDefinition that)) {
            return false;
        }
        return disabled == that.disabled
                && style == that.style
                && Objects.equals(localId, that.localId)
                && Objects.equals(url, that.url)
                && Objects.equals(label, that.label)
                && Objects.equals(emoji, that.emoji);
    }

    @Override
    public int hashCode() {
        return Objects.hash(style, localId, url, label, emoji, disabled);
    }

    /** Builder for {@link ButtonDefinition}. */
    public static final class Builder {
        private ButtonStyle style;
        private String localId;
        private String url;
        private String label;
        private DiscordEmoji emoji;
        private boolean disabled;

        private Builder() {
        }

        /**
         * Sets the button style.
         *
         * @param style the {@link ButtonStyle}
         * @return this builder
         */
        public Builder style(ButtonStyle style) {
            this.style = style;
            return this;
        }

        /**
         * Sets the extension-local ID (required for interactive styles, forbidden for {@link ButtonStyle#LINK}).
         *
         * @param localId extension-local component ID (1–95 characters)
         * @return this builder
         */
        public Builder localId(String localId) {
            this.localId = localId;
            return this;
        }

        /**
         * Sets the target URL (required for {@link ButtonStyle#LINK}, forbidden for interactive styles).
         *
         * @param url target URL (1–512 characters)
         * @return this builder
         */
        public Builder url(String url) {
            this.url = url;
            return this;
        }

        /**
         * Sets the optional button label (1–80 characters; required unless an emoji is set).
         *
         * @param label button text label, or {@code null} for emoji-only buttons
         * @return this builder
         */
        public Builder label(String label) {
            this.label = label;
            return this;
        }

        /**
         * Sets the optional button emoji.
         *
         * @param emoji the {@link DiscordEmoji}, or {@code null}
         * @return this builder
         */
        public Builder emoji(DiscordEmoji emoji) {
            this.emoji = emoji;
            return this;
        }

        /**
         * Sets whether the button is disabled.
         *
         * @param disabled {@code true} to disable the button
         * @return this builder
         */
        public Builder disabled(boolean disabled) {
            this.disabled = disabled;
            return this;
        }

        /**
         * Validates all fields and builds an immutable {@link ButtonDefinition}.
         *
         * @return the constructed {@link ButtonDefinition}
         */
        public ButtonDefinition build() {
            return new ButtonDefinition(this);
        }
    }
}
