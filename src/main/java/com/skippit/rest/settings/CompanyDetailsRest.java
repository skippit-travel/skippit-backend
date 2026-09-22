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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/companies")
public class CompanyDetailsRest {
    private final MediaUrls mediaUrls;


    private final SkippersListingFacade skippersListingFacade;
    private final CompanyDetailsFacade companyDetailsFacade;
    private final CompanyDetailsService companyDetailsService;

    /**
     * Constructor
     *
     * @param skippersListingFacade CrewListingFacade
     * @param companyDetailsFacade CompanyDetailsFacade
     * @param companyDetailsService CompanyDetailsService
     */
    @Autowired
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
    public ResponseEntity<List<CompanyDetailsDto>> get(@CurrentUser AuthUser user, @RequestParam(required = false) Status status) {
        var companies = companyDetailsService
            .getAllForUser(user.getId(), status)
            .stream()
            .map(mediaItem -> TransformCompanyDetails.toDto(mediaItem, mediaUrls))
            .toList();

        return ResponseEntity.ok(companies);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompanyDetailsDto> get(@CurrentUser AuthUser user, @PathVariable Long id) {
        return companyDetailsService.findOneByIdAndUserId(id, user.getId())
                .map(mediaItem -> TransformCompanyDetails.toDto(mediaItem, mediaUrls))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/name")
    public ResponseEntity<String> getName(@CurrentUser AuthUser user, @PathVariable Long id) {
        return companyDetailsService.findOneByIdAndUserId(id, user.getId())
                .map(CompanyDetails::getName)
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

    /**
     * Delete company by id
     *
     * @param id Long
     * @return Void
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        companyDetailsService.delete(id);
        return ResponseEntity
                .ok()
                .build();
    }

    /**
     * Upload logo creating new company
     *
     * @param user AuthUser
     * @param file MultipartFile
     * @param crewId Long
     * @param meta String
     * @return CompanyDetailsDto
     * @throws IOException upload file exception
     */
    @PostMapping("/logo")
    public ResponseEntity<CompanyDetailsDto> uploadLogo(
            @CurrentUser AuthUser user,
            @RequestParam MultipartFile file,
            @RequestParam(required = false) Long crewId,
            @RequestParam(required = false) String meta
    ) throws IOException {
        CompanyDetails company = companyDetailsFacade.createCompanyAndUploadLogo(user.getId(), file, meta);
        if (crewId != null) skippersListingFacade.addCompany(crewId, company);
        return ResponseEntity.ok(TransformCompanyDetails.toDto(company, mediaUrls));
    }

    /**
     * Upload company logo
     *
     * @param id Company details id
     * @param file MultipartFile1
     * @param meta String
     * @return CompanyDetailsDto
     * @throws IOException upload file exception
     */
    @PostMapping("/{id}/logo")
    public ResponseEntity<IFileDto> uploadLogo(
            @PathVariable Long id,
            @RequestParam MultipartFile file,
            @RequestParam(required = false) String meta
    ) throws IOException {
        CompanyDetails companyDetails = companyDetailsFacade.uploadLogo(id, file, meta);
        return ResponseEntity.ok(TransformFile.toDto(companyDetails.getLogo(), mediaUrls));
    }

    /**
     * Delete company logo by company id
     *
     * @param id Long
     * @return Void
     */
    @DeleteMapping("/{id}/logo")
    public ResponseEntity<Void> deleteLogo(@PathVariable Long id) {
        companyDetailsFacade.deleteLogo(id);
        return ResponseEntity.ok().build();
    }
}
