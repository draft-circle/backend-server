package com.writerbubble.draftcircle.converters;


import com.writerbubble.draftcircle.enums.CharacterRelationType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Arrays;

@Converter
public class CharacterRelationTypeConverter implements AttributeConverter<CharacterRelationType, String> {
    @Override
    public String convertToDatabaseColumn(CharacterRelationType characterRelationType) {
        return characterRelationType != null ? characterRelationType.getDatabaseValue() : null;
    }

    @Override
    public CharacterRelationType convertToEntityAttribute(String s) {
        return Arrays.stream(CharacterRelationType.values())
            .filter(c -> c.getDatabaseValue().equals(s))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unknown character relation type: " + s));
    }

}
