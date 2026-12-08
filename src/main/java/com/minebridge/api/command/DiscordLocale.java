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

    /** Indonesian ({@code id}). */
    INDONESIAN("id"),
    /** Danish ({@code da}). */
    DANISH("da"),
    /** German ({@code de}). */
    GERMAN("de"),
    /** English, UK ({@code en-GB}). */
    ENGLISH_UK("en-GB"),
    /** English, US ({@code en-US}). */
    ENGLISH_US("en-US"),
    /** Spanish ({@code es-ES}). */
    SPANISH("es-ES"),
    /** Spanish, LATAM ({@code es-419}). */
    SPANISH_LATAM("es-419"),
    /** French ({@code fr}). */
    FRENCH("fr"),
    /** Croatian ({@code hr}). */
    CROATIAN("hr"),
    /** Italian ({@code it}). */
    ITALIAN("it"),
    /** Lithuanian ({@code lt}). */
    LITHUANIAN("lt"),
    /** Hungarian ({@code hu}). */
    HUNGARIAN("hu"),
    /** Dutch ({@code nl}). */
    DUTCH("nl"),
    /** Norwegian ({@code no}). */
    NORWEGIAN("no"),
    /** Polish ({@code pl}). */
    POLISH("pl"),
    /** Portuguese, Brazilian ({@code pt-BR}). */
    PORTUGUESE_BRAZILIAN("pt-BR"),
    /** Romanian ({@code ro}). */
    ROMANIAN("ro"),
    /** Finnish ({@code fi}). */
    FINNISH("fi"),
    /** Swedish ({@code sv-SE}). */
    SWEDISH("sv-SE"),
    /** Vietnamese ({@code vi}). */
    VIETNAMESE("vi"),
    /** Turkish ({@code tr}). */
    TURKISH("tr"),
    /** Czech ({@code cs}). */
    CZECH("cs"),
    /** Greek ({@code el}). */
    GREEK("el"),
    /** Bulgarian ({@code bg}). */
    BULGARIAN("bg"),
    /** Russian ({@code ru}). */
    RUSSIAN("ru"),
    /** Ukrainian ({@code uk}). */
    UKRAINIAN("uk"),
    /** Hindi ({@code hi}). */
    HINDI("hi"),
    /** Thai ({@code th}). */
    THAI("th"),
    /** Chinese, China ({@code zh-CN}). */
    CHINESE_CHINA("zh-CN"),
    /** Japanese ({@code ja}). */
    JAPANESE("ja"),
    /** Chinese, Taiwan ({@code zh-TW}). */
    CHINESE_TAIWAN("zh-TW"),
    /** Korean ({@code ko}). */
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
