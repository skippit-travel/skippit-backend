package com.tnt.skipper.service.file;

import com.tnt.skipper.model.file.SkippitFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * @author TnT
 */
@Service(UploadFactory.SPRING_KEY)
public class UploadFactory {
	public static final String SPRING_KEY = "com.tnt.skipper.service.file.UploadFactory";

	private static final Map<SkippitFile.ContentType, UploadService> cache = new EnumMap<>(SkippitFile.ContentType.class);

	/**
	 * Constructor
	 *
	 * @param services List of available UploadService
	 */
	@Autowired
	private UploadFactory(List<UploadService> services) {
		for ( UploadService service : services ) {
			service.getContentTypes()
					.forEach(type -> cache.put(type, service));
		}
	}

	/**
	 * Get UploadService by content type
	 *
	 * @param type Content type to get service
	 * @return Found UploadService
	 */
	public static UploadService get(SkippitFile.ContentType type) {
		return cache.get(type);
	}
}
