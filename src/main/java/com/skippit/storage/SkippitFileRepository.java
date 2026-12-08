package com.skippit.storage;

import com.skippit.common.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SkippitFileRepository extends AbstractRepository<SkippitFile> {
    SkippitFile findOneByFilename(String filename);
    List<SkippitFile> findAllByProductIdAndUploadType(Long skipperId, UploadType uploadType);
    void deleteByUserDetailsId(Long id);
    void deleteByIdAndUserDetailsId(Long id, Long user);
    void deleteByIdAndProductUserId(Long id, Long user);
}
