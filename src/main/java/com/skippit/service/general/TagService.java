package com.skippit.service.general;

import com.skippit.model.general.Tag;
import com.skippit.repository.general.TagRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author TnT
 */
@Service(TagService.SPRING_KEY)
public class TagService extends AbstractService<Tag, TagRepository> {
	public static final String SPRING_KEY = "com.skippit.service.general.TagService";

	/**
	 * Constructor
	 *
	 * @param repo TagRepository
	 */
	@Autowired
	public TagService(TagRepository repo) {
		super(repo);
	}
}
