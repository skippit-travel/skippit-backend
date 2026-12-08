package com.skippit.rest.settings;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.file.IFileDto;
import com.skippit.dto.settings.CompanyDetailsDto;
import com.skippit.model.base.Status;
import com.skippit.model.settings.CompanyDetails;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.listing.SkippersListingFacade;
import com.skippit.service.settings.CompanyDetailsFacade;
import com.skippit.service.settings.CompanyDetailsService;
import com.skippit.transform.TransformFile;
import com.skippit.transform.settings.TransformCompanyDetails;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping(value = "/api/companies")
public class CompanyDetailsRest {
    private final MediaUrls mediaUrls;

    private final SkippersListingFacade skippersListingFacade;
    private final CompanyDetailsFacade companyDetailsFacade;
    private final CompanyDetailsService companyDetailsService;

    public CompanyDetailsRest(
            SkippersListingFacade skippersListingFacade,
            CompanyDetailsFacade companyDetailsFacade,
            CompanyDetailsService companyDetailsService
    , MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
        this.skippersListingFacade = skippersListingFacade;
        this.companyDetailsFacade = companyDetailsFacade;
        this.companyDetailsService = companyDetailsService;
    }

    @GetMapping
    public List<CompanyDetailsDto> get(@CurrentUser AuthUser user, @RequestParam(required = false) Status status) {
        return companyDetailsService
            .getAllForUser(user.getId(), status)
            .stream()
            .map(mediaItem -> TransformCompanyDetails.toDto(mediaItem, mediaUrls))
            .toList();
    }

    @GetMapping("/{id}")
    public CompanyDetailsDto get(@CurrentUser AuthUser user, @PathVariable Long id) {
        return companyDetailsService.findOneByIdAndUserId(id, user.getId())
                .map(mediaItem -> TransformCompanyDetails.toDto(mediaItem, mediaUrls))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{id}/name")
    public String getName(@CurrentUser AuthUser user, @PathVariable Long id) {
        return companyDetailsService.findOneByIdAndUserId(id, user.getId())
                .map(CompanyDetails::getName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompanyDetailsDto post(@CurrentUser AuthUser user, @RequestBody @Validated CompanyDetailsDto dto) {
        if (dto.getId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return companyDetailsService.createUpdate(user, dto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PutMapping
    public CompanyDetailsDto put(@CurrentUser AuthUser user, @RequestBody @Validated CompanyDetailsDto dto) {
        return companyDetailsService.createUpdate(user, dto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public void delete(@CurrentUser AuthUser user, @PathVariable Long id) {
        if (!companyDetailsService.deleteForUser(id, user.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/logo")
    public CompanyDetailsDto uploadLogo(
            @CurrentUser AuthUser user,
            @RequestParam MultipartFile file,
            @RequestParam(required = false) Long crewId,
            @RequestParam(required = false) String meta
    ) throws IOException {
        if (crewId != null && !skippersListingFacade.isOwner(user, crewId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        CompanyDetails company = companyDetailsFacade.createCompanyAndUploadLogo(user.getId(), file, meta);
        if (crewId != null) skippersListingFacade.addCompany(crewId, company);
        return TransformCompanyDetails.toDto(company, mediaUrls);
    }

    @PostMapping("/{id}/logo")
    public IFileDto uploadLogo(
            @CurrentUser AuthUser user,
            @PathVariable Long id,
            @RequestParam MultipartFile file,
            @RequestParam(required = false) String meta
    ) throws IOException {
        return companyDetailsFacade.uploadLogo(user.getId(), id, file, meta)
                .map(company -> TransformFile.toDto(company.getLogo(), mediaUrls))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}/logo")
    public void deleteLogo(@CurrentUser AuthUser user, @PathVariable Long id) {
        if (!companyDetailsFacade.deleteLogo(user.getId(), id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}
