package com.skippit.transform.product;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.product.ProductDto;
import com.skippit.dto.product.crew.CrewDto;
import com.skippit.dto.product.yacht.YachtDto;
import com.skippit.model.product.Product;
import com.skippit.model.product.ProductType;
import com.skippit.model.product.crew.Crew;
import com.skippit.model.product.yacht.Yacht;
import com.skippit.transform.TransformOptions;
import com.skippit.transform.TransformUser;
import com.skippit.transform.product.crew.TransformCrew;
import com.skippit.transform.product.yacht.TransformYacht;

public class TransformProduct {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformProduct() {}

    /**
     * Converts a given Product object to a ProductDto in a teaser format based on the type of product.
     *
     * @param product Product
     * @return ProductDto
     */
    public static ProductDto toTeaser(Product product, MediaUrls mediaUrls) {
        if (product instanceof Crew crew) {
            return TransformCrew.toDto(crew, TransformOptions.of(TransformCrew.SKIPPER_TEASER), mediaUrls);
        }
        else if (product instanceof Yacht yacht) {
            return TransformYacht.toDto(yacht, TransformOptions.of(TransformYacht.TEASER), mediaUrls);
        }
        return null;
    }

    /**
     * Converts a Product object to a ProductDto object based on the specified TransformOptions.
     *
     * @param product Product
     * @param options TransformOptions
     * @return ProductDto
     */
    public static ProductDto toDto(Product product, TransformOptions options, MediaUrls mediaUrls) {
        if (ProductType.SKIPPER.equals(product.getDiscriminator())) {
            return populateProductFields((CrewDto.CrewDtoBuilder) CrewDto.builder(), product, options, mediaUrls);
        }
        else if (ProductType.YACHT.equals(product.getDiscriminator())) {
            return populateProductFields((YachtDto.YachtDtoBuilder) YachtDto.builder(), product, options, mediaUrls);
        }
        return populateProductFields((ProductDto.ProductDtoBuilder) ProductDto.builder(), product, options, mediaUrls);
    }

    private static <D extends ProductDto, B extends ProductDto.ProductDtoBuilder<D, B>> D populateProductFields(
            B builder, Product product, TransformOptions options, MediaUrls mediaUrls)
    {
        return builder
                .id(product.getId())
                .type(product.getDiscriminator())
                .status(options.has("status") ? product.getStatus() : null)
                .insertedAt(options.has("id") ? product.getInsertedAt() : null)
                .user(options.has("user") ? TransformUser.toDto(product.getUser(), options.getObject("user"), mediaUrls) : null)
                .build();
    }
}
