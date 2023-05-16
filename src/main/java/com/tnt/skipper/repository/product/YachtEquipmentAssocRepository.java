package com.tnt.skipper.repository.product;

import com.tnt.skipper.model.product.YachtEquipmentAssoc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface YachtEquipmentAssocRepository extends JpaRepository<YachtEquipmentAssoc, Long>, JpaSpecificationExecutor<YachtEquipmentAssoc> {
}
