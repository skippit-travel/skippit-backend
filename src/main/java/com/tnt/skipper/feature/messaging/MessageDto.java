package com.tnt.skipper.feature.messaging;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.UserDto;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.ZonedDateTime;

@Data
@Builder
@EqualsAndHashCode
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class MessageDto implements Serializable {
    private Long id;
    private Long conversationId;
    private String uuid;
    private String content;
    private UserDto sender;
    private MessageStatus status;
    private ZonedDateTime insertedAt;
}
