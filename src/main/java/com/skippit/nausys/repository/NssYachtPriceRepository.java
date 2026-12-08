package com.skippit.nausys.repository;

import com.skippit.nausys.model.NssYachtPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface NssYachtPriceRepository extends JpaRepository<NssYachtPrice, Long>, JpaSpecificationExecutor<NssYachtPrice> {
}
