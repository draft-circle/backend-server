package com.writerbubble.draftcircle.models.fanfics;

import com.writerbubble.draftcircle.models.base.OwnedBaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>Comments on a fanfic chapter.</p>
 *
 * <p>The author can comment on their own works and other authors' works.</p>
 */
@Setter
@Getter
@Entity
@Table(name = "comments")
public class Comment extends OwnedBaseEntity {
    // Getters and setters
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

}
