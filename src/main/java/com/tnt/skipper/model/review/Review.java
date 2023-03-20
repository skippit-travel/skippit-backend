package com.tnt.skipper.model.review;

import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.dto.review.ReviewDto;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_review", indexes = {
    @Index(columnList = "id", name = "review_id_idx"),
    @Index(columnList = "user_fk", name = "review_user_fk_idx")
})
public class Review extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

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
	 * @param dto ReviewDto
	 */
	public Review(ReviewDto dto) {
		fromDto(dto);
	}

	/**
	 * Copy from ReviewDto
	 *
	 * @param dto ReviewDto
	 */
	public void fromDto(ReviewDto dto) {
		if ( dto == null ) return;
		rating = dto.getRating();
		description = Optional.ofNullable(dto.getDescription())
                .map(String::trim)
                .orElse(null);
	}

	/**
	 * Convert to ReviewDto
	 *
	 * @return ReviewDto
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
