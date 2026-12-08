package com.skippit.service.file;

import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.repository.file.SkippitFileRepository;
import com.skippit.service.AbstractService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SkippitFileService extends AbstractService<SkippitFile, SkippitFileRepository> {
    public SkippitFileService(SkippitFileRepository repo) {
        super(repo);
    }

    public List<SkippitFile> findIdPhotos(Long productId) {
        return repo.findAllByProductIdAndUploadType(productId, UploadType.IDENTITY_CARD);
    }

    public void deleteByUser(Long id) {
        repo.deleteByUserDetailsId(id);
    }

    public void deleteForOwner(Long id, Long user) {
        repo.deleteByIdAndUserDetailsId(id, user);
        repo.deleteByIdAndProductUserId(id, user);
    }
}
