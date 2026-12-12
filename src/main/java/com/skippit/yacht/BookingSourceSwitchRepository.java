package com.skippit.yacht;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookingSourceSwitchRepository extends JpaRepository<BookingSourceSwitch, Long> {
    Optional<BookingSourceSwitch> findByYachtIdAndAcknowledgedAtIsNull(Long yachtId);
}
