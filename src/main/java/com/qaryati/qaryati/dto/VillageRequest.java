
package com.qaryati.qaryati.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;



public class VillageRequest {

   @NotBlank(message = "Arabic village name is required")
@Size(max = 200, message = "Arabic village name must not exceed 200 characters")
private String nameAr;



@Size(max = 200, message = "English village name must not exceed 200 characters")
private String nameEn;

 

   @NotBlank(message = "Village slug is required")
@Size(max = 220, message = "Village slug must not exceed 220 characters")
private String slug;

    private String description;
    private String oldNames;
    private String nameOrigin;
@NotBlank(message = "Governorate is required")
@Size(max = 150, message = "Governorate must not exceed 150 characters")
private String governorate;


@Size(max = 150, message = "Municipality must not exceed 150 characters")
private String municipality;

@Size(max = 2000, message = "Location description must not exceed 2000 characters")
private String locationDescription;

  @DecimalMin(value = "-90.0", message = "Latitude must be at least -90")
@DecimalMax(value = "90.0", message = "Latitude must not exceed 90")
private BigDecimal latitude;

   @DecimalMin(value = "-180.0", message = "Longitude must be at least -180")
@DecimalMax(value = "180.0", message = "Longitude must not exceed 180")
private BigDecimal longitude;






    
    public String getNameAr() { return nameAr; }
    public void setNameAr(String nameAr) { this.nameAr = nameAr; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getOldNames() { return oldNames; }
    public void setOldNames(String oldNames) { this.oldNames = oldNames; }

    public String getNameOrigin() { return nameOrigin; }
    public void setNameOrigin(String nameOrigin) { this.nameOrigin = nameOrigin; }

    public String getGovernorate() { return governorate; }
    public void setGovernorate(String governorate) { this.governorate = governorate; }

    public String getMunicipality() { return municipality; }
    public void setMunicipality(String municipality) { this.municipality = municipality; }

    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }

    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }



    public String getLocationDescription() {
    return locationDescription;
}

public void setLocationDescription(String locationDescription) {
    this.locationDescription = locationDescription;
}

}
