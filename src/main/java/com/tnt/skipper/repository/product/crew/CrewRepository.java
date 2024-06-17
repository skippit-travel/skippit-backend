package com.tnt.skipper.repository.product.crew;

import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface CrewRepository extends AbstractRepository<Crew> {

	Crew findOneByIdAndStatus(Long id, Status status);

	@Modifying
	@Query("UPDATE #{#entityName} set status = :status WHERE id = :id")
	void updateStatus(@Param("id") Long id, @Param("status") Status status);

    @Modifying
    @Query("UPDATE #{#entityName} e SET e.status = com.tnt.skipper.model.base.Status.DELETED WHERE e.id = :crewId AND :user MEMBER OF e.users")
    int markDeletedByUserAndCrewId(@Param("user") User user, @Param("crewId") Long crewId);

//	@Query(
//		value =
//			"WITH avails AS ( " +
//				"SELECT item.* " +
//				"FROM skp_availability_item item " +
//				"INNER JOIN skp_availability av ON av.id = item.availability_fk " +
//				"INNER JOIN skp_availability_config conf ON conf.id = av.availability_config_fk " +
//				"WHERE conf.crew_fk = :id " +
//			") " +
//			"SELECT crew.id as id, crew.bio as bio, SUM(av.eurocents) as eurocents " +
//			"FROM skp_crew crew " +
//			"LEFT OUTER JOIN skp_availability_config config ON config.crew_fk = crew.id " +
//			"LEFT OUTER JOIN skp_availability av ON av.availability_config_fk = config.id " +
//			"LEFT OUTER JOIN skp_availability_item item ON item.availability_fk = av.id " +
//			"WHERE crew.id = :id " +
//			"AND item.date = ANY(:days) " +
//			"AND :days <@ ARRAY(SELECT date FROM avails) " +
//			"GROUP BY crew.id ",
//		nativeQuery = true
//	)
//	Object[] getBookCrewOverview(@Param("id") Long id, @Param("days") String days);
}
