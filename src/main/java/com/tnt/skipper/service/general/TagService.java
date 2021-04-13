package com.tnt.skipper.service.general;

import com.tnt.skipper.model.general.Tag;
import com.tnt.skipper.repository.general.TagRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author TnT
 */
@Service(TagService.SPRING_KEY)
public class TagService extends AbstractService<Tag, TagRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.general.TagService";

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
