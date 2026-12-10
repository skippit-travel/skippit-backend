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
    void deleteByTokenAndUserId(String token, Long userId);

    @Modifying
    void deleteByTokenIn(Collection<String> tokens);

    List<PushDevice> findAllByUserIdIn(Collection<Long> userIds);
}
