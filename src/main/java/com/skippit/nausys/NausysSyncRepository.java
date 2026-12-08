package com.skippit.nausys;

import com.skippit.common.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NausysSyncRepository extends AbstractRepository<NausysSync> {
    Optional<NausysSync> findFirstByTypeOrderByInsertedAtDesc(NausysSyncType type);
}
