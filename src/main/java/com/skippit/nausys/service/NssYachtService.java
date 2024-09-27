package com.skippit.nausys.service;

import com.skippit.nausys.model.*;
import com.skippit.nausys.repository.*;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.UnaryOperator;

@Service(NssYachtService.SPRING_KEY)
public class NssYachtService extends AbstractService<NssYacht, NssYachtRepository>  {
    public static final String SPRING_KEY = "com.skippit.nausys.service.NssYachtService";

    private final NssSailTypeRepository nssSailTypeRepository;
    private final NssYachtPriceRepository nssYachtPriceRepository;
    private final YachtSeasonRepository yachtSeasonRepository;
    private final NssSteeringTypeRepository nssSteeringTypeRepository;
    private final YachtServicePriceRepository yachtServicePriceRepository;
    private final NssYachtEquipmentAssocRepository nssYachtEquipmentAssocRepository;
    private final YachtAdditionalEquipmentPriceRepository yachtAdditionalEquipmentPriceRepository;

    /**
     * Constructor
     *
     * @param repo                                    Entity repository extending AbstractRepository
     * @param nssSailTypeRepository                   SailTypeRepository
     * @param nssYachtPriceRepository                 YachtSeasonRepository
     * @param yachtSeasonRepository                   YachtSeasonRepository
     * @param nssSteeringTypeRepository               SteeringTypeRepository
     * @param yachtServicePriceRepository             YachtEquipmentAssocRepository
     * @param nssYachtEquipmentAssocRepository           YachtEquipmentAssocRepository
     * @param yachtAdditionalEquipmentPriceRepository YachtAdditionalEquipmentPriceRepository
     */
    @Autowired
    protected NssYachtService(
            NssYachtRepository repo,
            NssSailTypeRepository nssSailTypeRepository,
            NssYachtPriceRepository nssYachtPriceRepository,
            YachtSeasonRepository yachtSeasonRepository,
            NssSteeringTypeRepository nssSteeringTypeRepository,
            YachtServicePriceRepository yachtServicePriceRepository,
            NssYachtEquipmentAssocRepository nssYachtEquipmentAssocRepository,
            YachtAdditionalEquipmentPriceRepository yachtAdditionalEquipmentPriceRepository
    ) {
        super(repo);
        this.nssSailTypeRepository = nssSailTypeRepository;
        this.nssYachtPriceRepository = nssYachtPriceRepository;
        this.yachtSeasonRepository = yachtSeasonRepository;
        this.nssSteeringTypeRepository = nssSteeringTypeRepository;
        this.yachtServicePriceRepository = yachtServicePriceRepository;
        this.nssYachtEquipmentAssocRepository = nssYachtEquipmentAssocRepository;
        this.yachtAdditionalEquipmentPriceRepository = yachtAdditionalEquipmentPriceRepository;
    }

    public List<NssYacht> saveYachts(List<NssYacht> nssYacht) {

        UnaryOperator<NssYacht> fetchSailTypeReference = yacht -> yacht.toBuilder()
            .sailType(yacht.getSailType().getId() != null
                ? nssSailTypeRepository.getReferenceById(yacht.getSailType().getId())
                : null
            ).build();

        UnaryOperator<NssYacht> fetchSteeringTypeReference = yacht -> yacht.toBuilder()
            .steeringType(yacht.getSteeringType().getId() != null
                ? nssSteeringTypeRepository.getReferenceById(yacht.getSteeringType().getId())
                : null
            ).build();

        return getRepo().saveAll(
            nssYacht.stream()
                .map(fetchSailTypeReference)
                .map(fetchSteeringTypeReference)
                .toList()
        );
    }

    public List<NssYachtEquipmentAssoc> saveEquipment(List<NssYachtEquipmentAssoc> equipmentAssocs) {
        return nssYachtEquipmentAssocRepository.saveAll(equipmentAssocs);
    }

    public List<YachtSeason> saveSeasons(List<YachtSeason> seasons) {
        return yachtSeasonRepository.saveAll(seasons);
    }

    public List<NssYachtPrice> savePrices(List<NssYachtPrice> prices) {
        return nssYachtPriceRepository.saveAll(prices);
    }

    public List<YachtServicePrice> saveServices(List<YachtServicePrice> services) {
        return yachtServicePriceRepository.saveAll(services);
    }

    public List<YachtAdditionalEquipmentPrice> saveAdditionalEquipment(List<YachtAdditionalEquipmentPrice> additionalEquipments) {
        return yachtAdditionalEquipmentPriceRepository.saveAll(additionalEquipments);
    }
}
