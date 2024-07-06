package com.skippit.service.file;

import com.skippit.model.file.SkippitFile;
import com.skippit.repository.file.SkippitFileRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author TnT
 */
@Service(SkippitFileService.SPRING_KEY)
public class SkippitFileService extends AbstractService<SkippitFile, SkippitFileRepository> {
	public static final String SPRING_KEY = "com.skippit.service.file.SkipperFileService";

	/**
	 * Constructor
	 *
	 * @param repo SkipperFileRepository
	 */
	@Autowired
	public SkippitFileService(SkippitFileRepository repo) {
		super(repo);
	}

	public SkippitFile findByFilename(String filename) {
		return getRepo().findOneByFilename(filename);
	}

	public void deleteByUser(Long id) {
		getRepo().deleteByUserDetailsId(id);
	}

	public void deleteForOwner(Long id, Long user) {
		getRepo().deleteByIdAndUserDetailsId(id, user);
		getRepo().deleteByIdAndCrewUsersId(id, user);
	}
}
