package com.skippit.provider;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupplierRecordRepository extends JpaRepository<SupplierRecord, Long> {
    List<SupplierRecord> findAllByConnectionIdAndKindAndScope(Long connectionId, String kind, String scope);

    List<SupplierRecord> findAllByConnectionIdAndKindAndRetiredAtIsNullOrderById(Long connectionId, String kind);

    @Query("SELECT r FROM SupplierRecord r WHERE r.connection.id = :connectionId AND r.kind = :kind AND r.retiredAt IS NULL " +
           "AND (:outcome IS NULL OR r.outcome = :outcome) ORDER BY r.scope, r.id")
    List<SupplierRecord> findCurrent(@Param("connectionId") Long connectionId, @Param("kind") String kind, @Param("outcome") String outcome);
}
