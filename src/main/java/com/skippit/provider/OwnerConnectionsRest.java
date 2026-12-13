package com.skippit.provider;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/business/yacht-connections")
public class OwnerConnectionsRest {
    private final ProviderGrantService grantService;
    private final OwnerImportService importService;

    public OwnerConnectionsRest(ProviderGrantService grantService, OwnerImportService importService) {
        this.grantService = grantService;
        this.importService = importService;
    }

    @GetMapping("/providers")
    public List<OwnerProviderResponse> providers() {
        return grantService.providers();
    }

    @GetMapping
    public List<OwnerGrantResponse> list(@CurrentUser AuthUser user) {
        return grantService.findForOwner(user.getId());
    }

    @PostMapping
    public OwnerGrantResponse request(@CurrentUser AuthUser user, @RequestBody @Valid OwnerGrantRequestDto dto) {
        return grantService.request(user.getId(), dto);
    }

    @PostMapping("/{grantId}/consent")
    public OwnerGrantResponse consent(@CurrentUser AuthUser user, @PathVariable Long grantId) {
        return grantService.consent(user.getId(), grantId);
    }

    @PostMapping("/{grantId}/disconnect")
    public OwnerGrantResponse disconnect(@CurrentUser AuthUser user, @PathVariable Long grantId) {
        return grantService.disconnect(user.getId(), grantId);
    }

    @GetMapping("/{grantId}/preview")
    public OwnerImportPreviewResponse preview(@CurrentUser AuthUser user, @PathVariable Long grantId) {
        return importService.preview(user.getId(), grantId);
    }

    @PostMapping("/{grantId}/imports")
    public OwnerImportResponse commit(@CurrentUser AuthUser user, @PathVariable Long grantId, @RequestBody @Valid OwnerImportDto dto) {
        return importService.commit(user.getId(), grantId, dto);
    }
}
