package com.tnt.skipper.dto.order;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.product.crew.CrewDto;
import com.tnt.skipper.feature.messaging.ConversationDto;
import com.tnt.skipper.model.book.BookStatus;
import com.tnt.skipper.model.book.PaymentStatus;
import com.tnt.skipper.model.general.Product;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 *
 * @author TnT
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class BookingDto extends BaseModelDto {

	private UserDto user;
    private Product product;
	private BookStatus bookStatus;
    private PaymentStatus paymentStatus;
	protected LocalDateTime insertedAt;

	@NotNull
	private CrewDto crew;

	@NotNull
    private Integer eurocents;
    private Integer commission;
    private Integer vat;
    private Integer total;

	@NotNull
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate from;

	@NotNull
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate to;

    @NotNull
    private Integer guests;

    private ConversationDto conversation;
}
