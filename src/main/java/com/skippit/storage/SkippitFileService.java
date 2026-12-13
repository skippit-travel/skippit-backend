package com.skippit.storage;

import com.skippit.common.AbstractService;
import com.skippit.common.Status;
import com.skippit.product.ProductType;
import com.skippit.user.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class SkippitFileService extends AbstractService<SkippitFile, SkippitFileRepository> {
    public SkippitFileService(SkippitFileRepository repo) {
        super(repo);
    }

    public List<SkippitFile> findIdPhotos(Long productId) {
        return repo.findAllByProductIdAndUploadTypeAndStatusNotOrderById(productId, UploadType.IDENTITY_CARD, Status.DELETED);
    }

    public void retireIdPhotosExcept(Long productId, Set<Long> keptIds) {
        findIdPhotos(productId).stream()
                .filter(file -> !keptIds.contains(file.getId()))
                .forEach(file -> file.setStatus(Status.DELETED));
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
        repo.deleteByIdAndProductUserIdAndProductDiscriminatorNot(id, owner.getId(), ProductType.YACHT);
    }
}
