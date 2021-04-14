package com.tnt.skipper.dto.account.business;

import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.dto.general.TagDto;
import com.tnt.skipper.dto.qualification.QualificationDto;
import com.tnt.skipper.model.account.AccountType;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.model.qualification.LicenceType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * @author TnT
 */
@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class SkipperDto extends BaseModelDto {
	private String name;
	private String bio;
	private Boolean firstAid;
	private List<Licence> licences;
	private List<AccountType> types;
	private List<Language> languages;
	private List<AreaGroupDto> areaGroups;
	private List<LicenceType> licenceTypes;
	private List<QualificationDto> qualifications;
	private List<TagDto> tags;
	private FileDto cv;
	private FileDto userPhoto;
	private List<FileDto> licencePhotos;
	private List<FileDto> galleryPhotos;
	private Boolean requireApproval;
}
