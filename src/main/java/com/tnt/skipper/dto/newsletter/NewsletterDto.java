package com.tnt.skipper.dto.newsletter;

import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.model.account.AccountType;
import com.tnt.skipper.model.newsletter.NewsletterType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * @author TnT
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class NewsletterDto extends BaseModelDto {
	private NewsletterType type;
	private String email;
	private String unsubscribeToken;
	private List<AccountType> accountTypes;
}
