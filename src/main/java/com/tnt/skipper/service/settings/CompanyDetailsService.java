package com.tnt.skipper.service.settings;

import com.tnt.skipper.dto.settings.CompanyDetailsDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.settings.CompanyDetails;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.settings.CompanyDetailsRepository;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.service.AbstractService;
import com.tnt.skipper.transform.TransformUser;
import com.tnt.skipper.transform.settings.TransformCompanyDetails;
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
	public static final String SPRING_KEY = "com.tnt.skipper.service.settings.CompanyDetailsService";
	private final Logger logger = LoggerFactory.getLogger(CompanyDetailsService.class);

	/**
	 * Constructor
	 *
	 * @param repo CompanyDetailsRepository
	 */
	@Autowired
	public CompanyDetailsService(CompanyDetailsRepository repo) {
		super(repo);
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
		return TransformCompanyDetails.toDto(company);
	}
}
