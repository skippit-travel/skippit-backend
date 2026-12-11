package com.skippit.availability;

import com.skippit.product.BookingManagerSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ExternalReservationRepository extends JpaRepository<ExternalReservation, Long> {
    @Modifying
    @Query(
        "DELETE FROM #{#entityName} r " +
        "WHERE r.product.id IN (" +
            "SELECT p.id FROM Product p " +
            "WHERE p.externalSource.source = :source " +
            "AND p.externalSource.companyId = :companyId" +
        ")"
    )
    void deleteAllFromCompany(@Param("source") BookingManagerSource source, @Param("companyId") String companyId);
}
