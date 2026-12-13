package com.skippit.location;

import com.skippit.common.AbstractRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlaceRepository extends AbstractRepository<Place> {
    @Query("SELECT p FROM Place p JOIN FETCH p.country LEFT JOIN FETCH p.parent")
    List<Place> findAllWithParents();

    boolean existsByCountryId(Long countryId);

    @Query(value = "SELECT a.country_fk, a.place_fk FROM skp_crew_area a JOIN skp_product p ON p.id = a.crew_fk " +
            "WHERE a.purpose = 'DEPARTURE' AND p.status = 'ACTIVE'", nativeQuery = true)
    List<Object[]> findActiveCrewDepartureScopes();

    @Query(value = "SELECT DISTINCT s.departure_fk FROM skp_yacht_schedule s JOIN skp_yacht y ON y.id = s.yacht_fk " +
            "JOIN skp_product p ON p.id = y.id WHERE p.status = 'ACTIVE' AND y.is_current", nativeQuery = true)
    List<Long> findActiveYachtDepartureIds();

    @Query(value = "SELECT a.country_fk, a.place_fk, a.crew_fk FROM skp_crew_area a JOIN skp_product p ON p.id = a.crew_fk " +
            "WHERE a.purpose = 'DEPARTURE' AND p.status <> 'DELETED'", nativeQuery = true)
    List<Object[]> findCrewDepartureScopes();

    @Query(value = "SELECT s.departure_fk, s.yacht_fk FROM skp_yacht_schedule s JOIN skp_product p ON p.id = s.yacht_fk " +
            "WHERE p.status <> 'DELETED'", nativeQuery = true)
    List<Object[]> findYachtDepartures();

    @Query(value = "SELECT departure_fk, id FROM skp_booking WHERE departure_fk IS NOT NULL " +
            "AND date_to >= CURRENT_DATE AND book_status IN ('APPROVAL_PENDING', 'APPROVED')", nativeQuery = true)
    List<Object[]> findUpcomingBookingDepartures();

    @Query(value = "SELECT count(*) > 0 FROM skp_crew_area WHERE place_fk = :id", nativeQuery = true)
    boolean hasCrewAreas(@Param("id") Long id);

    @Query(value = "SELECT count(*) > 0 FROM skp_yacht_schedule WHERE departure_fk = :id OR return_fk = :id", nativeQuery = true)
    boolean hasYachts(@Param("id") Long id);

    @Query(value = "SELECT count(*) > 0 FROM skp_booking WHERE departure_fk = :id", nativeQuery = true)
    boolean hasBookings(@Param("id") Long id);

    @Query(value = "SELECT count(*) > 0 FROM skp_crew_area WHERE country_fk = :countryId", nativeQuery = true)
    boolean hasCountryCrewAreas(@Param("countryId") Long countryId);

    @Query(value = "SELECT count(*) FROM skp_company_details WHERE country_fk = :countryId", nativeQuery = true)
    long countCompanies(@Param("countryId") Long countryId);

    @Query(value = "SELECT (SELECT count(*) FROM skp_external_ref WHERE place_fk = :id) + (SELECT count(*) FROM skp_operator_base WHERE place_fk = :id) + (SELECT count(*) FROM skp_place_review WHERE region_fk = :id) > 0", nativeQuery = true)
    boolean hasSupplierLinks(@Param("id") Long id);
}
