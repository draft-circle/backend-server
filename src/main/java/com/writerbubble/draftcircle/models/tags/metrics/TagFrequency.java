package com.writerbubble.draftcircle.models.tags.metrics;

import com.writerbubble.draftcircle.models.fanfics.FanficChapter;

import com.writerbubble.draftcircle.models.tags.Tag;
import jakarta.persistence.*;

import java.util.Objects;

/**
 * <p>The frequency of a tag in a chapter.</p>
 */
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public FanficChapter getFanficChapter() {
        return fanficChapter;
    }

    public void setFanficChapter(FanficChapter fanficChapter) {
        this.fanficChapter = fanficChapter;
    }

    public Tag getTag() {
        return tag;
    }

    public void setTag(Tag tag) {
        this.tag = tag;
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
