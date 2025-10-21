package com.tuiasi.pos.eventmanager.domain.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EventEntity {

    private Integer eventId;

    private Integer ownerId;

    private String name;

    private String location;

    private String description;

    private Integer seats;
}






