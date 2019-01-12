package com.tnt.skipper.dto.account.business;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.model.account.business.BusinessAccountType;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class BusinessAccountDto implements Serializable {
	private static final long serialVersionUID = 1L;

	private Long id;

	private String test = "test";

	@NotEmpty(message = "validation.error.types.null")
	private List<BusinessAccountType> types;

	@NotEmpty(message = "validation.error.firstName.null")
	private String firstName;

	@NotEmpty(message = "validation.error.lastName.null")
	private String lastName;

	@NotEmpty(message = "validation.error.bio.null")
	private String bio;

	@NotEmpty(message = "validation.error.phone.null")
	private String phone;

	@NotNull(message = "validation.error.birthday.null")
	private LocalDate birthday;

	@NotEmpty(message = "validation.error.licences.null")
	private List<Long> licences;

	@NotEmpty(message = "validation.error.languages.null")
	private List<Long> languages;

	@NotEmpty(message = "validation.error.workingAreas.null")
	private List<Long> workingAreas;

	@NotEmpty(message = "validation.error.characters.null")
	private List<Long> characters;

	public String getTest() {
		return test;
	}

	public void setTest(String test) {
		this.test = test;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public List<BusinessAccountType> getTypes() {
		return types;
	}

	public void setTypes(List<BusinessAccountType> types) {
		this.types = types;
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

	public String getBio() {
		return bio;
	}

	public void setBio(String bio) {
		this.bio = bio;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public LocalDate getBirthday() {
		return birthday;
	}

	public void setBirthday(LocalDate birthday) {
		this.birthday = birthday;
	}

	public List<Long> getLicences() {
		return licences;
	}

	public void setLicences(List<Long> licences) {
		this.licences = licences;
	}

	public List<Long> getLanguages() {
		return languages;
	}

	public void setLanguages(List<Long> languages) {
		this.languages = languages;
	}

	public List<Long> getWorkingAreas() {
		return workingAreas;
	}

	public void setWorkingAreas(List<Long> workingAreas) {
		this.workingAreas = workingAreas;
	}

	public List<Long> getCharacters() {
		return characters;
	}

	public void setCharacters(List<Long> characters) {
		this.characters = characters;
	}
}
