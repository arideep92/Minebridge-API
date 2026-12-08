package com.minebridge.api.component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable Discord modal dialog definition containing 1–5 ordered {@link TextInputField}s.
 */
public final class ModalDefinition {

    private final String localId;
    private final String title;
    private final List<TextInputField> fields;

    private ModalDefinition(Builder builder) {
        this.localId = ComponentValidation.validateLocalId(builder.localId, "modal localId");
        this.title = ComponentValidation.validateRequiredText(
                builder.title, ComponentValidation.MAX_MODAL_TITLE_LENGTH, "modal title");
        Objects.requireNonNull(builder.fields, "fields must not be null");
        if (builder.fields.isEmpty() || builder.fields.size() > ComponentValidation.MAX_MODAL_FIELDS) {
            throw new IllegalArgumentException(
                    "ModalDefinition must contain between 1 and "
                            + ComponentValidation.MAX_MODAL_FIELDS + " fields, got " + builder.fields.size());
        }
        Set<String> seenIds = new HashSet<>();
        List<TextInputField> copy = new ArrayList<>(builder.fields.size());
        for (TextInputField field : builder.fields) {
            Objects.requireNonNull(field, "fields must not contain null");
            if (!seenIds.add(field.getLocalId())) {
                throw new IllegalArgumentException(
                        "Duplicate modal field localId '" + field.getLocalId() + "'");
            }
            copy.add(field);
        }
        this.fields = List.copyOf(copy);
    }

    /**
     * Creates a new {@link Builder} for {@link ModalDefinition}.
     *
     * @return a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns the extension-local modal ID.
     *
     * @return the modal local ID
     */
    public String getLocalId() {
        return localId;
    }

    /**
     * Returns the modal title.
     *
     * @return the modal title (1–45 chars)
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns an unmodifiable ordered list of text input fields.
     *
     * @return 1–5 ordered {@link TextInputField} entries
     */
    public List<TextInputField> getFields() {
        return fields;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ModalDefinition that)) {
            return false;
        }
        return localId.equals(that.localId)
                && title.equals(that.title)
                && fields.equals(that.fields);
    }

    @Override
    public int hashCode() {
        return Objects.hash(localId, title, fields);
    }

    /** Builder for {@link ModalDefinition}. */
    public static final class Builder {
        private String localId;
        private String title;
        private List<TextInputField> fields = new ArrayList<>();

        private Builder() {
        }

        /**
         * Sets the extension-local modal ID.
         *
         * @param localId extension-local modal ID (1–95 characters)
         * @return this builder
         */
        public Builder localId(String localId) {
            this.localId = localId;
            return this;
        }

        /**
         * Sets the modal title.
         *
         * @param title modal title (1–45 characters)
         * @return this builder
         */
        public Builder title(String title) {
            this.title = title;
            return this;
        }

        /**
         * Replaces the modal's ordered text input fields.
         *
         * @param fields 1–5 {@link TextInputField} entries
         * @return this builder
         */
        public Builder fields(Collection<TextInputField> fields) {
            Objects.requireNonNull(fields, "fields must not be null");
            this.fields = new ArrayList<>(fields);
            return this;
        }

        /**
         * Appends a single {@link TextInputField} to this modal.
         *
         * @param field the field to add
         * @return this builder
         */
        public Builder addField(TextInputField field) {
            Objects.requireNonNull(field, "field must not be null");
            this.fields.add(field);
            return this;
        }

        /**
         * Validates all fields and builds an immutable {@link ModalDefinition}.
         *
         * @return the constructed {@link ModalDefinition}
         */
        public ModalDefinition build() {
            return new ModalDefinition(this);
        }
    }
}
