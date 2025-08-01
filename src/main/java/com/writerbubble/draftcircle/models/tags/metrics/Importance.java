package com.writerbubble.draftcircle.models.tags.metrics;

import com.writerbubble.draftcircle.enums.FrequencyLevel;
import com.writerbubble.draftcircle.enums.ImportanceLevel;
import jakarta.persistence.*;


/**
 * <p>Importance of a character, tag or ship in a fanfic</p>
 *
 * <p>The importance can be major, minor or background.</p>
 *
 * <p>The importance is used to determine if the character, tag or ship is a main character, a
 * side character or a background character.</p>
 */
@MappedSuperclass
public abstract class Importance {
    @Enumerated(EnumType.STRING)
    @Column(name = "importance_level")
    private ImportanceLevel level;

    @Enumerated(EnumType.STRING)
    @Column(name = "frequency_level")
    private FrequencyLevel freqLevel;

    // getters and setters

    public ImportanceLevel getLevel() {
        return level;
    }

    public void setLevel(ImportanceLevel level) {
        this.level = level;
    }

    public FrequencyLevel getFreqLevel() {
        return freqLevel;
    }

    public void setFreqLevel(FrequencyLevel freqLevel) {
        this.freqLevel = freqLevel;
    }
}
