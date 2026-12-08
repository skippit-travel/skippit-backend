package com.skippit.nausys.repository;

import com.skippit.nausys.model.ExtraService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ExtraServiceRepository extends JpaRepository<ExtraService, Long>, JpaSpecificationExecutor<ExtraService> {
}
