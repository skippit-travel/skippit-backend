package com.skippit.storage;

import com.skippit.common.AbstractRepository;
import com.skippit.common.Status;
import com.skippit.product.ProductType;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SkippitFileRepository extends AbstractRepository<SkippitFile> {
    SkippitFile findOneByFilename(String filename);
    List<SkippitFile> findAllByProductIdAndUploadTypeAndStatusOrderById(Long skipperId, UploadType uploadType, Status status);
    List<SkippitFile> findAllByProductIdAndUploadTypeAndStatusNotOrderById(Long skipperId, UploadType uploadType, Status status);
    @Query("SELECT f.filename FROM SkippitFile f WHERE f.userDetails.id = :userDetailsId")
    List<String> findFilenamesByUserDetailsId(@Param("userDetailsId") Long userDetailsId);

    @Modifying
    @Query("DELETE FROM SkippitFile f WHERE f.userDetails.id = :userDetailsId")
    void deleteAllByUserDetailsId(@Param("userDetailsId") Long userDetailsId);
    void deleteByIdAndUserDetailsId(Long id, Long user);
    void deleteByIdAndProductUserIdAndProductDiscriminatorNot(Long id, Long user, ProductType discriminator);
}
