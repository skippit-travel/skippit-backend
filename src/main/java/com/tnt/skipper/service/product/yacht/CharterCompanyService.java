package com.tnt.skipper.service.product.yacht;

import com.tnt.skipper.model.product.yacht.CharterCompany;
import com.tnt.skipper.repository.product.yacht.CharterCompanyRepository;
import com.tnt.skipper.repository.product.yacht.CountryRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.UnaryOperator;

@Service(CharterCompanyService.SPRING_KEY)
public class CharterCompanyService extends AbstractService<CharterCompany, CharterCompanyRepository>  {
    public static final String SPRING_KEY = "com.tnt.skipper.service.product.yacht.CharterCompanyService";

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

        UnaryOperator<CharterCompany> fetchReferences = company -> company.toBuilder()
                .country(countryRepository.getReferenceById(company.getCountry().getId()))
                .build();

        return getRepo().saveAll(
            companies.stream()
                .map(fetchReferences)
                .toList()
        );
    }
}
