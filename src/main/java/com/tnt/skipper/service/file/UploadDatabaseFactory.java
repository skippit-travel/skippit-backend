package com.tnt.skipper.service.file;

import com.tnt.skipper.model.file.UploadType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * @author TnT
 */
@Service(UploadDatabaseFactory.SPRING_KEY)
public class UploadDatabaseFactory {
	public static final String SPRING_KEY = "com.tnt.skipper.service.file.image.UploadDatabaseFactory";

	private static final Map<UploadType, UploadDatabaseService> cache = new EnumMap<>(UploadType.class);

	/**
	 * Constructor
	 *
	 * @param services List of available UploadDatabaseService
	 */
	@Autowired
	private UploadDatabaseFactory(List<UploadDatabaseService> services) {
		for ( UploadDatabaseService service : services ) {
			service.getUploadTypes()
					.forEach(type -> cache.put(type, service));
		}
	}

	/**
	 * Get UploadDatabaseService by content type
	 *
	 * @param type Upload type to get service
	 * @return Found UploadDatabaseService
	 */
	public static UploadDatabaseService get(UploadType type) {
		return cache.get(type);
	}
}
