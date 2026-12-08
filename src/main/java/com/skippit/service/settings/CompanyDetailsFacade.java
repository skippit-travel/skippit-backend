package com.skippit.service.settings;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skippit.dto.file.MediaMetadata;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.model.settings.CompanyDetails;
import com.skippit.service.file.UploadFacade;
import com.skippit.transform.settings.TransformCompanyDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

@Service
public class CompanyDetailsFacade {
    private final UploadFacade uploadFacade;
    private final CompanyDetailsService companyDetailsService;
    private final ObjectMapper objectMapper;

    public CompanyDetailsFacade(UploadFacade uploadFacade, CompanyDetailsService companyDetailsService, ObjectMapper objectMapper) {
        this.uploadFacade = uploadFacade;
        this.companyDetailsService = companyDetailsService;
        this.objectMapper = objectMapper;
    }

    public Optional<CompanyDetails> uploadLogo(Long userId, Long companyId, MultipartFile file, String meta) throws IOException {
        Optional<CompanyDetails> company = companyDetailsService.findOneByIdAndUserId(companyId, userId);
        if (company.isEmpty()) {
            return Optional.empty();
        }
        MediaMetadata mediaMeta = objectMapper.readValue(meta, MediaMetadata.class);
        SkippitFile logo = uploadFacade.upload(null, UploadType.COMPANY_LOGO, file, mediaMeta);
        company.get().setLogo(logo);
        return Optional.of(companyDetailsService.save(company.get()));
    }

    public CompanyDetails createCompanyAndUploadLogo(Long userId, MultipartFile file, String meta) throws IOException {
        MediaMetadata mediaMeta = objectMapper.readValue(meta, MediaMetadata.class);
        SkippitFile logo = uploadFacade.upload(null, UploadType.COMPANY_LOGO, file, mediaMeta);
        return companyDetailsService.save(TransformCompanyDetails.get(logo, userId));
    }

    public boolean deleteLogo(Long userId, Long companyId) {
        Optional<CompanyDetails> company = companyDetailsService.findOneByIdAndUserId(companyId, userId);
        company.ifPresent(found -> {
            found.setLogo(null);
            companyDetailsService.save(found);
        });
        return company.isPresent();
    }
}
