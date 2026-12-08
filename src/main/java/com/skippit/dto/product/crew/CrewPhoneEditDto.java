package com.skippit.dto.product.crew;

import com.skippit.validation.constraints.IsPhoneValid;

public record CrewPhoneEditDto(@IsPhoneValid PhoneDto phone) {
}
