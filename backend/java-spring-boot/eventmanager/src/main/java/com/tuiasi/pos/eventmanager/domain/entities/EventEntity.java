package com.tuiasi.pos.eventmanager.domain.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EventEntity {
    @JsonProperty("event_id")
    private Integer eventId;

    @JsonProperty("owner_id")
    private Integer ownerId;

    private String name;

    private String location;

    private String description;

    private Integer seats;
}






