package com.tnt.skipper.model.review;

import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.dto.review.ReviewDto;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.user.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;
import org.springframework.util.StringUtils;

import javax.persistence.*;

/**
 *
 * @author TnT
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "skp_review", indexes = {
		@Index(columnList = "id", name = "review_id_idx"),
		@Index(columnList = "user_fk", name = "review_user_fk_idx")
})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@Parameter(name = "sequence_name", value = "review_id_seq"),
				@Parameter(name = "initial_value", value = "1"),
				@Parameter(name = "increment_size", value = "1")
		}
)
public class Review extends BaseModel {

	@Column(name = "rating")
	private Integer rating;

	@ManyToOne
	@JoinColumn(name = "user_fk")
	private User user;

	@Column
	private String description;

	/**
	 * Constructor
	 *
	 * @param dto
	 */
	public Review(ReviewDto dto) {
		fromDto(dto);
	}

	/**
	 * Copy from ReviewDto
	 *
	 * @param dto
	 */
	public void fromDto(ReviewDto dto) {
		if ( dto == null ) return;
		rating = dto.getRating();
		description = StringUtils.trimWhitespace(dto.getDescription());
	}

	/**
	 * Convert to ReviewDto
	 *
	 * @return
	 */
	public ReviewDto toDto() {
		ReviewDto dto = new ReviewDto();
		dto.setId(id);
		dto.setRating(rating);
		dto.setDescription(description);
		dto.setUser(new UserDto(user.getUserDetails().getFirstName(), user.getUserDetails().getLastName()));
		return dto;
	}
}
