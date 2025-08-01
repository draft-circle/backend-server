package com.writerbubble.draftcircle.models.fanfics;

import com.writerbubble.draftcircle.models.base.OwnedBaseEntity;
import jakarta.persistence.*;

/**
 * <p>Comments on a fanfic chapter.</p>
 *
 * <p>The author can comment on their own works and other authors' works.</p>
 */
@Entity
@Table(name = "comments")
public class Comment extends OwnedBaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * <p>The chapter on which the comment figures on.</p>
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fanfic_chapter_id", nullable = false)
    private FanficChapter fanficChapter;

    /**
     * <p>The contents of the comment. Required.</p>
     *
     * <p>Comments must be brief enough (500 characters) and must be respectful of the author and their work.</p>
     */
    @Column(nullable = false, length = 500)
    private String content;

    public Comment() {
    }

    public Comment(FanficChapter fanficChapter, String content) {
        this.fanficChapter = fanficChapter;
        this.content = content;
    }

    // Getters and setters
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
