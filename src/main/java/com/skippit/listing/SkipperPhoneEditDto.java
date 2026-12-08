package com.skippit.listing;

import com.skippit.common.IsPhoneValid;
import com.skippit.common.PhoneDto;

public record SkipperPhoneEditDto(@IsPhoneValid PhoneDto phone) {
}
