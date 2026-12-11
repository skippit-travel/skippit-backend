package com.skippit.company;

import tools.jackson.databind.json.JsonMapper;
import com.skippit.storage.MediaMetadata;
import com.skippit.storage.SkippitFile;
import com.skippit.storage.UploadFacade;
import com.skippit.storage.UploadType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Optional;

@Service
public class CompanyDetailsFacade {
    private final UploadFacade uploadFacade;
    private final CompanyDetailsService companyDetailsService;
    private final JsonMapper jsonMapper;

    public CompanyDetailsFacade(UploadFacade uploadFacade, CompanyDetailsService companyDetailsService, JsonMapper jsonMapper) {
        this.uploadFacade = uploadFacade;
        this.companyDetailsService = companyDetailsService;
        this.jsonMapper = jsonMapper;
    }

    public Optional<CompanyDetails> uploadLogo(Long userId, Long companyId, MultipartFile file, String meta) throws IOException {
        Optional<CompanyDetails> company = companyDetailsService.findOneByIdAndUserId(companyId, userId);
        if (company.isEmpty()) {
            return Optional.empty();
        }
        company.get().setLogo(storeLogo(file, meta));
        return Optional.of(companyDetailsService.save(company.get()));
    }

    public CompanyDetails createCompanyAndUploadLogo(Long userId, MultipartFile file, String meta) throws IOException {
        return companyDetailsService.save(TransformCompanyDetails.get(storeLogo(file, meta), userId));
    }

    private SkippitFile storeLogo(MultipartFile file, String meta) throws IOException {
        if (!SkippitFile.getImagesTypes().contains(SkippitFile.ContentType.get(file.getContentType()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        MediaMetadata mediaMeta = jsonMapper.readValue(meta, MediaMetadata.class);
        return uploadFacade.upload(null, UploadType.COMPANY_LOGO, file, mediaMeta);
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
