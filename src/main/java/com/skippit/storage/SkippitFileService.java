package com.skippit.storage;

import com.skippit.common.AbstractService;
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

    public List<String> deleteByUserDetails(Long userDetailsId) {
        var filenames = repo.findFilenamesByUserDetailsId(userDetailsId);
        repo.deleteAllByUserDetailsId(userDetailsId);
        return filenames;
    }

    public void deleteForOwner(Long id, Long user) {
        repo.deleteByIdAndUserDetailsId(id, user);
        repo.deleteByIdAndProductUserId(id, user);
    }
}
