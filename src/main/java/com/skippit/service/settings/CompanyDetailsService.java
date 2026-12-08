package com.skippit.service.settings;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.settings.CompanyDetailsDto;
import com.skippit.dto.settings.CompanyDetailsResponse;
import com.skippit.model.base.Status;
import com.skippit.model.settings.CompanyDetails;
import com.skippit.model.user.User;
import com.skippit.repository.settings.CompanyDetailsRepository;
import com.skippit.security.model.AuthUser;
import com.skippit.service.AbstractService;
import com.skippit.transform.TransformUser;
import com.skippit.transform.settings.TransformCompanyDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CompanyDetailsService extends AbstractService<CompanyDetails, CompanyDetailsRepository> {
    private final MediaUrls mediaUrls;

    public CompanyDetailsService(CompanyDetailsRepository repo, MediaUrls mediaUrls) {
        super(repo);
        this.mediaUrls = mediaUrls;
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

    public Optional<CompanyDetailsResponse> createUpdate(AuthUser authUser, CompanyDetailsDto dto) {
        if (dto.getId() != null && findOneByIdAndUserId(dto.getId(), authUser.getId()).isEmpty()) {
            return Optional.empty();
        }
        User user = TransformUser.authToUser(authUser);
        CompanyDetails company = TransformCompanyDetails.fromDto(dto, user);
        company.setStatus(Status.ACTIVE);
        company = repo.save(company);
        return Optional.of(CompanyDetailsResponse.from(company, mediaUrls));
    }

    public boolean deleteForUser(Long companyId, Long userId) {
        Optional<CompanyDetails> company = findOneByIdAndUserId(companyId, userId);
        company.ifPresent(found -> softDelete(found.getId()));
        return company.isPresent();
    }
}
