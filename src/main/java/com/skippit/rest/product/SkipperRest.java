package com.skippit.rest.product;

import com.skippit.dto.product.skipper.SkipperProfileResponse;
import com.skippit.dto.product.skipper.UserInfoDto;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.product.skipper.SkipperService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;


@RestController
@RequestMapping(value = "/api/product/crew")
public class SkipperRest {
    private final SkipperService crewService;

    public SkipperRest(SkipperService crewService) {
        this.crewService = crewService;
    }

    @GetMapping(value = "/{id}")
    public SkipperProfileResponse get(@CurrentUser AuthUser user, @PathVariable Long id) {
        return crewService.findProfileVisibleTo(user, id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping(value = "/{id}/me-info")
    public UserInfoDto getMeInfo(@CurrentUser AuthUser user, @PathVariable Long id) {
        return UserInfoDto.builder()
                .isOwner(crewService.isOwner(user, id))
                .build();
    }
}
