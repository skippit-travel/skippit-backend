package com.skippit.repository.product.yacht;

import com.skippit.model.product.yacht.SeasonLocationAssoc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SeasonLocationAssocRepository extends JpaRepository<SeasonLocationAssoc, SeasonLocationAssoc.ID>, JpaSpecificationExecutor<SeasonLocationAssoc> {
}
