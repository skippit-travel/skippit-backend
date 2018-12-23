package com.tnt.skipper.dto.review;

import com.tnt.skipper.UserDto;
import com.tnt.skipper.dto.account.business.BusinessAccountDto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
public class ReviewDto implements Serializable {
	private static final long serialVersionUID = 1L;

	private Long id;
	private BusinessAccountDto account;

	@NotNull(message = "validation.error.rating.null")
	@Min(value = 1, message = "validation.error.rating.less-than-min")
	@Max(value = 5, message = "validation.error.rating.more-than-max")
	private Integer rating;

	@NotEmpty(message = "validation.error.descr.null")
	private String descr;

	private UserDto user;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public BusinessAccountDto getAccount() {
		return account;
	}

	public void setAccount(BusinessAccountDto account) {
		this.account = account;
	}

	public Integer getRating() {
		return rating;
	}

	public void setRating(Integer rating) {
		this.rating = rating;
	}

	public String getDescr() {
		return descr;
	}

	public void setDescr(String descr) {
		this.descr = descr;
	}

	public UserDto getUser() {
		return user;
	}

	public void setUser(UserDto user) {
		this.user = user;
	}
}
