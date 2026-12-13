package com.skippit.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SupplierOperationRepository extends JpaRepository<SupplierOperation, UUID> {
    Optional<SupplierOperation> findFirstByBookingIdAndStateInOrderByInsertedAtDesc(Long bookingId, Collection<SupplierOperation.State> states);

    Optional<SupplierOperation> findFirstByBookingIdOrderByInsertedAtDesc(Long bookingId);

    List<SupplierOperation> findAllByBookingIdOrderByInsertedAt(Long bookingId);
}
