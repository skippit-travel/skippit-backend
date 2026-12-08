package com.skippit.location;

import com.skippit.common.AbstractService;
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
