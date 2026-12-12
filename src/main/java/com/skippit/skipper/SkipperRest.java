package com.skippit.skipper;

import com.skippit.location.PlaceResponse;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.user.UserInfoDto;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping(value = "/api/product/crew")
public class SkipperRest {
    private final SkipperService skipperService;

    public SkipperRest(SkipperService skipperService) {
        this.skipperService = skipperService;
    }

    @GetMapping(value = "/{id}")
    public SkipperProfileResponse get(
            @CurrentUser AuthUser user,
            @PathVariable Long id,
            @RequestParam(defaultValue = "en") Locale locale
    ) {
        return skipperService.findProfileVisibleTo(user, id, locale)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping(value = "/{id}/departures")
    public List<PlaceResponse> getDepartures(
            @PathVariable Long id,
            @RequestParam(required = false) String within,
            @RequestParam(defaultValue = "en") Locale locale
    ) {
        return skipperService.findDepartures(id, within, locale);
    }

    @GetMapping(value = "/{id}/me-info")
    public UserInfoDto getMeInfo(@CurrentUser AuthUser user, @PathVariable Long id) {
        return UserInfoDto.builder()
                .isOwner(skipperService.isOwner(user, id))
                .build();
    }
}
