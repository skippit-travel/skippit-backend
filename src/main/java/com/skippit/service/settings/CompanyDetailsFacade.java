package com.skippit.service.settings;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skippit.dto.file.MediaMetadata;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.model.settings.CompanyDetails;
import com.skippit.service.file.UploadFacade;
import com.skippit.transform.settings.TransformCompanyDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service(CompanyDetailsFacade.SPRING_KEY)
public class CompanyDetailsFacade {
    public static final String SPRING_KEY = "com.skippit.service.settings.CompanyDetailsFacade";

    private final UploadFacade uploadFacade;
    private final CompanyDetailsService companyDetailsService;

    /**
     * Constructor
     *
     * @param uploadFacade UploadFacade
     * @param companyDetailsService CompanyDetailsService
     */
    @Autowired
    public CompanyDetailsFacade(UploadFacade uploadFacade, CompanyDetailsService companyDetailsService) {
        this.uploadFacade = uploadFacade;
        this.companyDetailsService = companyDetailsService;
    }

    /**
     * Upload logo for companyId
     *
     * @param companyId Long
     * @param file MultipartFile
     * @param meta MediaMetadata
     * @return CompanyDetails
     * @throws IOException upload file exception
     */
    public CompanyDetails uploadLogo(Long companyId, MultipartFile file, String meta) throws IOException {

        ObjectMapper mapper = new ObjectMapper();
        MediaMetadata mediaMeta = mapper.readValue(meta, MediaMetadata.class);

        // Upload the qualification photo
        SkippitFile skippitFile = uploadFacade.upload(null, UploadType.COMPANY_LOGO, file, mediaMeta);

        // Associate photo with crew
        CompanyDetails company = companyDetailsService.findOne(companyId);
        company.setLogo(skippitFile);

        return companyDetailsService.save(company);
    }

    /**
     * Upload logo and create new company
     *
     * @param userId Long
     * @param file MultipartFile
     * @param meta MediaMetadata
     * @return CompanyDetails
     * @throws IOException upload file exception
     */
    public CompanyDetails createCompanyAndUploadLogo(Long userId, MultipartFile file, String meta) throws IOException {

        ObjectMapper mapper = new ObjectMapper();
        MediaMetadata mediaMeta = mapper.readValue(meta, MediaMetadata.class);

        // Upload the qualification photo
        SkippitFile logo = uploadFacade.upload(null, UploadType.COMPANY_LOGO, file, mediaMeta);

        // Associate photo with company
        CompanyDetails company = TransformCompanyDetails.get(logo, userId);
        return companyDetailsService.save(company);
    }

    /**
     * Delete company logo by company id
     *
     * @param companyId Long
     */
    public void deleteLogo(Long companyId) {
        CompanyDetails company = companyDetailsService.findOne(companyId);
        uploadFacade.delete(company.getLogo().getId());
        company.setLogo(null);
        companyDetailsService.save(company);
    }
}
