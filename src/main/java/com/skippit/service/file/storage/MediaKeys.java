package com.skippit.service.file.storage;

import com.skippit.model.file.SkippitFile;
import java.util.Arrays;
import java.util.List;

public final class MediaKeys {
    private MediaKeys() {}

    public static String key(String filename, SkippitFile.ContentType type, SkippitFile.SIZE size) {
        if (filename == null || !filename.matches("[a-zA-Z0-9-]{3,}")) {
            throw new IllegalArgumentException("Invalid media filename");
        }
        boolean image = SkippitFile.getImagesTypes().contains(type);
        String suffix = image && size != null && size.getWidth() != null ? "--" + size.getWidth() : "";
        return (image ? "images/" : "docs/") + filename.charAt(0) + "/" + filename.charAt(1) + "/"
                + filename.charAt(2) + "/" + filename + suffix + type.getExtension();
    }

    public static List<String> keys(String filename, SkippitFile.ContentType type) {
        if (!SkippitFile.getImagesTypes().contains(type)) {
            return List.of(key(filename, type, SkippitFile.SIZE.ORIGINAL));
        }
        return Arrays.stream(SkippitFile.SIZE.values()).map(size -> key(filename, type, size)).toList();
    }
}
