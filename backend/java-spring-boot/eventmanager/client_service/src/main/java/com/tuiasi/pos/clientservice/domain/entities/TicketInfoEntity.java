package com.tuiasi.pos.clientservice.domain.entities;

import lombok.*;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonInclude;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TicketInfoEntity {

    private String code;

    //  pentru bilete la eveniment
    private String eventName;
    private String eventLocation;

    // pentru bilete la pachet
    private String packetName;
    private String packetLocation;

    private List<EventSummary> eventsIncludedInPacket;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class EventSummary {
        private String name;
        private String location;
    }
}


