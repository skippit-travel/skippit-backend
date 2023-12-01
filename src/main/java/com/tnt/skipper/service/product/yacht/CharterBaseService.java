package com.tnt.skipper.service.product.yacht;

import com.tnt.skipper.model.product.yacht.CharterBase;
import com.tnt.skipper.repository.product.yacht.CharterBaseRepository;
import com.tnt.skipper.repository.product.yacht.CharterCompanyRepository;
import com.tnt.skipper.repository.product.yacht.LocationRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.UnaryOperator;

@Service(CharterBaseService.SPRING_KEY)
public class CharterBaseService extends AbstractService<CharterBase, CharterBaseRepository>  {
    public static final String SPRING_KEY = "com.tnt.skipper.service.product.yacht.CharterBaseService";

    private final LocationRepository locationRepository;
    private final CharterCompanyRepository charterCompanyRepository;

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     * @param locationRepository LocationRepository
     * @param charterCompanyRepository CharterCompanyRepository
     */
    @Autowired
    protected CharterBaseService(
            CharterBaseRepository repo,
            LocationRepository locationRepository,
            CharterCompanyRepository charterCompanyRepository
    ) {
        super(repo);
        this.locationRepository = locationRepository;
        this.charterCompanyRepository = charterCompanyRepository;
    }

    public List<CharterBase> save(List<CharterBase> bases) {

        UnaryOperator<CharterBase> fetchReferences = base -> base.toBuilder()
                .location(locationRepository.getReferenceById(base.getLocation().getId()))
                .company(charterCompanyRepository.getReferenceById(base.getCompany().getId()))
                .build();

        return getRepo().saveAll(
                bases.stream()
                .map(fetchReferences)
                .toList()
        );
    }
}
