package com.tnt.skipper.service.product;

import com.tnt.skipper.model.product.CharterCompany;
import com.tnt.skipper.repository.product.CharterCompanyRepository;
import com.tnt.skipper.repository.product.CountryRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service(CharterCompanyService.SPRING_KEY)
public class CharterCompanyService extends AbstractService<CharterCompany, CharterCompanyRepository>  {
    public static final String SPRING_KEY = "com.tnt.skipper.service.product.CharterCompanyService";

    private final CountryRepository countryRepository;

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     * @param countryRepository CountryRepository
     */
    @Autowired
    protected CharterCompanyService(CharterCompanyRepository repo, CountryRepository countryRepository) {
        super(repo);
        this.countryRepository = countryRepository;
    }

    public List<CharterCompany> save(List<CharterCompany> companies) {
        return getRepo().saveAll(
            companies.stream()
                .peek(company -> company.setCountry(countryRepository.getReferenceById(company.getCountry().getId())))
                .toList()
        );
    }
}
