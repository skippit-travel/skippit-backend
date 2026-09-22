package com.skippit.service.file;

import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.repository.file.SkippitFileRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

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

    public List<SkippitFile> findIdPhotos(Long productId) {
        return getRepo().findAllByProductIdAndUploadType(productId, UploadType.IDENTITY_CARD);
    }

    @Override
    public void delete(Long id) {
        getRepo().deleteById(id);
    }

    @Override
    public void delete(SkippitFile file) {
        getRepo().delete(file);
    }

    @Override
    public void delete(List<Long> ids) {
        getRepo().deleteAllById(ids);
    }

    @Override
    public void deleteRecords(List<SkippitFile> files) {
        getRepo().deleteAll(files);
    }

	public void deleteByUser(Long id) {
		getRepo().deleteByUserDetailsId(id);
	}

	public void deleteForOwner(Long id, Long user) {
		getRepo().deleteByIdAndUserDetailsId(id, user);
		getRepo().deleteByIdAndProductUserId(id, user);
	}
}
