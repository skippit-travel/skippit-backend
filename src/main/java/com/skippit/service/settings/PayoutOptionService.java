package com.skippit.service.settings;

import com.skippit.dto.payments.PayoutOptionDto;
import com.skippit.model.base.Status;
import com.skippit.model.settings.PayoutOption;
import com.skippit.model.user.User;
import com.skippit.repository.settings.PayoutOptionRepository;
import com.skippit.security.model.AuthUser;
import com.skippit.service.AbstractService;
import com.skippit.transform.settings.TransformPayoutOption;
import com.skippit.transform.TransformUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.StreamSupport;

/**
 *
 * @author TnT
 *
 */
@Service(PayoutOptionService.SPRING_KEY)
public class PayoutOptionService extends AbstractService<PayoutOption, PayoutOptionRepository> {
	public static final String SPRING_KEY = "com.skippit.service.settings.PayoutOptionService";
	private final Logger logger = LoggerFactory.getLogger(PayoutOptionService.class);

	/**
	 * Constructor
	 *
	 * @param repo PayoutOptionRepository
	 */
	@Autowired
	public PayoutOptionService(PayoutOptionRepository repo) {
		super(repo);
	}

	/**
	 * Get all payout options for user
	 *
	 * @param id User id to fetch payout options
	 * @return The found payout options
	 */
	public List<PayoutOption> findAllByUserId(Long id) {
		return StreamSupport.stream(getRepo().findAllByUserIdAndStatus(id, Status.ACTIVE).spliterator(), false)
                .toList();
	}

	/**
	 * Create new PayoutOption
	 *
	 * @param authUser User to associate with PayoutOption
	 * @param dto PayoutOption details
	 * @return The created payout option details
	 */
	public PayoutOptionDto createPayout(AuthUser authUser, PayoutOptionDto dto) {
		User user = TransformUser.authToUser(authUser);
		PayoutOption payout = TransformPayoutOption.fromDto(dto, user);
		payout = getRepo().save(payout);
		return TransformPayoutOption.toDto(payout);
	}
}
