package com.skippit.service.file;

import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class UploadDatabaseGenericService implements UploadDatabaseService {
    private final SkippitFileService skippitFileService;

    public UploadDatabaseGenericService(SkippitFileService skippitFileService) {
        this.skippitFileService = skippitFileService;
    }

    @Override
    public List<UploadType> getUploadTypes() {
        return Collections.singletonList(UploadType.COMPANY_LOGO);
    }

    @Override
    public SkippitFile writeToDatabase(
            Long owner,
            SkippitFile skippitFile
    ) {
        return skippitFileService.save(skippitFile);
    }
}
