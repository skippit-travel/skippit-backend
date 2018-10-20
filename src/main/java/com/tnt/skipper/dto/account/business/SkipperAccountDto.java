package com.tnt.skipper.dto.account.business;

import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
public class SkipperAccountDto implements Serializable {
	private static final long serialVersionUID = 1L;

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
