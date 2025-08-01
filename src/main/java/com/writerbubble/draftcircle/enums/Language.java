package com.writerbubble.draftcircle.enums;

/**
 * <p>The language of the content</p>
 */
public enum Language {
    ENGLISH("English", "en"),
    SPANISH("Español", "es"),
    FRENCH("Français", "fr"),
    GERMAN("Deutsch", "de"),
    ITALIAN("Italiano", "it"),
    PORTUGUESE("Português", "pt"),
    RUSSIAN("Русский", "ru"),
    CHINESE("中文", "zh"),
    JAPANESE("日本語", "ja"),
    KOREAN("한국어", "ko"),
    ARABIC("العربية", "ar"),
    HINDI("हिन्दी", "hi"),
    DUTCH("Nederlands", "nl"),
    SWEDISH("Svenska", "sv"),
    NORWEGIAN("Norsk", "no"),
    DANISH("Dansk", "da"),
    FINNISH("Suomi", "fi"),
    POLISH("Polski", "pl"),
    CZECH("Čeština", "cs"),
    HUNGARIAN("Magyar", "hu"),
    ROMANIAN("Română", "ro"),
    BULGARIAN("Български", "bg"),
    CROATIAN("Hrvatski", "hr"),
    SERBIAN("Српски", "sr"),
    SLOVENIAN("Slovenščina", "sl"),
    SLOVAK("Slovenčina", "sk"),
    UKRAINIAN("Українська", "uk"),
    GREEK("Ελληνικά", "el"),
    TURKISH("Türkçe", "tr"),
    HEBREW("עברית", "he"),
    THAI("ไทย", "th"),
    VIETNAMESE("Tiếng Việt", "vi"),
    INDONESIAN("Bahasa Indonesia", "id"),
    MALAY("Bahasa Melayu", "ms"),
    TAGALOG("Tagalog", "tl"),
    SWAHILI("Kiswahili", "sw"),
    AFRIKAANS("Afrikaans", "af"),
    // Default value
    NOT_IDENTIFIED("Not identified", "??");

    private final String nativeName;
    private final String abbreviation;

    Language(String nativeName, String abbreviation) {
        this.nativeName = nativeName;
        this.abbreviation = abbreviation;
    }

    public String getNativeName() {
        return nativeName;
    }

    public String getAbbreviation() {
        return abbreviation;
    }

    @Override
    public String toString() {
        return nativeName + " (" + abbreviation + ")";
    }
}
