package com.skippit.nausys.repository;

import com.skippit.nausys.model.YachtSeason;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface YachtSeasonRepository extends JpaRepository<YachtSeason, YachtSeason.ID>, JpaSpecificationExecutor<YachtSeason> {
}
