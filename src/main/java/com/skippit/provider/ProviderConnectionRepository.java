package com.skippit.provider;

import com.skippit.common.AbstractRepository;
import com.skippit.common.Status;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProviderConnectionRepository extends AbstractRepository<ProviderConnection> {
    List<ProviderConnection> findAllByProviderAndStatusAndCanSyncTrueOrderById(ProviderType provider, Status status);

    List<ProviderConnection> findAllByStatusAndCanSyncTrueOrderById(Status status);

    @Query(value = "select id from skp_provider_connection where id = :id for update", nativeQuery = true)
    Optional<Long> lockById(Long id);
}
