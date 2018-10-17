package com.tnt.skipper.service.language;

import com.tnt.skipper.model.language.BusinessAccountLanguageAssoc;
import com.tnt.skipper.repository.language.BusinessAccountLanguageAssocRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 *
 * @author Tnt
 *
 */
@Service(BusinessAccountLanguageAssocService.SPRING_KEY)
public class BusinessAccountLanguageAssocService extends AbstractService<BusinessAccountLanguageAssoc, BusinessAccountLanguageAssocRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.language.BusinessAccountLanguageAssocService";

    /**
     * Constructor
     *
     * @param repo
     */
    @Autowired
    public BusinessAccountLanguageAssocService(BusinessAccountLanguageAssocRepository repo) {
        super(repo);
    }
}
