package com.tnt.skipper.dto.business.profile;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.dto.general.TagDto;
import com.tnt.skipper.model.account.AccountType;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.qualification.LicenceType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.List;

/**
 * @author TnT
 */
@Data
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ProfileDto extends BaseModelDto {
	private String email;
	private String name;
	private String bio;
	private PhoneDto phone = new PhoneDto();
	private LocalDate birthday;
	private List<LicenceType> licenceTypes;
	private List<ProfileQualificationDto> qualifications;
	private List<AccountType> types;
	private List<Language> languages;
	private List<AreaGroupDto> areaGroups;
	private List<TagDto> tags;
	private FileDto cv;
	private List<FileDto> licencePhotos;
	private List<FileDto> galleryPhotos;
	private Boolean requireApproval;
	private UserDto user;
}
