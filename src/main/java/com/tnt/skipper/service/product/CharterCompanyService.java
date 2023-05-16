package com.tnt.skipper.service.product;

import com.tnt.skipper.model.product.CharterCompany;
import com.tnt.skipper.repository.product.CharterCompanyRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service(CharterCompanyService.SPRING_KEY)
public class CharterCompanyService extends AbstractService<CharterCompany, CharterCompanyRepository>  {
    public static final String SPRING_KEY = "com.tnt.skipper.service.product.CharterCompanyService";

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     */
    @Autowired
    protected CharterCompanyService(CharterCompanyRepository repo) {
        super(repo);
    }
}
