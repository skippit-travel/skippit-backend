package com.tnt.skipper.repository.file;

import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

/**
 * @author TnT
 */
@Repository
public interface SkippitFileRepository extends AbstractRepository<SkippitFile> {
	SkippitFile findOneByFilename(String filename);
	void deleteByUserId(Long id);
	void deleteByIdAndUserIdOrProfileUsersId(Long id, Long user, Long accountUser);
}
