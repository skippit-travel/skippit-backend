package com.skippit.yacht;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface VesselOccupancyRepository extends JpaRepository<VesselOccupancy, Long> {
    @Modifying
    @Query("DELETE FROM VesselOccupancy o WHERE o.connection.id = :connectionId AND (o.scope = :scope OR o.scope IS NULL)")
    void deleteScope(@Param("connectionId") Long connectionId, @Param("scope") String scope);

    @Query("SELECT r.scope, MAX(s.validTo) FROM ExternalRef r JOIN Yacht y ON y.vessel = r.vessel JOIN YachtSchedule s ON s.yacht = y " +
           "WHERE r.connection.id = :connectionId AND r.kind = com.skippit.provider.ExternalRefKind.VESSEL AND y.current = TRUE GROUP BY r.scope")
    List<Object[]> findLastScheduledDays(@Param("connectionId") Long connectionId);

    @Modifying
    @Query("UPDATE VesselOccupancy o SET o.vessel = :to WHERE o.vessel = :from")
    void moveToVessel(@Param("from") Vessel from, @Param("to") Vessel to);

    @Query("SELECT o FROM VesselOccupancy o WHERE o.vessel.id = :vesselId AND o.to > :date ORDER BY o.from")
    List<VesselOccupancy> findOfVesselEndingAfter(@Param("vesselId") Long vesselId, @Param("date") LocalDate date);
}
