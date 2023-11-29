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
	 * Get company details for user
	 *
	 * @param id User id to fetch company details
	 * @return The found company details
	 */
	public Optional<CompanyDetails> findAllByUserId(Long id) {
		return getRepo().findOneByUserIdAndStatus(id, Status.ACTIVE);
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
        company = getRepo().save(company);
		return TransformCompanyDetails.toDto(company);
	}

    /**
     * Delete company details by user id
     *
     * @param userId Long
     */
    public void deleteByUser(Long userId) {
        getRepo().deleteByUserId(userId);
    }
}
