package com.skippit.service.settings;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.settings.CompanyDetailsDto;
import com.skippit.model.base.Status;
import com.skippit.model.settings.CompanyDetails;
import com.skippit.model.user.User;
import com.skippit.repository.settings.CompanyDetailsRepository;
import com.skippit.security.model.AuthUser;
import com.skippit.service.AbstractService;
import com.skippit.transform.TransformUser;
import com.skippit.transform.settings.TransformCompanyDetails;
import org.springframework.stereotype.Service;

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
        return getRepo().findOneByIdAndUserId(companyId, userId);
    }

    public List<CompanyDetails> getAllForUser(Long userId, Status status) {
        if (status != null) {
            return getRepo().findAllByUserIdAndStatus(userId, status);
        }
        return getRepo().findAllByUserId(userId);
    }

    public Optional<CompanyDetailsDto> createUpdate(AuthUser authUser, CompanyDetailsDto dto) {
        if (dto.getId() != null && findOneByIdAndUserId(dto.getId(), authUser.getId()).isEmpty()) {
            return Optional.empty();
        }
        User user = TransformUser.authToUser(authUser);
        CompanyDetails company = TransformCompanyDetails.fromDto(dto, user);
        company.setStatus(Status.ACTIVE);
        company = getRepo().save(company);
        return Optional.of(TransformCompanyDetails.toDto(company, mediaUrls));
    }

    public boolean deleteForUser(Long companyId, Long userId) {
        Optional<CompanyDetails> company = findOneByIdAndUserId(companyId, userId);
        company.ifPresent(found -> delete(found.getId()));
        return company.isPresent();
    }
}
