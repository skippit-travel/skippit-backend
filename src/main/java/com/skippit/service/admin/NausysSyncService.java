package com.skippit.service.admin;

import com.skippit.model.admin.NausysSync;
import com.skippit.repository.admin.NausysSyncRepository;
import com.skippit.service.AbstractService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service(NausysSyncService.SPRING_KEY)
public class NausysSyncService extends AbstractService<NausysSync, NausysSyncRepository> {
    public static final String SPRING_KEY = "com.skippit.service.admin.NausysSyncService";

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     */
    protected NausysSyncService(NausysSyncRepository repo) {
        super(repo);
    }

    public Optional<NausysSync> getLastSync() {
        return getRepo()
                .findAll(Sort.by(Sort.Order.desc("insertedAt")))
                .stream()
                .findFirst();
    }

    public NausysSync logSync() {
        return getRepo().save(new NausysSync());
    }
}
