package com.skippit.rest.admin;

import com.skippit.dto.location.AdminNausysLocationDto;
import com.skippit.nausys.service.NssLocationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/api/admin/nausys")
public class AdminNausysRest {
    private final NssLocationService nssLocationService;

    public AdminNausysRest(NssLocationService nssLocationService) {
        this.nssLocationService = nssLocationService;
    }

    @GetMapping("/locations")
    public ResponseEntity<List<AdminNausysLocationDto>> getLocationsMappings() {
        var nssLocations = nssLocationService.getAll()
                .stream()
                .map(location -> new AdminNausysLocationDto(location.getNausysId(), location.getName().getTextEN()))
                .toList();
        return ResponseEntity.ok(nssLocations);
    }
}
