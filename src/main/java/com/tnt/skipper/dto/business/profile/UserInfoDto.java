package com.tnt.skipper.dto.business.profile;

import lombok.Data;

import java.io.Serializable;

/**
 * @author TnT
 */
@Data
public class UserInfoDto implements Serializable {
	private Boolean isViewerProfileOwner;
}
