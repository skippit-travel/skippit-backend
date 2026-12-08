package com.skippit.service.admin;

import com.skippit.dto.admin.LastNausysSyncDto;
import com.skippit.model.admin.NausysSync;
import com.skippit.model.admin.NausysSyncType;
import com.skippit.repository.admin.NausysSyncRepository;
import com.skippit.service.AbstractService;
import org.springframework.stereotype.Service;

@Service
public class NausysSyncService extends AbstractService<NausysSync, NausysSyncRepository> {
    protected NausysSyncService(NausysSyncRepository repo) {
        super(repo);
    }

    public LastNausysSyncDto getLastSync() {
        var commons = getRepo().findFirstByTypeOrderByInsertedAtDesc(NausysSyncType.COMMONS);
        var yachts = getRepo().findFirstByTypeOrderByInsertedAtDesc(NausysSyncType.YACHTS);
        return LastNausysSyncDto.builder()
            .commons(commons.map(NausysSync::getInsertedAt).orElse(null))
            .yachts(yachts.map(NausysSync::getInsertedAt).orElse(null))
            .build();
    }

    public NausysSync logCommonsSync() {
        return getRepo().save(NausysSync.of(NausysSyncType.COMMONS));
    }

    public NausysSync logYachtsSync() {
        return getRepo().save(NausysSync.of(NausysSyncType.YACHTS));
    }
}
