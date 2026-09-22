package com.skippit.service.file.storage;

import org.springframework.stereotype.Component;
import java.net.URI;

@Component
public class MediaUrls {
    private static String publicUrl;

    public MediaUrls(StorageProperties properties) {
        String value = properties.getPublicUrl();
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("skippit.storage.public-url is required");
        }
        URI uri = URI.create(value);
        if (!("https".equals(uri.getScheme()) || "http".equals(uri.getScheme()))
                || uri.getHost() == null || uri.getQuery() != null || uri.getFragment() != null
                || uri.getUserInfo() != null) {
            throw new IllegalArgumentException("skippit.storage.public-url must be an absolute HTTP(S) base URL");
        }
        publicUrl = value.replaceAll("/+$", "");
    }

    public static String url(String key) {
        if (publicUrl == null) throw new IllegalStateException("Media URL configuration is not initialized");
        return publicUrl + "/" + key;
    }
}
