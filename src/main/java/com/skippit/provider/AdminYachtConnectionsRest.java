package com.skippit.provider;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/admin/yacht-connections")
public class AdminYachtConnectionsRest {
    private final ProviderConnectionService connectionService;
    private final ConnectionHealthService healthService;

    public AdminYachtConnectionsRest(ProviderConnectionService connectionService, ConnectionHealthService healthService) {
        this.connectionService = connectionService;
        this.healthService = healthService;
    }

    @GetMapping
    public List<AdminConnectionResponse> get() {
        return connectionService.findAllForAdmin();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminConnectionResponse post(@RequestBody @Valid AdminConnectionDto dto) {
        return connectionService.create(dto);
    }

    @PutMapping("/{connectionId}")
    public AdminConnectionResponse put(@PathVariable Long connectionId, @RequestBody @Valid AdminConnectionDto dto) {
        return connectionService.update(connectionId, dto);
    }

    @DeleteMapping("/{connectionId}")
    public void delete(@PathVariable Long connectionId) {
        connectionService.disable(connectionId);
    }

    @PostMapping("/{connectionId}/imports")
    public List<ImportRunResponse> importYachts(@PathVariable Long connectionId, @RequestBody @Valid ImportDto dto) {
        return connectionService.importYachts(connectionId, dto);
    }

    @GetMapping("/{connectionId}/health")
    public ConnectionHealthResponse health(@PathVariable Long connectionId) {
        return healthService.health(connectionId);
    }

    @GetMapping("/{connectionId}/records")
    public List<SupplierRecordResponse> records(@PathVariable Long connectionId, @RequestParam(required = false) String outcome) {
        return healthService.records(connectionId, outcome);
    }

    @PostMapping("/{connectionId}/reprocess")
    public List<ImportRunResponse> reprocess(@PathVariable Long connectionId) {
        return connectionService.reprocess(connectionId);
    }

    @PostMapping("/{connectionId}/occupancy")
    public ConnectionHealthResponse refreshOccupancy(@PathVariable Long connectionId) {
        connectionService.refreshOccupancy(connectionId);
        return healthService.health(connectionId);
    }

    @PostMapping("/{connectionId}/scopes/{scopeId}/retry")
    public List<ImportRunResponse> retryScope(@PathVariable Long connectionId, @PathVariable Long scopeId) {
        return connectionService.retry(connectionId, scopeId);
    }

    @PostMapping("/{connectionId}/scopes/{scopeId}/accept-loss")
    public ConnectionHealthResponse acceptLoss(@PathVariable Long connectionId, @PathVariable Long scopeId) {
        connectionService.acceptLoss(connectionId, scopeId);
        return healthService.health(connectionId);
    }
}
