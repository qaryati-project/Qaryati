package com.qaryati.qaryati.repository;

/** Projection for the native "latest population per village" query. */
public interface LatestPopulationView {

    Long getVillageId();

    String getVillageName();

    Integer getPopulation();

    Integer getReferenceYear();

    String getStatus();
}
