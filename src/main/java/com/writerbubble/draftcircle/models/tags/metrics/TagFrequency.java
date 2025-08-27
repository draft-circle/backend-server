package com.writerbubble.draftcircle.models.tags.metrics;

import com.writerbubble.draftcircle.models.fanfics.FanficChapter;

import com.writerbubble.draftcircle.models.tags.Tag;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

/**
 * <p>The frequency of a tag in a chapter.</p>
 */
@Setter
@Getter
@Entity
@Table(name = "tag_frequency", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"fanfic_ch_id", "tag_id"})
})
public class TagFrequency extends Importance{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "fanfic_ch_id")
    private FanficChapter fanficChapter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tag_id", nullable = false)
    private Tag tag;

    public TagFrequency() {
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        TagFrequency that = (TagFrequency) o;

        return fanficChapter.equals(that.fanficChapter) &&
            tag.equals(that.tag);

    }



    @Override
    public int hashCode() {
        return Objects.hash(fanficChapter, tag);
    }

}
