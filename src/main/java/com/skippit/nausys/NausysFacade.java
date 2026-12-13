package com.skippit.nausys;

import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.nausys.dto.*;
import com.skippit.provider.ImportMode;
import com.skippit.provider.ImportRequest;
import com.skippit.provider.ProviderConnection;
import com.skippit.provider.ProviderConnectionService;
import com.skippit.provider.ProviderType;
import com.skippit.yacht.ListingManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

@Service
public class NausysFacade {
    private final Logger logger = LoggerFactory.getLogger(NausysFacade.class);

    private final NausysClient nausysClient;
    private final NausysSyncService nausysSyncService;
    private final CatalogueSyncService catalogueSyncService;
    private final NausysCatalogue nausysCatalogue;
    private final ProviderConnectionService connectionService;
    private final ReservationSyncService reservationSyncService;

    public NausysFacade(
            NausysClient nausysClient,
            NausysSyncService nausysSyncService,
            CatalogueSyncService catalogueSyncService,
            NausysCatalogue nausysCatalogue,
            ProviderConnectionService connectionService,
            ReservationSyncService reservationSyncService
    ) {
        this.nausysClient = nausysClient;
        this.nausysSyncService = nausysSyncService;
        this.catalogueSyncService = catalogueSyncService;
        this.nausysCatalogue = nausysCatalogue;
        this.connectionService = connectionService;
        this.reservationSyncService = reservationSyncService;
    }

    public synchronized NausysSync syncYachts() {
        for (ProviderConnection connection : readableConnections()) {
            ListingManager manager = connection.getOwner() == null ? ListingManager.SKIPPIT : ListingManager.OWNER;
            nausysCatalogue.importYachts(connection, new ImportRequest(ImportMode.SYNC, manager, connection.getOwner(), null));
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
        for (ProviderConnection connection : readableConnections()) {
            LocalDateTime readAt = LocalDateTime.now();
            String failure = null;
            for (CompanySeason season : reservationSyncService.findSeasons(connection.getId(), today)) {
                try {
                    reservationSyncService.replaceReservations(connection, season.companyId(), fetchOccupancy(season, today));
                }
                catch (RuntimeException e) {
                    logger.error("Could not read the reservations of charter company {} through connection {}", season.companyId(), connection.getId(), e);
                    failure = "Could not read the reservations of charter company " + season.companyId();
                }
            }
            if (failure == null) {
                connectionService.recordSuccess(connection.getId(), readAt);
            }
            else {
                connectionService.recordFailure(connection.getId(), failure);
                failed = true;
            }
        }
        if (failed) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Nausys did not give the reservations of every charter company");
        }

        logger.info("Finished reservations sync");
        return nausysSyncService.logReservationsSync();
    }

    private List<ProviderConnection> readableConnections() {
        List<ProviderConnection> readable = new ArrayList<>();
        for (ProviderConnection connection : connectionService.findSyncing(ProviderType.NAUSYS)) {
            if (NausysCatalogue.ACCOUNT.equals(connection.getAccount())) {
                readable.add(connection);
            }
            else {
                connectionService.recordFailure(connection.getId(), "Only the configured Nausys account can be read");
            }
        }
        return readable;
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
