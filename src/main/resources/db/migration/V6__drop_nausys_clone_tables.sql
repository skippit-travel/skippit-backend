ALTER TABLE nss_location DROP COLUMN region_fk;

DROP TABLE
    nss_charter_base,
    nss_charter_company,
    nss_country,
    nss_equipment,
    nss_equipment_category,
    nss_extra_service,
    nss_price_measure,
    nss_region,
    nss_sail_type,
    nss_season,
    nss_season_location_assoc,
    nss_steering_type,
    nss_yacht,
    nss_yacht_additional_equipment_price,
    nss_yacht_builder,
    nss_yacht_category,
    nss_yacht_equipment_assoc,
    nss_yacht_model,
    nss_yacht_price,
    nss_yacht_season,
    nss_yacht_service_price;
