package com.skippit.yacht;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
public interface VesselOccupancyRepository extends JpaRepository<VesselOccupancy, Long> {
    @Modifying
    @Query("DELETE FROM VesselOccupancy o WHERE o.connection.id = :connectionId AND o.vessel.id IN :vesselIds")
    void deleteFromConnection(@Param("connectionId") Long connectionId, @Param("vesselIds") Collection<Long> vesselIds);

    @Modifying
    @Query("UPDATE VesselOccupancy o SET o.vessel = :to WHERE o.vessel = :from")
    void moveToVessel(@Param("from") Vessel from, @Param("to") Vessel to);

    @Query("SELECT o FROM VesselOccupancy o WHERE o.vessel.id = :vesselId AND o.connection.id = :connectionId AND o.to > :from")
    List<VesselOccupancy> findFromConnectionEndingAfter(@Param("vesselId") Long vesselId, @Param("connectionId") Long connectionId, @Param("from") LocalDate from);
}
