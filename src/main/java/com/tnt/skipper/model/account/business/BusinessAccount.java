package com.tnt.skipper.model.account.business;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.model.BaseModel;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.location.WorkingArea;
import com.tnt.skipper.model.tag.Character;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

/**
 *
 * @author TnT
 *
 */
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@Table(name = "skpr_business_account", indexes = {
    @Index(columnList = "id", name = "skpr_business_account_id_idx")
})
@GenericGenerator(
    name = "SEQ_STORE",
    strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
    parameters = {
            @Parameter(name = "sequence_name", value = "skpr_business_account_id_seq"),
            @Parameter(name = "initial_value", value = "1"),
            @Parameter(name = "increment_size", value = "1")
    }
)
public class BusinessAccount extends BaseModel {

	@Column(name = "bio", columnDefinition="TEXT")
    protected String bio;

	@Column(name = "phone")
    protected String phone;

	@Column(name = "birthday")
	protected LocalDate birthday;

	@ManyToMany(cascade = CascadeType.DETACH)
	@JoinTable(
			name = "skpr_business_account_language_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "language_fk", referencedColumnName = "id"))
	protected Set<Language> languages;

	@ManyToMany(cascade = CascadeType.DETACH)
	@JoinTable(
			name = "skpr_business_account_working_area_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "working_area_fk", referencedColumnName = "id"))
	protected Set<WorkingArea> workingAreas;

	@ManyToMany(cascade = CascadeType.DETACH)
	@JoinTable(
			name = "skpr_business_account_character_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "character_fk", referencedColumnName = "id"))
	protected Set<Character> characters;

	@JsonProperty
	@JsonInclude
	@Override
	public LocalDateTime getInsertedAt() {
		return super.getInsertedAt();
	}

	@JsonProperty
	@JsonInclude
	@Override
	public LocalDateTime getUpdatedAt() {
		return super.getUpdatedAt();
	}

	/**
	 * Constructor
	 *
	 */
	public BusinessAccount() {}

	/**
	 * Constructor
	 *
	 * @param dto
	 */
	public BusinessAccount(BusinessAccountDto dto) {
		fromDto(dto);
	}

	/**
	 * Copy from BusinessAccountDto
	 *
	 * @param dto
	 */
	public void fromDto(BusinessAccountDto dto) {
		if ( dto == null ) return;
		this.bio = dto.getBio();
		this.phone = dto.getPhone();
		this.birthday = dto.getBirthday();
	}

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

	public LocalDate getBirthday() {
		return birthday;
	}

	public void setBirthday(LocalDate birthday) {
		this.birthday = birthday;
	}

	public Set<Language> getLanguages() {
		return languages;
	}

	public void setLanguages(Set<Language> languages) {
		this.languages = languages;
	}

	public Set<WorkingArea> getWorkingAreas() {
		return workingAreas;
	}

	public void setWorkingAreas(Set<WorkingArea> workingAreas) {
		this.workingAreas = workingAreas;
	}

	public Set<Character> getCharacters() {
		return characters;
	}

	public void setCharacters(Set<Character> characters) {
		this.characters = characters;
	}
}


