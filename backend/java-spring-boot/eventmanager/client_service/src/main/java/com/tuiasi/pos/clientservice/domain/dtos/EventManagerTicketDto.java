package com.tuiasi.pos.clientservice.domain.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventManagerTicketDto {
    @JsonProperty("code")
    private String ticketCode;

    @JsonProperty("event_id")
    private Integer eventId;

    @JsonProperty("packet_id")
    private Integer packetId;
}