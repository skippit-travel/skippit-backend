package com.skippit.service.area;

import com.skippit.model.area.AreaGroup;
import com.skippit.repository.area.AreaGroupRepository;
import com.skippit.service.AbstractService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AreaGroupService extends AbstractService<AreaGroup, AreaGroupRepository> {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    public AreaGroupService(AreaGroupRepository repo) {
        super(repo);
    }
}
