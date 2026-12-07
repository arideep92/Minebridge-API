package com.minebridge.api.command;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Discord-supported localization identifiers for application command names, descriptions,
 * and choices.
 *
 * @see <a href="https://discord.com/developers/docs/reference#locales">Discord Locales</a>
 */
public enum DiscordLocale {

    INDONESIAN("id"),
    DANISH("da"),
    GERMAN("de"),
    ENGLISH_UK("en-GB"),
    ENGLISH_US("en-US"),
    SPANISH("es-ES"),
    SPANISH_LATAM("es-419"),
    FRENCH("fr"),
    CROATIAN("hr"),
    ITALIAN("it"),
    LITHUANIAN("lt"),
    HUNGARIAN("hu"),
    DUTCH("nl"),
    NORWEGIAN("no"),
    POLISH("pl"),
    PORTUGUESE_BRAZILIAN("pt-BR"),
    ROMANIAN("ro"),
    FINNISH("fi"),
    SWEDISH("sv-SE"),
    VIETNAMESE("vi"),
    TURKISH("tr"),
    CZECH("cs"),
    GREEK("el"),
    BULGARIAN("bg"),
    RUSSIAN("ru"),
    UKRAINIAN("uk"),
    HINDI("hi"),
    THAI("th"),
    CHINESE_CHINA("zh-CN"),
    JAPANESE("ja"),
    CHINESE_TAIWAN("zh-TW"),
    KOREAN("ko");

    private static final Map<String, DiscordLocale> BY_TAG;

    static {
        Map<String, DiscordLocale> map = new HashMap<>(values().length * 2);
        for (DiscordLocale locale : values()) {
            map.put(locale.tag.toLowerCase(Locale.ROOT), locale);
        }
        BY_TAG = Collections.unmodifiableMap(map);
    }

    private final String tag;

    DiscordLocale(String tag) {
        this.tag = tag;
    }

    /**
     * Returns the canonical Discord locale tag (for example {@code "en-US"} or {@code "pt-BR"}).
     *
     * @return the Discord locale tag; never {@code null}
     */
    public String getTag() {
        return tag;
    }

    /**
     * Resolves a {@link DiscordLocale} from its Discord locale tag, ignoring case and surrounding
     * whitespace.
     *
     * @param tag the locale tag to resolve
     * @return the matching {@link DiscordLocale}
     * @throws NullPointerException if {@code tag} is {@code null}
     * @throws IllegalArgumentException if {@code tag} is blank or not supported by Discord
     */
    public static DiscordLocale fromTag(String tag) {
        Objects.requireNonNull(tag, "locale tag must not be null");
        String normalized = tag.trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Locale tag must not be blank");
        }
        DiscordLocale locale = BY_TAG.get(normalized);
        if (locale == null) {
            throw new IllegalArgumentException("Unsupported Discord locale tag: '" + tag + "'");
        }
        return locale;
    }
}
