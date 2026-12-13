package com.skippit.nausys;

import com.skippit.common.DateUtils;
import com.skippit.location.Place;
import com.skippit.nausys.dto.*;
import com.skippit.provider.CatalogueProvider;
import com.skippit.provider.ImportRequest;
import com.skippit.provider.ImportRun;
import com.skippit.provider.ProviderConnection;
import com.skippit.provider.ProviderType;
import com.skippit.provider.SuppliedYacht;
import com.skippit.provider.YachtImporter;
import com.skippit.yacht.Equipment;
import com.skippit.yacht.SailType;
import com.skippit.yacht.SteeringType;
import com.skippit.yacht.VesselEquipment;
import com.skippit.yacht.YachtImage;
import com.skippit.yacht.YachtModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class NausysCatalogue implements CatalogueProvider {
    static final String ACCOUNT = "default";

    private final Logger logger = LoggerFactory.getLogger(NausysCatalogue.class);

    private final NausysClient nausysClient;
    private final NausysMappings mappings;
    private final YachtImporter importer;

    public NausysCatalogue(NausysClient nausysClient, NausysMappings mappings, YachtImporter importer) {
        this.nausysClient = nausysClient;
        this.mappings = mappings;
        this.importer = importer;
    }

    @Override
    public ProviderType type() {
        return ProviderType.NAUSYS;
    }

    @Override
    public List<ImportRun> importYachts(ProviderConnection connection, ImportRequest request) {
        if (!ACCOUNT.equals(connection.getAccount())) {
            throw new ResponseStatusException(HttpStatus.FAILED_DEPENDENCY, "Only the configured Nausys account can be read");
        }
        NAUSYS_RestCharterCompanyList companyList = nausysClient.read("/catalogue/v6/charterCompanies", NAUSYS_RestCharterCompanyList.class);
        if (companyList == null || !"OK".equals(companyList.getStatus()) || companyList.getCompanies() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Nausys answered charterCompanies with " + (companyList == null ? "no answer" : companyList.getStatus()));
        }
        Mappings found = new Mappings(
                mappings.find(NausysMappings.YACHT_MODEL),
                mappings.find(NausysMappings.SAIL_TYPE),
                mappings.find(NausysMappings.STEERING_TYPE),
                mappings.find(NausysMappings.LOCATION),
                mappings.find(NausysMappings.EQUIPMENT)
        );
        List<ImportRun> runs = new ArrayList<>();
        for (NAUSYS_RestCharterCompany company : companyList.getCompanies()) {
            NAUSYS_RestYachtList yachtList = nausysClient.read("/catalogue/v6/yachts/{charterCompanyId}", NAUSYS_RestYachtList.class, company.getId());
            List<NAUSYS_RestYacht> yachts = yachtList == null || !"OK".equals(yachtList.getStatus()) ? null : yachtList.getYachts();
            if (yachts == null || yachts.isEmpty()) {
                logger.warn("Skipped charter company {}: Nausys returned no yachts for it", company.getId());
                continue;
            }
            SuppliedYacht.Operator operator = new SuppliedYacht.Operator(company.getId().toString(), company.getName(), company.getPhone(), company.getEmail());
            runs.add(importer.apply(connection, request, company.getId().toString(), yachts.stream()
                    .map(yacht -> toSupplied(yacht, operator, found))
                    .toList(), true));
        }
        return runs;
    }

    private record Mappings(
            Map<Long, YachtModel> models,
            Map<Long, SailType> sailTypes,
            Map<Long, SteeringType> steeringTypes,
            Map<Long, Place> locations,
            Map<Long, Equipment> equipment
    ) {}

    private static SuppliedYacht toSupplied(NAUSYS_RestYacht yacht, SuppliedYacht.Operator operator, Mappings mappings) {
        Map<Long, VesselEquipment> equipment = new LinkedHashMap<>();
        Objects.requireNonNullElse(yacht.getStandardYachtEquipment(), List.<NAUSYS_RestYachtEquipment>of()).forEach(item -> {
            Equipment mapped = mappings.equipment().get(item.getEquipmentId());
            if (mapped != null) equipment.put(mapped.getId(), new VesselEquipment(mapped, item.getQuantity()));
        });
        Place departure = mappings.locations().get(yacht.getLocationId());
        NAUSYS_RestYachtCheckInPeriod period = Objects.requireNonNullElse(yacht.getCheckInPeriods(), List.<NAUSYS_RestYachtCheckInPeriod>of()).stream()
                .findFirst()
                .orElse(null);
        return new SuppliedYacht(
                yacht.getId().toString(),
                operator,
                new SuppliedYacht.Specs(
                        yacht.getName() == null || yacht.getName().isBlank() ? "Yacht " + yacht.getId() : yacht.getName(),
                        mappings.models().get(yacht.getYachtModelId()),
                        mappings.sailTypes().get(yacht.getSailTypeId()),
                        mappings.steeringTypes().get(yacht.getSteeringTypeId()),
                        yacht.getDraft(),
                        yacht.getEnginePower(),
                        yacht.getGenoaTypeId(),
                        yacht.getFuelTank(),
                        yacht.getWaterTank(),
                        yacht.getWc(),
                        yacht.getCabins(),
                        yacht.getBerthsTotal(),
                        new ArrayList<>(equipment.values())
                ),
                yacht.getMaxPersons(),
                yacht.getMainPictureUrl(),
                Objects.requireNonNullElse(yacht.getPictures(), List.<NAUSYS_RestYachtPicture>of()).stream()
                        .map(picture -> YachtImage.builder()
                                .src(picture.getSrc())
                                .catalogPhoto(picture.getCatalogPhoto())
                                .layoutPicture(picture.getLayoutPicture())
                                .mainPicture(picture.getMainPicture())
                                .build())
                        .toList(),
                departure == null ? null : new SuppliedYacht.Schedule(
                        departure,
                        period == null ? null : period.getCheckInTime(),
                        period == null ? null : period.getCheckOutTime(),
                        new HashSet<>(period == null ? List.of() : period.getCheckInDays()),
                        new HashSet<>(period == null ? List.of() : period.getCheckOutDays())
                ),
                rates(yacht),
                true,
                null,
                null
        );
    }

    private static List<SuppliedYacht.Rate> rates(NAUSYS_RestYacht yacht) {
        return Objects.requireNonNullElse(yacht.getSeasonSpecificData(), List.<NAUSYS_RestYachtSeason>of()).stream()
                .flatMap(season -> Objects.requireNonNullElse(season.getPrices(), List.<NAUSYS_RestYachtPrice>of()).stream())
                // A DAILY price is set for exact days inside a WEEKLY period, so it must win: sort it last, the importer keeps the last
                .sorted(Comparator.comparing(price -> "DAILY".equals(price.getType())))
                .flatMap(price -> DateUtils.getDateRangeInclusive(price.getDateFrom(), price.getDateTo()).stream()
                        .map(date -> new SuppliedYacht.Rate(date, amount(price), Objects.requireNonNullElse(price.getCurrency(), YachtImporter.CURRENCY))))
                .toList();
    }

    private static int amount(NAUSYS_RestYachtPrice price) {
        return "WEEKLY".equals(price.getType()) ? Math.round(price.getPrice() * 100 / 7) : Math.round(price.getPrice() * 100);
    }
}
