package com.skippit.storage;

import com.skippit.common.AbstractRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SkippitFileRepository extends AbstractRepository<SkippitFile> {
    SkippitFile findOneByFilename(String filename);
    List<SkippitFile> findAllByProductIdAndUploadType(Long skipperId, UploadType uploadType);
    @Modifying
    @Query("DELETE FROM SkippitFile f WHERE f.userDetails.id = :userDetailsId")
    void deleteAllByUserDetailsId(@Param("userDetailsId") Long userDetailsId);
    void deleteByIdAndUserDetailsId(Long id, Long user);
    void deleteByIdAndProductUserId(Long id, Long user);
}
