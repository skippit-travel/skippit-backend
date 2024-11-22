package com.skippit.dto.product;

import com.skippit.dto.UserDto;
import com.skippit.dto.base.BaseModelDto;
import com.skippit.model.product.ProductType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
public class ProductDto extends BaseModelDto {
    private Long id;
    private ProductType type;
    private UserDto user;
}
