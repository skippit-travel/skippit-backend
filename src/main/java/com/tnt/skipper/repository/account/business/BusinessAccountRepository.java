package com.tnt.skipper.repository.account.business;

import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.data.repository.NoRepositoryBean;

/**
 *
 * @author TnT
 *
 * @param <T>
 */
@NoRepositoryBean
public interface BusinessAccountRepository<T extends BusinessAccount> extends AbstractRepository<T> {
}
