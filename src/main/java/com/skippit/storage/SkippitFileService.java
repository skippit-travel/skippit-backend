package com.skippit.storage;

import com.skippit.common.AbstractService;
import com.skippit.user.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SkippitFileService extends AbstractService<SkippitFile, SkippitFileRepository> {
    public SkippitFileService(SkippitFileRepository repo) {
        super(repo);
    }

    public List<SkippitFile> findLatestIdPhotos(Long productId) {
        return repo.findTop2ByProductIdAndUploadTypeOrderByIdDesc(productId, UploadType.IDENTITY_CARD).reversed();
    }

    public List<String> deleteUserPhotos(Long userDetailsId) {
        var filenames = repo.findFilenamesByUserDetailsId(userDetailsId);
        repo.deleteAllByUserDetailsId(userDetailsId);
        return filenames;
    }

    public void deleteForOwner(Long id, User owner) {
        if (owner.getUserDetails() != null) {
            repo.deleteByIdAndUserDetailsId(id, owner.getUserDetails().getId());
        }
        repo.deleteByIdAndProductUserId(id, owner.getId());
    }
}
