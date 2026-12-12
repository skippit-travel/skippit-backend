package com.skippit.company;

import com.skippit.common.AbstractService;
import com.skippit.common.Status;
import com.skippit.location.GeographyService;
import com.skippit.security.model.AuthUser;
import com.skippit.storage.MediaUrls;
import com.skippit.storage.SkippitFile;
import com.skippit.user.TransformUser;
import com.skippit.user.User;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class CompanyDetailsService extends AbstractService<CompanyDetails, CompanyDetailsRepository> {
    private final MediaUrls mediaUrls;
    private final GeographyService geographyService;

    public CompanyDetailsService(CompanyDetailsRepository repo, MediaUrls mediaUrls, GeographyService geographyService) {
        super(repo);
        this.mediaUrls = mediaUrls;
        this.geographyService = geographyService;
    }

    @Override
    public CompanyDetails save(CompanyDetails company) {
        if (company.getCountry() != null && geographyService.findCountry(company.getCountry().getId()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return super.save(company);
    }

    public Optional<CompanyDetails> findOneByIdAndUserId(Long companyId, Long userId) {
        return repo.findOneByIdAndUserId(companyId, userId);
    }

    @Transactional(readOnly = true)
    public Optional<CompanyDetailsResponse> findResponseByIdAndUserId(Long companyId, Long userId) {
        return findOneByIdAndUserId(companyId, userId)
                .map(company -> CompanyDetailsResponse.from(company, mediaUrls));
    }

    @Transactional(readOnly = true)
    public List<CompanyDetailsResponse> getAllForUser(Long userId, Status status) {
        var companies = status != null
                ? repo.findAllByUserIdAndStatus(userId, status)
                : repo.findAllByUserId(userId);
        return companies.stream()
                .map(company -> CompanyDetailsResponse.from(company, mediaUrls))
                .toList();
    }

    public Optional<CompanyDetailsResponse> createUpdate(AuthUser authUser, Long id, CompanyCreateDto dto) {
        SkippitFile logo = null;
        if (id != null) {
            Optional<CompanyDetails> existing = findOneByIdAndUserId(id, authUser.getId());
            if (existing.isEmpty()) {
                return Optional.empty();
            }
            logo = existing.get().getLogo();
        }
        User user = TransformUser.authToUser(authUser);
        CompanyDetails company = TransformCompanyDetails.fromDto(id, dto, user, logo);
        company.setStatus(Status.ACTIVE);
        company = save(company);
        return Optional.of(CompanyDetailsResponse.from(company, mediaUrls));
    }

    public boolean deleteForUser(Long companyId, Long userId) {
        Optional<CompanyDetails> company = findOneByIdAndUserId(companyId, userId);
        company.ifPresent(found -> softDelete(found.getId()));
        return company.isPresent();
    }
}
