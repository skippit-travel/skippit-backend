package com.skippit.repository.file;

import com.skippit.model.file.SkippitFile;
import com.skippit.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

/**
 * @author TnT
 */
@Repository
public interface SkippitFileRepository extends AbstractRepository<SkippitFile> {
	SkippitFile findOneByFilename(String filename);
	void deleteByUserDetailsId(Long id);
	void deleteByIdAndUserDetailsId(Long id, Long user);
	void deleteByIdAndCrewUsersId(Long id, Long user);
}
