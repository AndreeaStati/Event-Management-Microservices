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
@Schema(description = "Event data transfer object")
public class EventDto {

    @Schema(
            description = "Unique identifier of the event",
            example = "1",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty("event_id")
    private Integer eventId;

    @Schema(
            description = "Identifier of the event owner",
            example = "42"
    )
    @JsonProperty("owner_id")
    private Integer ownerId;

    @Schema(
            description = "Name of the event",
            example = "Java Conference 2025",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String name;

    @Schema(
            description = "Location where the event takes place",
            example = "Cluj"
    )
    private String location;

    @Schema(
            description = "Detailed description of the event",
            example = "Annual conference focused on Java and Spring technologies"
    )
    private String description;

    @Schema(
            description = "Total number of available seats for the event",
            example = "250"
    )
    private Integer seats;
}
