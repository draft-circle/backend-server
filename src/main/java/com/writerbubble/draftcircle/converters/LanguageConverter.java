package com.writerbubble.draftcircle.converters;

import com.writerbubble.draftcircle.enums.Language;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class LanguageConverter implements AttributeConverter<Language, String> {
    @Override
    public String convertToDatabaseColumn(Language language) {
        if (language == null) {
            return null;
        }
        return language.getAbbreviation();
    }

    @Override
    public Language convertToEntityAttribute(String abbrInDb) {
        if (abbrInDb == null || abbrInDb.trim().isEmpty()) {
            return null;
        }

        for (Language language : Language.values()) {
            if (language.getAbbreviation().equals(abbrInDb)) {
                return language;
            }
        }

        throw new IllegalArgumentException("Unknown language abbreviation: " + abbrInDb + "\nUse `Language.NOT_IDENTIFIED` if not known");
    }
}
