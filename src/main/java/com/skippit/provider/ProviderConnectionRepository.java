package com.skippit.provider;

import com.skippit.common.AbstractRepository;
import com.skippit.common.Status;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProviderConnectionRepository extends AbstractRepository<ProviderConnection> {
    List<ProviderConnection> findAllByProviderAndStatusAndCanSyncTrueOrderById(ProviderType provider, Status status);

    List<ProviderConnection> findAllByStatusAndCanSyncTrueOrderById(Status status);
}
