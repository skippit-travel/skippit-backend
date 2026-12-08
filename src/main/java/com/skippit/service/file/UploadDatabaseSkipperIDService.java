package com.skippit.service.file;

import com.skippit.model.base.Status;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.service.product.crew.CrewService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class UploadDatabaseSkipperIDService implements UploadDatabaseService {
    private final CrewService crewService;
    private final SkippitFileService skippitFileService;

    public UploadDatabaseSkipperIDService(CrewService crewService, SkippitFileService skippitFileService) {
        this.crewService = crewService;
        this.skippitFileService = skippitFileService;
    }

    @Override
    public List<UploadType> getUploadTypes() {
        return Collections.singletonList(UploadType.IDENTITY_CARD);
    }

    @Override
    public SkippitFile writeToDatabase(
            Long owner,
            SkippitFile skippitFile
    ) {
        var skipper = crewService.findById(owner).orElse(null);

        skippitFile.setStatus(Status.HIDDEN);
        skippitFile.setProduct(skipper);

        return skippitFileService.save(skippitFile);
    }
}
