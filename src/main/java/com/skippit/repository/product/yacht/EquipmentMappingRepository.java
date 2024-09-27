package com.skippit.repository.product.yacht;

import com.skippit.model.product.BookingManagerSource;
import com.skippit.model.product.yacht.EquipmentMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipmentMappingRepository extends JpaRepository<EquipmentMapping, Long>, JpaSpecificationExecutor<EquipmentMapping> {
    List<EquipmentMapping> findAllBySource(BookingManagerSource source);
}
