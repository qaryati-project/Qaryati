
CREATE TABLE nearby_places (
    id BIGSERIAL PRIMARY KEY,
    village_id BIGINT NOT NULL,
    place_name VARCHAR(200) NOT NULL,
    place_type VARCHAR(30) NOT NULL,
    direction VARCHAR(100),

    CONSTRAINT fk_nearby_places_village
        FOREIGN KEY (village_id)
        REFERENCES villages(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_nearby_places_village_id
    ON nearby_places(village_id);
