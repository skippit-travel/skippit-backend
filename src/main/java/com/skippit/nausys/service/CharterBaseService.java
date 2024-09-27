package com.skippit.nausys.service;

import com.skippit.nausys.model.CharterBase;
import com.skippit.nausys.repository.CharterBaseRepository;
import com.skippit.nausys.repository.CharterCompanyRepository;
import com.skippit.nausys.repository.NssLocationRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.UnaryOperator;

@Service(CharterBaseService.SPRING_KEY)
public class CharterBaseService extends AbstractService<CharterBase, CharterBaseRepository>  {
    public static final String SPRING_KEY = "com.skippit.nausys.service.CharterBaseService";

    private final NssLocationRepository nssLocationRepository;
    private final CharterCompanyRepository charterCompanyRepository;

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     * @param nssLocationRepository LocationRepository
     * @param charterCompanyRepository CharterCompanyRepository
     */
    @Autowired
    protected CharterBaseService(
            CharterBaseRepository repo,
            NssLocationRepository nssLocationRepository,
            CharterCompanyRepository charterCompanyRepository
    ) {
        super(repo);
        this.nssLocationRepository = nssLocationRepository;
        this.charterCompanyRepository = charterCompanyRepository;
    }

    public List<CharterBase> save(List<CharterBase> bases) {

        UnaryOperator<CharterBase> fetchReferences = base -> base.toBuilder()
                .location(nssLocationRepository.getReferenceById(base.getLocation().getId()))
                .company(charterCompanyRepository.getReferenceById(base.getCompany().getId()))
                .build();

        return getRepo().saveAll(
                bases.stream()
                .map(fetchReferences)
                .toList()
        );
    }
}
