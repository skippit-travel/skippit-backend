package com.skippit.yacht;

import com.skippit.security.utils.CurrentUser;
import com.skippit.security.model.AuthUser;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/admin/yachts")
public class AdminYachtsRest {
    private final YachtListingService listingService;

    public AdminYachtsRest(YachtListingService listingService) {
        this.listingService = listingService;
    }

    @GetMapping
    public List<AdminYachtResponse> get() {
        return listingService.findAllForAdmin();
    }

    @PutMapping("/{yachtId}")
    public AdminYachtResponse put(@PathVariable Long yachtId, @RequestBody @Valid AdminYachtDto dto) {
        return listingService.update(yachtId, dto);
    }

    @PostMapping("/{yachtId}/references")
    public AdminYachtResponse link(@PathVariable Long yachtId, @RequestBody @Valid AdminYachtReferenceDto dto) {
        return listingService.link(yachtId, dto);
    }

    @PostMapping("/{yachtId}/resume")
    public AdminYachtResponse resume(@CurrentUser AuthUser authUser, @PathVariable Long yachtId, @RequestBody @Valid ResumeYachtDto dto) {
        return listingService.resume(yachtId, dto, authUser.getId());
    }
}
