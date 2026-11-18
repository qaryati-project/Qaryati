
package com.qaryati.qaryati.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "nearby_places")
public class NearbyPlace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "village_id", nullable = false)
    private Village village;

    @Column(name = "place_name", nullable = false, length = 200)
    private String placeName;

    @Column(name = "place_type", nullable = false, length = 30)
    private String placeType;

    @Column(length = 100)
    private String direction;

    public NearbyPlace() {
    }

    public Long getId() {
        return id;
    }

    public Village getVillage() {
        return village;
    }

    public void setVillage(Village village) {
        this.village = village;
    }

    public String getPlaceName() {
        return placeName;
    }

    public void setPlaceName(String placeName) {
        this.placeName = placeName;
    }

    public String getPlaceType() {
        return placeType;
    }

    public void setPlaceType(String placeType) {
        this.placeType = placeType;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }
}
