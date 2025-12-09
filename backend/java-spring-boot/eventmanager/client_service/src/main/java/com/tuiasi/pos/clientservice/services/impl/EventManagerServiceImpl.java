package com.tuiasi.pos.clientservice.services.impl;

import com.tuiasi.pos.clientservice.domain.dtos.ApiResponse;
import com.tuiasi.pos.clientservice.domain.dtos.EventManagerTicketDto;
import com.tuiasi.pos.clientservice.domain.entities.TicketInfoEntity;
import com.tuiasi.pos.clientservice.services.EventManagerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
@Service
@Slf4j
public class EventManagerServiceImpl  implements EventManagerService {

    private final RestTemplate restTemplate;
    private final String eventManagerBaseUrl;

    public EventManagerServiceImpl(
            RestTemplate restTemplate,
            @Value("${event.service.url}") String eventManagerBaseUrl) {
        this.restTemplate = restTemplate;
        this.eventManagerBaseUrl = eventManagerBaseUrl;
    }

    @Override
    public EventManagerTicketDto createTicketInEventManager(String ticketCode, Integer eventId, Integer packetId) {
        String url = eventManagerBaseUrl + "/tickets/" + ticketCode;

        EventManagerTicketDto requestBody = EventManagerTicketDto.builder()
                .ticketCode(ticketCode)
                .eventId(eventId)
                .packetId(packetId)
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<EventManagerTicketDto> request = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<ApiResponse<EntityModel<EventManagerTicketDto>>> response = restTemplate.exchange(
                    url,
                    HttpMethod.PUT,
                    request,
                    new ParameterizedTypeReference<ApiResponse<EntityModel<EventManagerTicketDto>>>() {}
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                EntityModel<EventManagerTicketDto> entityModel = response.getBody().getData();
                if (entityModel != null && entityModel.getContent() != null) {
                    log.info("Ticket created successfully in Event Manager: {}", ticketCode);
                    return entityModel.getContent();
                }
            }

            throw new RuntimeException("Failed to create ticket in Event Manager");

        } catch (HttpClientErrorException e) {
            log.error("Error creating ticket in Event Manager: {}", e.getMessage());
            throw new RuntimeException("Event Manager error: " + e.getResponseBodyAsString());
        }
    }

    @Override
    public boolean validateTicket(String ticketCode) {
        String url = eventManagerBaseUrl + "/tickets/" + ticketCode;

        try {
            ResponseEntity<ApiResponse<EntityModel<EventManagerTicketDto>>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<EntityModel<EventManagerTicketDto>>>() {}
            );

            return response.getStatusCode().is2xxSuccessful();

        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                return false;
            }
            log.error("Error validating ticket: {}", e.getMessage());
            throw new RuntimeException("Error validating ticket: " + e.getMessage());
        }
    }



    @Override
    public Optional<TicketInfoEntity> getTicketDetails(String ticketCode) {
        String url = eventManagerBaseUrl + "/tickets/" + ticketCode;

        try {
            ResponseEntity<ApiResponse<EntityModel<EventManagerTicketDto>>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<EntityModel<EventManagerTicketDto>>>() {}
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                EntityModel<EventManagerTicketDto> entityModel = response.getBody().getData();
                if (entityModel != null && entityModel.getContent() != null) {
                    EventManagerTicketDto ticket = entityModel.getContent();

                    log.info("Processing ticket details for code: {}, eventId: {}, packetId: {}",
                            ticketCode, ticket.getEventId(), ticket.getPacketId());

                    TicketInfoEntity.TicketInfoEntityBuilder builder = TicketInfoEntity.builder()
                            .code(ticket.getTicketCode());

                    if (ticket.getEventId() != null) {
                        Map<String, Object> eventDetails = getEventDetails(ticket.getEventId());
                        if (eventDetails != null) {
                            builder.eventName((String) eventDetails.get("name"));
                            builder.eventLocation((String) eventDetails.get("location"));

                            builder.packetName(null);
                            builder.packetLocation(null);
                            builder.eventsIncludedInPacket(null);
                        }
                    }

                    if (ticket.getPacketId() != null) {

                        Map<String, Object> packetDetails = getPacketDetails(ticket.getPacketId());

                        builder.packetName((String) packetDetails.get("name"));
                        builder.packetLocation((String) packetDetails.get("location"));

                        // ascundem câmpurile de event
                        builder.eventName(null);
                        builder.eventLocation(null);

                        // lista cu evenimente din pachet
                        List<TicketInfoEntity.EventSummary> summaryList = new ArrayList<>();

                        List<Integer> eventIds = getEventIdsInPacket(ticket.getPacketId());
                        for (Integer id : eventIds) {
                            Map<String, Object> ev = getEventDetails(id);

                            summaryList.add(
                                    new TicketInfoEntity.EventSummary(
                                            (String) ev.get("name"),
                                            (String) ev.get("location")
                                    )
                            );
                        }

                        builder.eventsIncludedInPacket(summaryList);
                    }

                    return Optional.of(builder.build());
                }
            }

            return Optional.empty();

        } catch (HttpClientErrorException e) {
            log.error("Error getting ticket details for {}: {}", ticketCode, e.getMessage());
            return Optional.empty();
        }
    }

    // detalii despre un eveniment folosind GET /events/{eventId}
    private Map<String, Object> getEventDetails(Integer eventId) {
        String url = eventManagerBaseUrl + "/events/" + eventId;

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {

                Map<String, Object> body = response.getBody();
                Object dataObj = body.get("data");

                if (dataObj instanceof Map) {
                    Map<String, Object> data = (Map<String, Object>) dataObj;
                    return data;
                }
            }

            return null;

        } catch (Exception e) {
            log.error("Error fetching event details: {}", e.getMessage());
            return null;
        }
    }

    //  detalii despre un pachet folosind GET /packets/{packetId}
    private Map<String, Object> getPacketDetails(Integer packetId) {
        String url = eventManagerBaseUrl + "/packets/" + packetId;

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {

                Map<String, Object> body = response.getBody();
                Object dataObj = body.get("data");

                if (dataObj instanceof Map) {
                    return (Map<String, Object>) dataObj;
                }
            }

            return null;

        } catch (Exception e) {
            log.error("Error fetching packet details: {}", e.getMessage());
            return null;
        }
    }


    //  lista de evenimente dintr-un pachet folosind  GET /event-packets/{packetId}/events
    private List<Integer> getEventIdsInPacket(Integer packetId) {
        String url = eventManagerBaseUrl + "/event-packets/" + packetId + "/events";

        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, null, Map.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                return List.of();
            }

            Map<String, Object> body = response.getBody();
            Map<String, Object> data = (Map<String, Object>) body.get("data");
            List<Map<String, Object>> content = (List<Map<String, Object>>) data.get("content");

            List<Integer> ids = new ArrayList<>();
            for (Map<String, Object> ep : content) {
                ids.add((Integer) ep.get("event_id"));
            }

            return ids;

        } catch (Exception e) {
            log.error("Error fetching packet events: {}", e.getMessage());
            return List.of();
        }
    }


}
