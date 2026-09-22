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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@Service(CompanyDetailsService.SPRING_KEY)
public class CompanyDetailsService extends AbstractService<CompanyDetails, CompanyDetailsRepository> {
    private final MediaUrls mediaUrls;

	public static final String SPRING_KEY = "com.skippit.service.settings.CompanyDetailsService";
	private final Logger logger = LoggerFactory.getLogger(CompanyDetailsService.class);

	/**
	 * Constructor
	 *
	 * @param repo CompanyDetailsRepository
	 */
	@Autowired
	public CompanyDetailsService(CompanyDetailsRepository repo, MediaUrls mediaUrls) {
		super(repo);
        this.mediaUrls = mediaUrls;
	}

    /**
     * Get company by id and user id
     * @param companyId Long
     * @param userId Long
     * @return Optional<CompanyDetails>
     */
    public Optional<CompanyDetails> findOneByIdAndUserId(Long companyId, Long userId) {
        return getRepo().findOneByIdAndUserId(companyId, userId);
    }

	/**
	 * Get company details for user
	 *
	 * @param userId User id to fetch company details
	 * @return The found company details
	 */
	public List<CompanyDetails> getAllForUser(Long userId, Status status) {
        if (status != null) {
            return getRepo().findAllByUserIdAndStatus(userId, status);
        }
        return getRepo().findAllByUserId(userId);
	}

	/**
	 * Create new CompanyDetails
	 *
	 * @param authUser User to associate with CompanyDetails
	 * @param dto CompanyDetails details
	 * @return The created company details
	 */
	public CompanyDetailsDto createUpdate(AuthUser authUser, CompanyDetailsDto dto) {
		User user = TransformUser.authToUser(authUser);
        CompanyDetails company = TransformCompanyDetails.fromDto(dto, user);
        company.setStatus(Status.ACTIVE);
        company = getRepo().save(company);
		return TransformCompanyDetails.toDto(company, mediaUrls);
	}
}
