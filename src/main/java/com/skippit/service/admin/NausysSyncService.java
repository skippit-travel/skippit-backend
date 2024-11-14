package com.skippit.service.admin;

import com.skippit.dto.admin.LastNausysSyncDto;
import com.skippit.model.admin.NausysSync;
import com.skippit.model.admin.NausysSyncType;
import com.skippit.repository.admin.NausysSyncRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service(NausysSyncService.SPRING_KEY)
public class NausysSyncService extends AbstractService<NausysSync, NausysSyncRepository> {
    public static final String SPRING_KEY = "com.skippit.service.admin.NausysSyncService";

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     */
    @Autowired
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

    public List<NausysSync> logSyncAll() {
        return getRepo().saveAll(
            Arrays.asList(
                NausysSync.of(NausysSyncType.COMMONS),
                NausysSync.of(NausysSyncType.YACHTS))
        );
    }
}
