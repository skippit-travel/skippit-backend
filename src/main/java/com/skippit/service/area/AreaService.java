package com.skippit.service.area;

import com.skippit.model.area.Area;
import com.skippit.repository.area.AreaRepository;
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
@Service(AreaService.SPRING_KEY)
public class AreaService extends AbstractService<Area, AreaRepository> {
	public static final String SPRING_KEY = "com.skippit.service.area.AreaService";

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	/**
	 * Constructor
	 *
	 * @param repo
	 */
	@Autowired
	public AreaService(AreaRepository repo) {
		super(repo);
	}
}
