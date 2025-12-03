package com.tuiasi.pos.clientservice.domain.dtos;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketInfoDto {
    private String code;
    private String eventName;
    private String eventLocation;
    private List<String> eventsIncludedInPacket;
}
