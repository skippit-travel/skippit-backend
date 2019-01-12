package com.tnt.skipper.model.account.business.assoc;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.tag.Character;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;

/**
 *
 * @author TnT
 *
 */
@Entity
@Table(name = "skpr_business_account_character_assoc", indexes = {
		@Index(columnList = "id", name = "skpr_business_account_character_assoc_id_idx"),
		@Index(columnList = "account_fk", name = "skpr_business_account_character_assoc_account_fk_idx"),
		@Index(columnList = "character_fk", name = "skpr_business_account_character_assoc_character_fk_idx"),
})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@Parameter(name = "sequence_name", value = "skpr_business_account_character_assoc_id_seq"),
				@Parameter(name = "initial_value", value = "1"),
				@Parameter(name = "increment_size", value = "1")
		}
)
public class BusinessAccountCharacterAssoc extends BaseModel {

	@ManyToOne
	@JoinColumn(name = "account_fk")
	private BusinessAccount account;

	@ManyToOne
	@JoinColumn(name = "character_fk")
	private Character character;

	/**
	 * Constructor
	 *
	 */
	public BusinessAccountCharacterAssoc() {}

	/**
	 * Constructor
	 *
	 * @param account
	 * @param character
	 */
	public BusinessAccountCharacterAssoc(BusinessAccount account, Character character) {
		this.account = account;
		this.character = character;
	}

	public BusinessAccount getAccount() {
		return account;
	}

	public void setAccount(BusinessAccount account) {
		this.account = account;
	}

	public Character getCharacter() {
		return character;
	}

	public void setCharacter(Character character) {
		this.character = character;
	}
}
