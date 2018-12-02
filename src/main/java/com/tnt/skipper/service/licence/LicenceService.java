package com.tnt.skipper.service.licence;

import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.repository.licence.LicenceRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(LicenceService.SPRING_KEY)
public class LicenceService extends AbstractService<Licence, LicenceRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.licence.LicenceService";

    /**
     * Constructor
     *
     * @param repo
     */
    @Autowired
    public LicenceService(LicenceRepository repo) {
        super(repo);
    }
}
