package com.skippit.nausys.repository;

import com.skippit.nausys.model.YachtServicePrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface YachtServicePriceRepository extends JpaRepository<YachtServicePrice, Long>, JpaSpecificationExecutor<YachtServicePrice> {
}
