package com.skippit.repository.file;

import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author TnT
 */
@Repository
public interface SkippitFileRepository extends AbstractRepository<SkippitFile> {
	SkippitFile findOneByFilename(String filename);
    List<SkippitFile> findAllByCrewIdAndUploadType(Long skipperId, UploadType uploadType);
	void deleteByUserDetailsId(Long id);
	void deleteByIdAndUserDetailsId(Long id, Long user);
	void deleteByIdAndCrewUserId(Long id, Long user);
}
