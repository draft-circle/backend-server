package com.writerbubble.draftcircle.converters;

import com.writerbubble.draftcircle.enums.CharacterGender;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Arrays;

@Converter(autoApply = false)
public class CharacterGenderConverter implements AttributeConverter<CharacterGender, String> {
    @Override
    public String convertToDatabaseColumn(CharacterGender characterGender) {
        return characterGender != null ? characterGender.getDatabaseValue() : null;
    }

    @Override
    public CharacterGender convertToEntityAttribute(String s) {
        return Arrays.stream(CharacterGender.values())
            .filter(c -> c.getDatabaseValue().equals(s))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unknown character gender value: " + s));
    }
}
