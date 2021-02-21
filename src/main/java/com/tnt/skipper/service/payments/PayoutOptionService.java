package com.tnt.skipper.service.payments;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.dto.payments.PayoutOptionDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.payments.PayoutOption;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.payments.PayoutOptionRepository;
import com.tnt.skipper.service.AbstractService;
import com.tnt.skipper.transform.TransformPayoutOption;
import com.tnt.skipper.transform.TransformUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 *
 * @author TnT
 *
 */
@Service(PayoutOptionService.SPRING_KEY)
public class PayoutOptionService extends AbstractService<PayoutOption, PayoutOptionRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.payments.PayoutOptionService";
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
				.collect(Collectors.toList());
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
