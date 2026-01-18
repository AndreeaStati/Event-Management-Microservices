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
@Schema(description = "Event-Packet association (many-to-many join table)")
public class EventPacketDto {

    @Schema(
            description = "Identifier of the packet",
            example = "10",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @JsonProperty("packet_id")
    private Integer packetId;

    @Schema(
            description = "Identifier of the event",
            example = "3",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @JsonProperty("event_id")
    private Integer eventId;
}
