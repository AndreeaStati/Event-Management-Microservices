package com.tuiasi.pos.clientservice.domain.entities;

import lombok.*;

import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TicketInfoEntity {

    private String code;
    private String eventName;
    private String eventLocation;
    private List<String> eventsIncludedInPacket;

}
