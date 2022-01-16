package com.tnt.skipper.dto.file;

import lombok.Data;

@Data
public class MediaMetadata {
	// 1 = 0 degrees: the correct orientation, no adjustment is required.
	// 2 = 0 degrees, mirrored: image has been flipped back-to-front.
	// 3 = 180 degrees: image is upside down.
	// 4 = 180 degrees, mirrored: image has been flipped back-to-front and is upside down.
	// 5 = 90 degrees: image has been flipped back-to-front and is on its side.
	// 6 = 90 degrees, mirrored: image is on its side.
	// 7 = 270 degrees: image has been flipped back-to-front and is on its far side.
	// 8 = 270 degrees, mirrored: image is on its far side.
	private Integer orientation = 1;
}
