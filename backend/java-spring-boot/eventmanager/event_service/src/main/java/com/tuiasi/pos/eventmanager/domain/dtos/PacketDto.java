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
public class PacketDto {
    @JsonProperty("packet_id")
    private Integer packetId;

    @JsonProperty("owner_id")
    private Integer ownerId;

    private String name;

    private String location;

    private String description;

    private Integer seats;
}
