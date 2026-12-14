package com.skippit.provider;

import com.skippit.common.AbstractRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProviderGrantRepository extends AbstractRepository<ProviderGrant> {
    List<ProviderGrant> findAllByOwnerIdOrderByIdDesc(Long ownerId);

    List<ProviderGrant> findAllByOrderByIdDesc();

    Optional<ProviderGrant> findByIdAndOwnerId(Long id, Long ownerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT g FROM ProviderGrant g WHERE g.id = :id")
    Optional<ProviderGrant> findLockedById(@Param("id") Long id);

    @Query("SELECT g FROM ProviderGrant g JOIN g.vessels v WHERE g.connection.id = :connectionId AND g.state = com.skippit.provider.GrantState.GRANTED "
            + "AND v.scope = :scope AND v.key = :key")
    List<ProviderGrant> findGrantedFor(@Param("connectionId") Long connectionId, @Param("scope") String scope, @Param("key") String key);

    @Query("SELECT g FROM ProviderGrant g WHERE g.owner.id = :ownerId AND g.connection.id = :connectionId AND g.state = com.skippit.provider.GrantState.GRANTED")
    List<ProviderGrant> findGrantedOf(@Param("ownerId") Long ownerId, @Param("connectionId") Long connectionId);
}
