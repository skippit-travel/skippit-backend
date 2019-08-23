package com.tnt.skipper.service.area;

import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.repository.area.AreaGroupRepository;
import com.tnt.skipper.service.AbstractService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(AreaGroupService.SPRING_KEY)
public class AreaGroupService extends AbstractService<AreaGroup, AreaGroupRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.area.AreaGroupService";

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	/**
	 * Constructor
	 *
	 * @param repo
	 */
	@Autowired
	public AreaGroupService(AreaGroupRepository repo) {
		super(repo);
	}
}
