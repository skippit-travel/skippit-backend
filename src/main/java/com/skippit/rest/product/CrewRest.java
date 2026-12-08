package com.skippit.rest.product;

import com.skippit.dto.product.crew.CrewProfileResponse;
import com.skippit.dto.product.crew.UserInfoDto;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.product.crew.CrewService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;


@RestController
@RequestMapping(value = "/api/product/crew")
public class CrewRest {
    private final CrewService crewService;

    public CrewRest(CrewService crewService) {
        this.crewService = crewService;
    }

    @GetMapping(value = "/{id}")
    public CrewProfileResponse get(@CurrentUser AuthUser user, @PathVariable Long id) {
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
