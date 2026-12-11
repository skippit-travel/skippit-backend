package com.skippit.nausys;

import com.skippit.availability.AvailabilityService;
import com.skippit.availability.CompanySeason;
import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.nausys.dto.*;
import com.skippit.product.BookingManagerSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

@Service
public class NausysFacade {
    private final Logger logger = LoggerFactory.getLogger(NausysFacade.class);

    private final NausysClient nausysClient;
    private final YachtSyncService yachtSyncService;
    private final NausysSyncService nausysSyncService;
    private final CatalogueSyncService catalogueSyncService;
    private final NssCharterCompanyService nssCharterCompanyService;
    private final AvailabilityService availabilityService;
    private final ReservationSyncService reservationSyncService;

    public NausysFacade(
            NausysClient nausysClient,
            YachtSyncService yachtSyncService,
            NausysSyncService nausysSyncService,
            CatalogueSyncService catalogueSyncService,
            NssCharterCompanyService nssCharterCompanyService,
            AvailabilityService availabilityService,
            ReservationSyncService reservationSyncService
    ) {
        this.nausysClient = nausysClient;
        this.yachtSyncService = yachtSyncService;
        this.nausysSyncService = nausysSyncService;
        this.catalogueSyncService = catalogueSyncService;
        this.nssCharterCompanyService = nssCharterCompanyService;
        this.availabilityService = availabilityService;
        this.reservationSyncService = reservationSyncService;
    }

    public synchronized NausysSync syncYachts() {
        List<NAUSYS_RestCharterCompany> companies = fetch("charterCompanies", NAUSYS_RestCharterCompanyList.class, NAUSYS_RestCharterCompanyList::getCompanies);
        nssCharterCompanyService.saveCompanies(companies);
        for (NAUSYS_RestCharterCompany company : companies) {
            NAUSYS_RestYachtList yachtList = nausysClient.read("/catalogue/v6/yachts/{charterCompanyId}", NAUSYS_RestYachtList.class, company.getId());
            List<NAUSYS_RestYacht> yachts = yachtList == null || !"OK".equals(yachtList.getStatus()) ? null : yachtList.getYachts();
            if (yachts == null || yachts.isEmpty()) {
                logger.warn("Skipped charter company {}: Nausys returned no yachts for it", company.getId());
                continue;
            }
            yachtSyncService.syncYachts(company.getId(), yachts);
        }

        logger.info("Finished yachts sync");
        return nausysSyncService.logYachtsSync();
    }

    public NausysSync syncCommons() {
        sync("locations", NAUSYS_RestLocationList.class, NAUSYS_RestLocationList::getLocations, catalogueSyncService::syncLocations);
        sync("sailTypes", NAUSYS_RestSailTypeList.class, NAUSYS_RestSailTypeList::getSailTypes, catalogueSyncService::syncSailTypes);
        sync("steeringTypes", NAUSYS_RestSteeringTypeList.class, NAUSYS_RestSteeringTypeList::getSteeringTypes, catalogueSyncService::syncSteeringTypes);
        sync("yachtCategories", NAUSYS_RestYachtCategoryList.class, NAUSYS_RestYachtCategoryList::getCategories, catalogueSyncService::syncYachtCategories);
        sync("yachtBuilders", NAUSYS_RestYachtBuilderList.class, NAUSYS_RestYachtBuilderList::getBuilders, catalogueSyncService::syncYachtBuilders);
        sync("yachtModels", NAUSYS_RestYachtModelList.class, NAUSYS_RestYachtModelList::getModels, catalogueSyncService::syncYachtModels);
        sync("equipmentCategories", NAUSYS_RestEquipmentCategoryList.class, NAUSYS_RestEquipmentCategoryList::getEquipmentCategories, catalogueSyncService::syncEquipmentCategories);
        sync("equipment", NAUSYS_RestEquipmentList.class, NAUSYS_RestEquipmentList::getEquipment, catalogueSyncService::syncEquipment);

        logger.info("Finished commons sync");
        return nausysSyncService.logCommonsSync();
    }

    public synchronized NausysSync syncReservations() {
        LocalDate today = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
        boolean failed = false;
        for (CompanySeason season : availabilityService.findCompanySeasons(BookingManagerSource.NAUSYS, today)) {
            try {
                reservationSyncService.replaceReservations(season.companyId(), fetchOccupancy(season, today));
            }
            catch (ResponseStatusException | RestClientException e) {
                logger.error("Could not read the reservations of charter company {}", season.companyId(), e);
                failed = true;
            }
        }
        if (failed) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Nausys did not give the reservations of every charter company");
        }

        logger.info("Finished reservations sync");
        return nausysSyncService.logReservationsSync();
    }

    private List<NAUSYS_RestOccupancyReservation> fetchOccupancy(CompanySeason season, LocalDate today) {
        List<NAUSYS_RestOccupancyReservation> reservations = new ArrayList<>();
        for (int year = today.getYear(); year <= season.lastDate().getYear(); year++) {
            reservations.addAll(fetchFrom(
                    "/yachtReservation/v6/occupancy/{companyId}/{year}",
                    NAUSYS_RestOccupancy.class,
                    NAUSYS_RestOccupancy::getReservations,
                    season.companyId(),
                    year
            ));
        }
        return reservations;
    }

    public NausysSync sync(NausysSyncType type) {
        return switch (type) {
            case COMMONS -> syncCommons();
            case YACHTS -> syncYachts();
            case RESERVATIONS -> syncReservations();
        };
    }

    private <T extends NAUSYS_RestList, D> void sync(String path, Class<T> responseType, Function<T, List<D>> items, Consumer<List<D>> sync) {
        sync.accept(fetch(path, responseType, items));
        logger.info("Finished {} sync", path);
    }

    private <T extends NAUSYS_RestList, D> List<D> fetch(String path, Class<T> responseType, Function<T, List<D>> items) {
        return fetchFrom("/catalogue/v6/" + path, responseType, items);
    }

    private <T extends NAUSYS_RestList, D> List<D> fetchFrom(String path, Class<T> responseType, Function<T, List<D>> items, Object... uriVariables) {
        T response = nausysClient.read(path, responseType, uriVariables);
        String status = response == null ? "no answer" : response.getStatus();
        List<D> found = response == null ? null : items.apply(response);
        // the occupancy call answers without a status, so only a list tells its success
        if (!"OK".equals(status) && !(status == null && found != null)) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Nausys answered " + path + " with " + status);
        }
        return Optional.ofNullable(found).orElse(List.of());
    }
}
