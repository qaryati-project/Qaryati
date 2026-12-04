package com.qaryati.qaryati.entity;

import com.qaryati.qaryati.enums.CulturalCharacteristicType;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "cultural_characteristics")
public class CulturalCharacteristic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "village_id", nullable = false)
    private Village village;

    @Column(name = "name_ar", nullable = false, length = 200)
    private String nameAr;

    @Column(name = "name_en", length = 200)
    private String nameEn;

    @Enumerated(EnumType.STRING)
    @Column(name = "characteristic_type", nullable = false, length = 40)
    private CulturalCharacteristicType characteristicType;

    @Column(length = 2000)
    private String description;

    // Optional: not every cultural practice has a documented source.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_id")
    private Source source;

    @Column(name = "created_by", nullable = false, updatable = false, length = 100)
    private String createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public CulturalCharacteristic() {
    }

    @PrePersist
    protected void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }

    public Long getId() { return id; }

    public Village getVillage() { return village; }
    public void setVillage(Village village) { this.village = village; }

    public String getNameAr() { return nameAr; }
    public void setNameAr(String nameAr) { this.nameAr = nameAr; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public CulturalCharacteristicType getCharacteristicType() { return characteristicType; }
    public void setCharacteristicType(CulturalCharacteristicType characteristicType) {
        this.characteristicType = characteristicType;
    }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Source getSource() { return source; }
    public void setSource(Source source) { this.source = source; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public OffsetDateTime getCreatedAt() { return createdAt; }

    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
}