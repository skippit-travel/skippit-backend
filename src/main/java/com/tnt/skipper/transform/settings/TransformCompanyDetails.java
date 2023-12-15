package com.tnt.skipper.transform.settings;

import com.tnt.skipper.dto.area.CountryDto;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.dto.settings.CompanyDetailsDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.settings.CompanyDetails;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.transform.TransformFile;
import com.tnt.skipper.transform.TransformPhone;
import com.tnt.skipper.transform.TransformUser;
import com.tnt.skipper.transform.area.TransformCountry;

import java.util.Optional;

/**
 *
 * @author Tnt
 *
 */
public class TransformCompanyDetails {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformCompanyDetails() {}

    /**
     * Get an instance of CompanyDetails with id
     *
     * @param id Long
     * @return CompanyDetails
     */
    public static CompanyDetails get(Long id) {
        return CompanyDetails
                .builder()
                .id(id)
                .build();
    }

    public static CompanyDetails get(SkippitFile logo, Long userId) {
        return CompanyDetails
                .builder()
                .status(Status.DRAFT)
                .logo(logo)
                .user(TransformUser.get(userId))
                .build();
    }

	/**
	 * Transform CompanyDetails to CompanyDetailsDto
	 *
	 * @param entity The entity to be transformed
	 * @return The transformed dto
	 */
	public static CompanyDetailsDto toDto(CompanyDetails entity) {
		return CompanyDetailsDto.builder()
				.id(entity.getId())
                .status(entity.getStatus())
                .registeredName(entity.getRegisteredName())
                .brandName(entity.getBrandName())
                .country(Optional.ofNullable(entity.getCountry()).map(TransformCountry::toDto).orElse(null))
                .state(entity.getState())
                .city(entity.getCity())
                .zip(entity.getZip())
                .address(entity.getAddress())
                .address2(entity.getAddress2())
                .phone(TransformPhone.toDto(entity.getPhone()))
                .email(entity.getEmail())
                .vatCode(entity.getVatCode())
                .vatNumber(entity.getVatNumber())
                .directorName(entity.getDirectorName())
                .website(entity.getWebsite())
                .logo(Optional.ofNullable(entity.getLogo()).map(TransformFile::toDto).orElse(null))
                .build();
	}

	/**
	 * Transform CompanyDetailsDto to CompanyDetails
	 *
	 * @param dto The dto to be transformed
	 * @return The transformed entity
	 */
	public static CompanyDetails fromDto(CompanyDetailsDto dto, User user) {
		return CompanyDetails.builder()
                .id(dto.getId())
                .status(Optional.ofNullable(dto.getStatus()).orElse(Status.DRAFT))
                .registeredName(Optional.ofNullable(dto.getRegisteredName()).map(String::trim).orElse(null))
                .brandName(Optional.ofNullable(dto.getBrandName()).map(String::trim).orElse(null))
                .country(Optional.ofNullable(dto.getCountry()).map(CountryDto::getId).map(TransformCountry::getCountry).orElse(null))
                .state(Optional.ofNullable(dto.getState()).map(String::trim).orElse(null))
                .city(Optional.ofNullable(dto.getCity()).map(String::trim).orElse(null))
                .zip(Optional.ofNullable(dto.getZip()).map(String::trim).orElse(null))
                .address(Optional.ofNullable(dto.getAddress()).map(String::trim).orElse(null))
                .address2(Optional.ofNullable(dto.getAddress2()).map(String::trim).orElse(null))
                .phone(TransformPhone.fromDto(dto.getPhone()))
                .email(Optional.ofNullable(dto.getEmail()).map(String::trim).orElse(null))
                .website(Optional.ofNullable(dto.getWebsite()).map(String::trim).orElse(null))
                .vatCode(Optional.ofNullable(dto.getVatCode()).map(String::trim).orElse(null))
                .vatNumber(Optional.ofNullable(dto.getVatNumber()).map(String::trim).orElse(null))
                .directorName(Optional.ofNullable(dto.getDirectorName()).map(String::trim).orElse(null))
                .logo(Optional.ofNullable(dto.getLogo()).map(FileDto::getId).map(TransformFile::get).orElse(null))
				.user(user)
				.build();
	}
}
