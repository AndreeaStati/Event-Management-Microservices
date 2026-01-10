package com.tuiasi.pos.clientservice.domain.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Ticket purchase request")
public class TicketRequestDto {

    @Schema(
            description = "Event ID (nullable if packet_id is set)",
            example = "3",
            nullable = true
    )
    @JsonProperty("event_id")
    private Integer eventId;

    @Schema(
            description = "Packet ID (nullable if event_id is set)",
            example = "10",
            nullable = true
    )
    @JsonProperty("packet_id")
    private Integer packetId;
}

