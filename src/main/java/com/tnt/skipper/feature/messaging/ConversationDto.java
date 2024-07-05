package com.tnt.skipper.feature.messaging;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.dto.booking.BookingDto;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@EqualsAndHashCode
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ConversationDto implements Serializable {
    private Long id;
    private UserDto participant1; // client
    private UserDto participant2; // business
    private MessageDto lastMessage;
    private LocalDateTime updatedAt;
    private BookingDto booking;
}
