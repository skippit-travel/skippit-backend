package com.skippit.nausys;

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
    public List<AdminNausysLocationDto> getLocationsMappings() {
        return nssLocationService.findAllForAdmin();
    }
}
