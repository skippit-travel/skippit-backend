package com.tnt.skipper.dto.interested;

import com.tnt.skipper.model.account.AccountType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author TnT
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InterestedForProductDto {

	@NotEmpty
	private String email;

	@NotEmpty
	private List<AccountType> accountTypes;
}
