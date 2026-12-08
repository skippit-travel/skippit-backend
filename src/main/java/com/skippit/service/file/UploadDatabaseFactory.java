package com.skippit.service.file;

import com.skippit.model.file.UploadType;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class UploadDatabaseFactory {
    private static final Map<UploadType, UploadDatabaseService> cache = new EnumMap<>(UploadType.class);

    private UploadDatabaseFactory(List<UploadDatabaseService> services) {
        for ( UploadDatabaseService service : services ) {
            service.getUploadTypes()
                    .forEach(type -> cache.put(type, service));
        }
    }

    public static UploadDatabaseService get(UploadType type) {
        return cache.get(type);
    }
}
