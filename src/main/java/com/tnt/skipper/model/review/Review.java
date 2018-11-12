package com.tnt.skipper.model.review;

import com.tnt.skipper.model.BaseModel;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.Entity;
import javax.persistence.Index;
import javax.persistence.Table;

/**
 *
 * @author TnT
 *
 */
@Entity
@Table(name = "skpr_review", indexes = {
		@Index(columnList = "id", name = "skpr_review_id_idx")
})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@Parameter(name = "sequence_name", value = "skpr_review_id_seq"),
				@Parameter(name = "initial_value", value = "1"),
				@Parameter(name = "increment_size", value = "1")
		}
)
public class Review extends BaseModel {

}
