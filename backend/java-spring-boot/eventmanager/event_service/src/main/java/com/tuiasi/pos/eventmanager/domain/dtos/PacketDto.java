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
@Schema(description = "Packet data transfer object")
public class PacketDto {

    @Schema(
            description = "Unique identifier of the packet",
            example = "10",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("packet_id")
    private Integer packetId;

    @Schema(
            description = "Identifier of the packet owner",
            example = "42"
    )
    @JsonProperty("owner_id")
    private Integer ownerId;

    @Schema(
            description = "Name of the packet",
            example = "Conference Pass"
    )
    private String name;

    @Schema(
            description = "Location where the packet events take place",
            example = "Cluj"
    )
    private String location;

    @Schema(
            description = "Description of the packet",
            example = "Access to all conference events"
    )
    private String description;

    @Schema(
            description = "Total number of available seats for the packet",
            example = "500"
    )
    private Integer seats;
}
