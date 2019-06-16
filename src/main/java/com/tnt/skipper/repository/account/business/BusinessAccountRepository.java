package com.tnt.skipper.repository.account.business;

import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.account.business.assoc.UserBusinessAccountAssoc;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface BusinessAccountRepository extends AbstractRepository<BusinessAccount> {

	BusinessAccount findOneByIdAndStatus(Long id, Status status);

	@Modifying
	@Query("UPDATE #{#entityName} set status = :status WHERE id = :id")
	void updateStatus(@Param("id") Long id, @Param("status") Status status);

	@Query(
		"SELECT SUM(av.eurocents) " +
		"FROM AvailabilityItem item " +
		"INNER JOIN Availability av ON av.id = item.availability.id " +
		"INNER JOIN AvailabilityConfig conf ON conf.id = av.availabilityConfig.id " +
		"WHERE conf.account.id = :id " +
		"AND item.date IN :days"
	)
	Long getBookAccountPrice(@Param("id") Long id, @Param("days") List<LocalDate> days);

	@Query(
		value =
			"WITH avails AS ( " +
				"SELECT item.* " +
				"FROM skpr_availability_item item " +
				"INNER JOIN skpr_availability av ON av.id = item.availability_fk " +
				"INNER JOIN skpr_availability_config conf ON conf.id = av.availability_config_fk " +
				"WHERE conf.account_fk = :id " +
			") " +
			"SELECT account.id as id, account.bio as bio, SUM(av.eurocents) as eurocents " +
			"FROM skpr_business_account account " +
			"LEFT OUTER JOIN skpr_availability_config config ON config.account_fk = account.id " +
			"LEFT OUTER JOIN skpr_availability av ON av.availability_config_fk = config.id " +
			"LEFT OUTER JOIN skpr_availability_item item ON item.availability_fk = av.id " +
			"WHERE account.id = :id " +
			"AND item.date = ANY(:days) " +
			"AND :days <@ ARRAY(SELECT date FROM avails) " +
			"GROUP BY account.id ",
		nativeQuery = true
	)
	Object[] getBookAccountOverview(@Param("id") Long id, @Param("days") String days);
}
