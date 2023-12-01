package com.tnt.skipper.repository.product.yacht;

import com.tnt.skipper.model.product.yacht.YachtSeason;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface YachtSeasonRepository extends JpaRepository<YachtSeason, YachtSeason.ID>, JpaSpecificationExecutor<YachtSeason> {
}
