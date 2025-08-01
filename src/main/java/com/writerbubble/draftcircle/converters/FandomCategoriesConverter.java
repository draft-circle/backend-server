package com.writerbubble.draftcircle.converters;

import com.writerbubble.draftcircle.enums.FandomCategories;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Arrays;

@Converter(autoApply = false)
public class FandomCategoriesConverter implements AttributeConverter<FandomCategories, String> {

    @Override
    public String convertToDatabaseColumn(FandomCategories attribute) {
        return attribute != null ? attribute.getValue() : null;
    }

    @Override
    public FandomCategories convertToEntityAttribute(String dbData) {
        return Arrays.stream(FandomCategories.values())
            .filter(c -> c.getValue().equals(dbData))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unknown category: " + dbData));
    }
}
