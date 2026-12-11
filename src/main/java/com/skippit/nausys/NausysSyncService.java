package com.skippit.nausys;

import com.skippit.common.AbstractService;
import org.springframework.stereotype.Service;

@Service
public class NausysSyncService extends AbstractService<NausysSync, NausysSyncRepository> {
    protected NausysSyncService(NausysSyncRepository repo) {
        super(repo);
    }

    public LastNausysSyncDto getLastSync() {
        var commons = repo.findFirstByTypeOrderByInsertedAtDesc(NausysSyncType.COMMONS);
        var yachts = repo.findFirstByTypeOrderByInsertedAtDesc(NausysSyncType.YACHTS);
        var reservations = repo.findFirstByTypeOrderByInsertedAtDesc(NausysSyncType.RESERVATIONS);
        return LastNausysSyncDto.builder()
            .commons(commons.map(NausysSync::getInsertedAt).orElse(null))
            .yachts(yachts.map(NausysSync::getInsertedAt).orElse(null))
            .reservations(reservations.map(NausysSync::getInsertedAt).orElse(null))
            .build();
    }

    public NausysSync logCommonsSync() {
        return repo.save(NausysSync.of(NausysSyncType.COMMONS));
    }

    public NausysSync logYachtsSync() {
        return repo.save(NausysSync.of(NausysSyncType.YACHTS));
    }

    public NausysSync logReservationsSync() {
        return repo.save(NausysSync.of(NausysSyncType.RESERVATIONS));
    }
}
