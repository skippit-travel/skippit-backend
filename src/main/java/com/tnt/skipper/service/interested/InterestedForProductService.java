package com.tnt.skipper.service.interested;

import com.tnt.skipper.model.interested.InterestedForProduct;
import com.tnt.skipper.repository.interested.InterestedForProductRepository;
import com.tnt.skipper.service.AbstractService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author TnT
 */
@Service(InterestedForProductService.SPRING_KEY)
public class InterestedForProductService extends AbstractService<InterestedForProduct, InterestedForProductRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.interested.InterestedForProductService";
	private final Logger logger = LoggerFactory.getLogger(InterestedForProductService.class);

	/**
	 * Constructor
	 *
	 * @param repo InterestedForProductRepository
	 */
	@Autowired
	public InterestedForProductService(InterestedForProductRepository repo) {
		super(repo);
	}

	public InterestedForProduct findOneByEmail(String email) {
		return getRepo().findOneByEmail(email);
	}
}
