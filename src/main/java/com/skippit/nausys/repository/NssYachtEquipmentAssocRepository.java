package com.skippit.nausys.repository;

import com.skippit.nausys.model.NssYachtEquipmentAssoc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface NssYachtEquipmentAssocRepository extends JpaRepository<NssYachtEquipmentAssoc, Long>, JpaSpecificationExecutor<NssYachtEquipmentAssoc> {
}
