package com.writerbubble.draftcircle.models.tags.metrics;

import com.writerbubble.draftcircle.models.fanfics.FanficChapter;
import com.writerbubble.draftcircle.models.tags.Ship;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

/**
 * <p>Importance of a ship in a fanfic</p>
 */
@Setter
@Getter
@Entity
@Table(name = "ship_importance", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"fanfic_ch_id", "ship_id"})
})
public class ShipImportance extends Importance{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "fanfic_ch_id")
    private FanficChapter fanficChapter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ship_id", nullable = false)
    private Ship ship;

    public ShipImportance() {
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        ShipImportance that = (ShipImportance) o;

        return fanficChapter.equals(that.fanficChapter) &&
            ship.equals(that.ship);

    }



    @Override
    public int hashCode() {
        return Objects.hash(fanficChapter, ship);
    }
}
