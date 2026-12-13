package com.skippit.provider;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/admin/yacht-connections")
public class AdminYachtConnectionsRest {
    private final ProviderConnectionService connectionService;

    public AdminYachtConnectionsRest(ProviderConnectionService connectionService) {
        this.connectionService = connectionService;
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
}
