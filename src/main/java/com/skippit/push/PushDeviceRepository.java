package com.skippit.push;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface PushDeviceRepository extends JpaRepository<PushDevice, String> {
    @Modifying
    @Query(value = "INSERT INTO skp_push_device (token, user_fk) VALUES (:token, :userId) "
            + "ON CONFLICT (token) DO UPDATE SET user_fk = excluded.user_fk", nativeQuery = true)
    void register(@Param("token") String token, @Param("userId") Long userId);

    @Modifying
    @Query("DELETE FROM PushDevice d WHERE d.token = :token AND d.userId = :userId")
    void deleteByTokenAndUserId(@Param("token") String token, @Param("userId") Long userId);

    @Modifying
    @Query("DELETE FROM PushDevice d WHERE d.token IN :tokens")
    void deleteByTokenIn(@Param("tokens") Collection<String> tokens);

    @Modifying
    @Query("DELETE FROM PushDevice d WHERE d.userId = :userId")
    void deleteByUserId(@Param("userId") Long userId);

    @Query("SELECT d.token FROM PushDevice d, User u WHERE u.id = d.userId AND u.id = :userId "
            + "AND (u.status IS NULL OR u.status NOT IN (com.skippit.common.Status.DISABLED, com.skippit.common.Status.DELETED))")
    List<String> findActiveTokensOf(@Param("userId") Long userId);
}
