package com.minebridge.api.command;

import java.util.Objects;
import java.util.Optional;

/**
 * Immutable metadata snapshot of a Discord file attachment.
 *
 * @param id positive Discord attachment snowflake ID
 * @param fileName non-blank attachment file name
 * @param url non-blank attachment URL
 * @param sizeBytes non-negative attachment size in bytes
 * @param contentType optional MIME content type
 */
public record DiscordAttachment(
        long id,
        String fileName,
        String url,
        long sizeBytes,
        Optional<String> contentType) {

    /**
     * Validates attachment metadata fields.
     */
    public DiscordAttachment {
        CommandValidation.validateSnowflakeId(id, "attachment id");
        Objects.requireNonNull(fileName, "fileName must not be null");
        if (fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("fileName must not be blank");
        }
        Objects.requireNonNull(url, "url must not be null");
        if (url.trim().isEmpty()) {
            throw new IllegalArgumentException("url must not be blank");
        }
        if (sizeBytes < 0L) {
            throw new IllegalArgumentException("sizeBytes must not be negative, got " + sizeBytes);
        }
        Objects.requireNonNull(contentType, "contentType must not be null");
    }
}
