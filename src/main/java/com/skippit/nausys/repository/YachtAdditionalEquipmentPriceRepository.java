package com.skippit.nausys.repository;

import com.skippit.nausys.model.YachtAdditionalEquipmentPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface YachtAdditionalEquipmentPriceRepository extends JpaRepository<YachtAdditionalEquipmentPrice, Long>, JpaSpecificationExecutor<YachtAdditionalEquipmentPrice> {
}
