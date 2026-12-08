package com.skippit.yacht;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface YachtEquipmentAssocRepository extends JpaRepository<YachtEquipmentAssoc, Long>, JpaSpecificationExecutor<YachtEquipmentAssoc> {
    List<YachtEquipmentAssoc> findAllByYachtIdIn(List<Long> yachtIds);
}
