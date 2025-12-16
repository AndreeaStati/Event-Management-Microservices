package com.tuiasi.pos.eventmanager.domain.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "Ticket data transfer object")
public class TicketDto {

    @Schema(
            description = "Unique ticket code",
            example = "ABC123XYZ",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @JsonProperty("code")
    private String ticketCode;

    @Schema(
            description = "Identifier of the packet this ticket belongs to (nullable if event_id is set)",
            example = "10",
            nullable = true
    )
    @JsonProperty("packet_id")
    private Integer packetId;

    @Schema(
            description = "Identifier of the event this ticket belongs to (nullable if packet_id is set)",
            example = "3",
            nullable = true
    )
    @JsonProperty("event_id")
    private Integer eventId;
}
