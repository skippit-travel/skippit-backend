package com.skippit.yacht;

import com.skippit.storage.ImageResponse;
import com.skippit.storage.MediaUrls;
import com.skippit.storage.SkippitFile;
import com.skippit.storage.UploadType;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class YachtPhotos {
    private YachtPhotos() {}

    public static List<ImageResponse> all(Yacht yacht, MediaUrls mediaUrls) {
        return Stream.concat(
                uploaded(yacht).map(file -> ImageResponse.from(file, mediaUrls)),
                yacht.getImages().stream().map(image -> ImageResponse.remote(image.getSrc()))
        ).toList();
    }

    public static ImageResponse main(Yacht yacht, MediaUrls mediaUrls) {
        return uploaded(yacht).findFirst()
                .map(file -> ImageResponse.from(file, mediaUrls))
                .orElseGet(() -> yacht.getMainImage() == null ? null : ImageResponse.remote(yacht.getMainImage()));
    }

    public static Stream<SkippitFile> uploaded(Yacht yacht) {
        return yacht.getFiles().stream()
                .filter(file -> file.getUploadType() == UploadType.GALLERY && SkippitFile.getImagesTypes().contains(file.getContentType()))
                .sorted(Comparator.comparing(SkippitFile::getPosition, Comparator.nullsLast(Comparator.naturalOrder())).thenComparing(SkippitFile::getId));
    }
}
