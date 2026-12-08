package com.skippit.service.file;

import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.service.product.crew.CrewService;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class UploadDatabaseSkipperService implements UploadDatabaseService {
    private final CrewService crewService;
    private final SkippitFileService skippitFileService;

    public UploadDatabaseSkipperService(CrewService crewService, SkippitFileService skippitFileService) {
        this.crewService = crewService;
        this.skippitFileService = skippitFileService;
    }

    @Override
    public List<UploadType> getUploadTypes() {
        return Arrays.asList(
                UploadType.CV,
                UploadType.QUALIFICATION,
                UploadType.GALLERY
        );
    }

    @Override
    public SkippitFile writeToDatabase(
            Long owner,
            SkippitFile skippitFile
    ) {
        var skipper = crewService.findById(owner).orElse(null);

        skippitFile.setProduct(skipper);

        return skippitFileService.save(skippitFile);
    }
}
