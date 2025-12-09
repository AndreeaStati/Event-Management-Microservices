package com.tuiasi.pos.clientservice.domain.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

// Ticket Purchase Request Dto

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketRequestDto {
    @JsonProperty("event_id")
    private Integer eventId;

    @JsonProperty("packet_id")
    private Integer packetId;

}


