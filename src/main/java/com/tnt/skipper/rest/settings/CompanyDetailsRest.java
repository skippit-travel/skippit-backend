package com.tnt.skipper.rest.settings;

import com.tnt.skipper.dto.settings.CompanyDetailsDto;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.settings.CompanyDetailsService;
import com.tnt.skipper.transform.settings.TransformCompanyDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/settings/company")
public class CompanyDetailsRest {
    public final CompanyDetailsService companyDetailsService;

    @Autowired
    public CompanyDetailsRest(CompanyDetailsService companyDetailsService) {
        this.companyDetailsService = companyDetailsService;
    }

    @GetMapping
    public ResponseEntity<CompanyDetailsDto> get(@CurrentUser AuthUser user) {
        return companyDetailsService
            .findAllByUserId(user.getId())
            .map(TransformCompanyDetails::toDto)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());

    }

    @PostMapping
    public ResponseEntity<CompanyDetailsDto> post(@CurrentUser AuthUser user, @RequestBody @Validated CompanyDetailsDto dto) {
        if (dto.getId() != null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }
        CompanyDetailsDto company = companyDetailsService.createUpdate(user, dto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(company);
    }

    @PutMapping
    public ResponseEntity<CompanyDetailsDto> put(@CurrentUser AuthUser user, @RequestBody @Validated CompanyDetailsDto dto) {
        CompanyDetailsDto company = companyDetailsService.createUpdate(user, dto);
        return ResponseEntity
                .ok(company);
    }

    @DeleteMapping
    public ResponseEntity<Serializable> delete(@CurrentUser AuthUser user) {
        companyDetailsService.deleteByUser(user.getId());
        return ResponseEntity
                .ok()
                .build();
    }
}
