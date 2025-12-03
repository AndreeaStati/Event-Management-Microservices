package com.tuiasi.pos.eventmanager.domain.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TicketDto {
    @JsonProperty("code")
    private String ticketCode;

    @JsonProperty("packet_id")
    private Integer packetId;

    @JsonProperty("event_id")
    private Integer eventId;
}
