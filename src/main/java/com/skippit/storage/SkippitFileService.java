package com.skippit.storage;

import com.skippit.common.AbstractService;
import com.skippit.common.Status;
import com.skippit.product.ProductType;
import com.skippit.user.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SkippitFileService extends AbstractService<SkippitFile, SkippitFileRepository> {
    public SkippitFileService(SkippitFileRepository repo) {
        super(repo);
    }

    public List<SkippitFile> findIdPhotos(Long productId) {
        return repo.findAllByProductIdAndUploadTypeAndStatusOrderById(productId, UploadType.IDENTITY_CARD, Status.HIDDEN);
    }

    public void submitIdPhotos(Long productId, List<SkippitFile> photos) {
        repo.findAllByProductIdAndUploadTypeAndStatusNotOrderById(productId, UploadType.IDENTITY_CARD, Status.DELETED)
                .forEach(file -> file.setStatus(Status.DELETED));
        photos.forEach(photo -> photo.setStatus(Status.HIDDEN));
        save(photos);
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
