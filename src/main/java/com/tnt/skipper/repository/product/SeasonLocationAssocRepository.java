package com.tnt.skipper.repository.product;

import com.tnt.skipper.model.product.SeasonLocationAssoc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SeasonLocationAssocRepository extends JpaRepository<SeasonLocationAssoc, Long>, JpaSpecificationExecutor<SeasonLocationAssoc> {
}
