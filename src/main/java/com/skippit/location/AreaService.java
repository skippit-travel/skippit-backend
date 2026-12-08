package com.skippit.location;

import com.skippit.common.AbstractService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AreaService extends AbstractService<Area, AreaRepository> {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    private final AreaGroupRepository areaGroupRepository;

    public AreaService(AreaRepository repo, AreaGroupRepository areaGroupRepository) {
        super(repo);
        this.areaGroupRepository = areaGroupRepository;
    }

    public Area create(Area area) {
        var areaGroup = areaGroupRepository.findById(area.getAreaGroup().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));
        area.setAreaGroup(areaGroup);
        return save(area);
    }
}
