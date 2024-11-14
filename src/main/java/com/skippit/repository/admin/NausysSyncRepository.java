package com.skippit.repository.admin;

import com.skippit.model.admin.NausysSync;
import com.skippit.model.admin.NausysSyncType;
import com.skippit.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NausysSyncRepository extends AbstractRepository<NausysSync> {
    Optional<NausysSync> findFirstByTypeOrderByInsertedAtDesc(NausysSyncType type);
}
