package com.skippit.service.file.storage;

import org.springframework.stereotype.Component;
import java.net.URI;

@Component
public class MediaUrls {
    private final String publicUrl;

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

    public String url(String key) {
        return publicUrl + "/" + key;
    }
}
