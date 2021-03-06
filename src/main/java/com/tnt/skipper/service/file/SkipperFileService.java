package com.tnt.skipper.service.file;

import com.tnt.skipper.model.file.SkipperFile;
import com.tnt.skipper.repository.file.SkipperFileRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(SkipperFileService.SPRING_KEY)
public class SkipperFileService extends AbstractService<SkipperFile, SkipperFileRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.file.SkipperFileService";

	/**
	 * Constructor
	 *
	 * @param repo SkipperFileRepository
	 */
	@Autowired
	public SkipperFileService(SkipperFileRepository repo) {
		super(repo);
	}
}
