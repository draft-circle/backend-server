package com.writerbubble.draftcircle.models.tags.metrics;

import com.writerbubble.draftcircle.models.fanfics.FanficChapter;
import com.writerbubble.draftcircle.models.tags.Ship;
import jakarta.persistence.*;

import java.util.Objects;

/**
 * <p>Importance of a ship in a fanfic</p>
 */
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

    public Ship getShip() {
        return ship;
    }

    public void setShip(Ship ship) {
        this.ship = ship;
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
