package com.skippit.dto.booking;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.UserDto;
import com.skippit.dto.base.BaseModelDto;
import com.skippit.dto.product.ProductTeaserResponse;
import com.skippit.feature.messaging.ConversationDto;
import com.skippit.model.book.BookStatus;
import com.skippit.model.book.PaymentStatus;
import com.skippit.model.product.ProductType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class BookingDto extends BaseModelDto {
    private UserDto user;
    private ProductType productType;
    private BookStatus bookStatus;
    private PaymentStatus paymentStatus;
    private Boolean isHighSeason;
    private LocalDateTime insertedAt;

    @NotNull
    private ProductTeaserResponse product;

    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate from;

    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate to;

    @NotNull
    private Integer guests;

    private OfferDto offer;
    private ConversationDto conversation;
    private CancellationDto cancellation;
}
