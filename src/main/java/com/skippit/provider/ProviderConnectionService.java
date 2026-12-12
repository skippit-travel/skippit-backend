package com.skippit.provider;

import com.skippit.common.AbstractService;
import com.skippit.common.Status;
import com.skippit.location.GeographyService;
import com.skippit.location.PlaceTree;
import com.skippit.user.User;
import com.skippit.user.UserService;
import com.skippit.yacht.ListingManager;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProviderConnectionService extends AbstractService<ProviderConnection, ProviderConnectionRepository> {
    @PersistenceContext
    private EntityManager entityManager;

    private final UserService userService;
    private final GeographyService geographyService;
    private final Map<ProviderType, CatalogueProvider> catalogues;

    public ProviderConnectionService(
            ProviderConnectionRepository repo,
            UserService userService,
            GeographyService geographyService,
            List<CatalogueProvider> catalogues
    ) {
        super(repo);
        this.userService = userService;
        this.geographyService = geographyService;
        this.catalogues = catalogues.stream().collect(Collectors.toMap(CatalogueProvider::type, Function.identity()));
    }

    @Transactional(readOnly = true)
    public List<AdminConnectionResponse> findAllForAdmin() {
        return repo.findAll().stream()
                .sorted((a, b) -> a.getId().compareTo(b.getId()))
                .map(AdminConnectionResponse::from)
                .toList();
    }

    public List<ProviderConnection> findSyncing(ProviderType provider) {
        return repo.findAllByProviderAndStatusAndCanSyncTrueOrderById(provider, Status.ACTIVE);
    }

    public AdminConnectionResponse create(AdminConnectionDto dto) {
        return AdminConnectionResponse.from(repo.save(copy(new ProviderConnection(), dto)));
    }

    public AdminConnectionResponse update(Long id, AdminConnectionDto dto) {
        ProviderConnection connection = require(id);
        if (connection.getProvider() != dto.provider()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A connection keeps its provider");
        }
        return AdminConnectionResponse.from(copy(connection, dto));
    }

    public void disable(Long id) {
        require(id).setStatus(Status.DISABLED);
    }

    public ProviderConnection require(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(Long id, String failure) {
        repo.findById(id).ifPresent(connection -> {
            if (connection.getFailure() == null) {
                connection.setFailedAt(LocalDateTime.now());
            }
            connection.setFailure(failure);
        });
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordSuccess(Long id, LocalDateTime readAt) {
        repo.findById(id).ifPresent(connection -> {
            connection.setFailure(null);
            connection.setFailedAt(null);
            connection.setReadAt(readAt);
        });
    }

    public List<ImportRunResponse> importYachts(Long id, ImportDto dto) {
        ProviderConnection connection = require(id);
        boolean permitted = dto.mode() == ImportMode.ONCE ? connection.isCanImport() : connection.isCanSync();
        if (connection.getStatus() != Status.ACTIVE || !permitted) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The connection does not permit this import");
        }
        if (connection.getProvider() != ProviderType.LOCAL && dto.yachts() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only owner-managed data is sent with the import");
        }
        User owner = owner(dto.manager(), dto.owner());
        PlaceTree tree = geographyService.tree();
        ImportRequest request = new ImportRequest(dto.mode(), dto.manager(), owner, dto.yachts() == null ? null : dto.yachts().stream()
                .map(yacht -> TransformLocalYacht.toSupplied(yacht, geographyService.requireOpenPoint(tree, yacht.departure()), entityManager))
                .toList());
        return catalogue(connection).importYachts(connection, request).stream().map(ImportRunResponse::from).toList();
    }

    public User owner(ListingManager manager, Long ownerId) {
        if (manager == ListingManager.SKIPPIT) {
            if (ownerId != null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A listing Skippit manages has no owner");
            return null;
        }
        if (ownerId == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An owner-managed listing needs its owner");
        return userService.findById(ownerId).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown owner"));
    }

    private CatalogueProvider catalogue(ProviderConnection connection) {
        CatalogueProvider catalogue = catalogues.get(connection.getProvider());
        if (catalogue == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The provider cannot import yachts");
        }
        return catalogue;
    }

    private ProviderConnection copy(ProviderConnection connection, AdminConnectionDto dto) {
        connection.setProvider(dto.provider());
        connection.setName(dto.name());
        connection.setAccount(dto.account());
        connection.setOwner(dto.owner() == null ? null : userService.findById(dto.owner())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown owner")));
        connection.setCanImport(dto.canImport());
        connection.setCanSync(dto.canSync());
        connection.setCanBook(dto.canBook());
        connection.setStatus(dto.status() == Status.ACTIVE ? Status.ACTIVE : Status.DISABLED);
        return connection;
    }
}
