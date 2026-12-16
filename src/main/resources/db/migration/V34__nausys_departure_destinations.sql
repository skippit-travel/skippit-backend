WITH matches AS (
    SELECT point.id, destination.id AS destination_id, count(*) OVER (PARTITION BY point.id) AS candidates
    FROM skp_place point
    JOIN skp_country country ON country.id = point.country_fk AND country.iso = 'GR'
    JOIN skp_place region ON region.id = point.parent_fk AND lower(region.name->>'textEN') = 'athens area/saronic/peloponese'
    JOIN skp_place destination ON destination.country_fk = point.country_fk AND destination.kind = 'DESTINATION'
    WHERE point.kind = 'DEPARTURE_POINT' AND point.parent_kind = 'REGION'
      AND point.name->>'textEN' ~ '^[^,]+,.*[^[:space:]]'
      AND EXISTS (
          SELECT FROM jsonb_array_elements_text(destination.aliases || jsonb_build_array(destination.name->>'textEN', destination.name->>'textEL')) AS label
          WHERE lower(trim(label)) = lower(trim(split_part(point.name->>'textEN', ',', 1)))
      )
      AND EXISTS (
          SELECT FROM skp_external_ref ref JOIN skp_provider_connection connection ON connection.id = ref.connection_fk
          WHERE ref.place_fk = point.id AND ref.kind = 'LOCATION' AND connection.provider = 'NAUSYS'
            AND ref.evidence = 'Created in ' || (region.name->>'textEN')
      )
      AND NOT EXISTS (SELECT FROM skp_external_ref ref WHERE ref.place_fk = point.id AND ref.reviewed)
)
UPDATE skp_place point
SET parent_fk = destination.id, parent_kind = 'DESTINATION', updated_at = now()
FROM matches
JOIN skp_place destination ON destination.id = matches.destination_id
JOIN skp_place local_region ON local_region.id = destination.parent_fk
WHERE point.id = matches.id AND matches.candidates = 1
  AND lower(local_region.name->>'textEN') IN ('attica', 'saronic gulf', 'peloponnese')
  AND NOT EXISTS (
      SELECT FROM skp_place sibling
      WHERE sibling.parent_fk = destination.id AND lower(sibling.name->>'textEN') = lower(point.name->>'textEN')
  );
