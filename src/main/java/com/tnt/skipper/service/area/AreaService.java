package com.tnt.skipper.service.area;

import com.tnt.skipper.model.area.Area;
import com.tnt.skipper.repository.area.AreaRepository;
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
@Service(AreaService.SPRING_KEY)
public class AreaService extends AbstractService<Area, AreaRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.area.AreaService";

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
