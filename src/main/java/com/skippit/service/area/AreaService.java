package com.skippit.service.area;

import com.skippit.model.area.Area;
import com.skippit.repository.area.AreaRepository;
import com.skippit.service.AbstractService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AreaService extends AbstractService<Area, AreaRepository> {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    public AreaService(AreaRepository repo) {
        super(repo);
    }
}
