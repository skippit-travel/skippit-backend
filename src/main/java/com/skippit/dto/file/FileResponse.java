package com.skippit.dto.file;

import com.skippit.model.file.SkippitFile;
import com.skippit.service.file.storage.MediaUrls;

public sealed interface FileResponse permits ImageResponse, DocResponse, PlainFileResponse {
    static FileResponse from(SkippitFile file, MediaUrls mediaUrls) {
        if (file == null) return null;
        if (SkippitFile.getImagesTypes().contains(file.getContentType())) {
            return ImageResponse.from(file, mediaUrls);
        }
        if (SkippitFile.getDocumentTypes().contains(file.getContentType())) {
            return DocResponse.from(file, mediaUrls);
        }
        return PlainFileResponse.from(file);
    }
}
