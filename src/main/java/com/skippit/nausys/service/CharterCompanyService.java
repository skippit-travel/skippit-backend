package com.skippit.nausys.service;

import com.skippit.nausys.model.CharterCompany;
import com.skippit.nausys.repository.CharterCompanyRepository;
import com.skippit.nausys.repository.NssCountryRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.UnaryOperator;

@Service(CharterCompanyService.SPRING_KEY)
public class CharterCompanyService extends AbstractService<CharterCompany, CharterCompanyRepository>  {
    public static final String SPRING_KEY = "com.skippit.nausys.service.CharterCompanyService";

    private final NssCountryRepository nssCountryRepository;

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     * @param nssCountryRepository CountryRepository
     */
    @Autowired
    protected CharterCompanyService(CharterCompanyRepository repo, NssCountryRepository nssCountryRepository) {
        super(repo);
        this.nssCountryRepository = nssCountryRepository;
    }

    public List<CharterCompany> save(List<CharterCompany> companies) {

        UnaryOperator<CharterCompany> fetchReferences = company -> company.toBuilder()
                .country(nssCountryRepository.getReferenceById(company.getCountry().getId()))
                .build();

        return getRepo().saveAll(
            companies.stream()
                .map(fetchReferences)
                .toList()
        );
    }
}
