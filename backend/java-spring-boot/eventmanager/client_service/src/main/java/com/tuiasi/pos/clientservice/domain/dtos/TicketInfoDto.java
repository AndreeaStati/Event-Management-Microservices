package com.tuiasi.pos.clientservice.domain.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)

public class TicketInfoDto {
    private String code;

    @JsonProperty("event_name")
    private String eventName;

    @JsonProperty("event_location")
    private String eventLocation;

    @JsonProperty("packet_name")
    private String packetName;

    @JsonProperty("packet_location")
    private String packetLocation;

    @JsonProperty("events_included_in_packet")
    private List<EventSummaryDto> eventsIncludedInPacket;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class EventSummaryDto {
        private String name;
        private String location;
    }
}

