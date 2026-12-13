package com.skippit.provider;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/admin/yacht-grants")
public class AdminProviderGrantsRest {
    private final ProviderGrantService grantService;

    public AdminProviderGrantsRest(ProviderGrantService grantService) {
        this.grantService = grantService;
    }

    @GetMapping
    public List<AdminGrantResponse> list() {
        return grantService.findAllForAdmin();
    }

    @PutMapping("/{grantId}")
    public AdminGrantResponse grant(@CurrentUser AuthUser user, @PathVariable Long grantId, @RequestBody @Valid AdminGrantDto dto) {
        return grantService.grant(grantId, dto, user.getId());
    }

    @PostMapping("/{grantId}/reject")
    public AdminGrantResponse reject(@CurrentUser AuthUser user, @PathVariable Long grantId, @RequestBody @Valid GrantReasonDto dto) {
        return grantService.reject(grantId, dto, user.getId());
    }

    @PostMapping("/{grantId}/revoke")
    public AdminGrantResponse revoke(@CurrentUser AuthUser user, @PathVariable Long grantId, @RequestBody @Valid GrantReasonDto dto) {
        return grantService.revoke(grantId, dto, user.getId());
    }

    @GetMapping("/catalogue/{connectionId}")
    public List<CatalogueBoatResponse> catalogue(@PathVariable Long connectionId) {
        return grantService.catalogue(connectionId);
    }
}
