package com.tnt.skipper.service.location;

import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.model.location.WorkingArea;
import com.tnt.skipper.repository.licence.LicenceRepository;
import com.tnt.skipper.repository.location.WorkingAreaRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(WorkingAreaService.SPRING_KEY)
public class WorkingAreaService extends AbstractService<WorkingArea, WorkingAreaRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.location.WorkingAreaService";

    /**
     * Constructor
     *
     * @param repo
     */
    @Autowired
    public WorkingAreaService(WorkingAreaRepository repo) {
        super(repo);
    }
}
