package com.skippit.dto.product.skipper;

import com.skippit.validation.constraints.IsPhoneValid;

public record SkipperPhoneEditDto(@IsPhoneValid PhoneDto phone) {
}
