package com.tnt.skipper.model.account.business;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.account.business.assoc.BusinessAccountTypeAssoc;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.model.location.WorkingArea;
import com.tnt.skipper.model.tag.Character;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;
import org.hibernate.annotations.Where;
import org.hibernate.annotations.WhereJoinTable;
import org.springframework.util.StringUtils;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@Entity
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

	@Column(name = "first_name")
	protected String firstName;

	@Column(name = "last_name")
	protected String lastName;

	@Column(name = "bio", columnDefinition="TEXT")
    protected String bio;

	@Column(name = "phone")
    protected String phone;

	@Column(name = "birthday")
	protected LocalDate birthday;

	@Column(name = "type")
	@Enumerated(EnumType.STRING)
	@ElementCollection(targetClass = BusinessAccountType.class)
	@CollectionTable(
			name = "skpr_business_account_type_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"))
	@Where(clause = "status = 'ACTIVE'")
	private Set<BusinessAccountType> types;

	@OneToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY, mappedBy = "account")
	@Where(clause = "status = 'ACTIVE'")
	private List<BusinessAccountTypeAssoc> typeAssocs;

	@ManyToMany(cascade = CascadeType.DETACH)
	@JoinTable(
			name = "skpr_business_account_licence_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "licence_fk", referencedColumnName = "id"))
	@WhereJoinTable(clause = "status = 'ACTIVE'")
	private Set<Licence> licences;

	@ManyToMany(cascade = CascadeType.DETACH)
	@JoinTable(
			name = "skpr_business_account_language_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "language_fk", referencedColumnName = "id"))
	@WhereJoinTable(clause = "status = 'ACTIVE'")
	protected Set<Language> languages;

	@ManyToMany(cascade = CascadeType.DETACH)
	@JoinTable(
			name = "skpr_business_account_working_area_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "working_area_fk", referencedColumnName = "id"))
	@WhereJoinTable(clause = "status = 'ACTIVE'")
	protected Set<WorkingArea> workingAreas;

	@ManyToMany(cascade = CascadeType.DETACH)
	@JoinTable(
			name = "skpr_business_account_character_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "character_fk", referencedColumnName = "id"))
	@WhereJoinTable(clause = "status = 'ACTIVE'")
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
		firstName = StringUtils.trimWhitespace(dto.getFirstName());
		lastName = StringUtils.trimWhitespace(dto.getLastName());
		bio = StringUtils.trimWhitespace(dto.getBio());
		phone = StringUtils.trimWhitespace(dto.getPhone());
		birthday = dto.getBirthday();
	}

	/**
	 *
	 * @return
	 */
	public BusinessAccountDto toDto() {
		BusinessAccountDto dto = toDtoMin();
		dto.setLicences(licences.stream().map(BaseModel::getId).collect(Collectors.toList()));
		dto.setLanguages(languages.stream().map(BaseModel::getId).collect(Collectors.toList()));
		dto.setWorkingAreas(workingAreas.stream().map(BaseModel::getId).collect(Collectors.toList()));
		dto.setCharacters(characters.stream().map(BaseModel::getId).collect(Collectors.toList()));
		return dto;
	}

	/**
	 *
	 * @return
	 */
	public BusinessAccountDto toDtoMin() {
		BusinessAccountDto dto = new BusinessAccountDto();
		dto.setId(id);
		dto.setFirstName(firstName);
		dto.setLastName(lastName);
		dto.setBio(bio);
		dto.setPhone(phone);
		dto.setBirthday(birthday);
		dto.setTypes(types.stream().collect(Collectors.toList()));
		return dto;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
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

	public Set<BusinessAccountType> getTypes() {
		return types;
	}

	public void setTypes(Set<BusinessAccountType> types) {
		this.types = types;
	}

	public List<BusinessAccountTypeAssoc> getTypeAssocs() {
		return typeAssocs;
	}

	public void setTypeAssocs(List<BusinessAccountTypeAssoc> typeAssocs) {
		this.typeAssocs = typeAssocs;
	}

	public Set<Licence> getLicences() {
		return licences;
	}

	public void setLicences(Set<Licence> licences) {
		this.licences = licences;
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


