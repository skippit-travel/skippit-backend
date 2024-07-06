package com.skippit.service.area;

import com.skippit.model.area.AreaGroup;
import com.skippit.repository.area.AreaGroupRepository;
import com.skippit.service.AbstractService;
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
	public static final String SPRING_KEY = "com.skippit.service.area.AreaGroupService";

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
