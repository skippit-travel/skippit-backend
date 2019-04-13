package com.tnt.skipper.dto;

import com.tnt.skipper.dto.base.BaseModelDto;
import lombok.Data;

import java.time.LocalDate;

/**
 *
 * @author TnT
 *
 */
@Data
public class SettingsDto extends BaseModelDto {
	private String email;
	private String firstName;
	private String lastName;
	private String passwordOld;
	private String passwordNew;
	private String passwordRepeat;
	private LocalDate passwordLastChanged;
}
