package com.tuiasi.pos.clientservice.services.impl;

import com.tuiasi.pos.clientservice.domain.dtos.ApiResponse;
import com.tuiasi.pos.clientservice.domain.dtos.EventManagerTicketDto;
import com.tuiasi.pos.clientservice.domain.entities.TicketInfoEntity;
import com.tuiasi.pos.clientservice.security.ServiceTokenProvider;
import com.tuiasi.pos.clientservice.services.EventManagerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@Slf4j
public class EventManagerServiceImpl implements EventManagerService {

    private final RestTemplate restTemplate;
    private final String eventManagerBaseUrl;
    private final ServiceTokenProvider tokenProvider;

    public EventManagerServiceImpl(RestTemplate restTemplate,
                                   @Value("${event.service.url}") String eventManagerBaseUrl,
                                   ServiceTokenProvider tokenProvider) {
        this.restTemplate = restTemplate;
        this.eventManagerBaseUrl = eventManagerBaseUrl;
        this.tokenProvider = tokenProvider;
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
            return doCreateTicket(url, request);

        } catch (HttpClientErrorException.Unauthorized e) {
            tokenProvider.refreshToken();         // token nou
            return doCreateTicket(url, request);  // retry (interceptor pune tokenul nou)

        } catch (HttpClientErrorException e) {
            log.error("Event Manager error: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Event Manager error: " + e.getResponseBodyAsString());
        }
    }

    private EventManagerTicketDto doCreateTicket(String url, HttpEntity<EventManagerTicketDto> request) {
        ResponseEntity<ApiResponse<EntityModel<EventManagerTicketDto>>> response =
                restTemplate.exchange(url, HttpMethod.PUT, request, new ParameterizedTypeReference<>() {});

        var body = response.getBody();
        if (response.getStatusCode().is2xxSuccessful()
                && body != null && body.getData() != null && body.getData().getContent() != null) {
            return body.getData().getContent();
        }
        throw new RuntimeException("Failed to create ticket in Event Manager");
    }

    @Override
    public boolean validateTicket(String ticketCode) {
        String url = eventManagerBaseUrl + "/tickets/" + ticketCode;

        try {
            restTemplate.exchange(url, HttpMethod.GET, HttpEntity.EMPTY,
                    new ParameterizedTypeReference<ApiResponse<EntityModel<EventManagerTicketDto>>>() {});
            return true;

        } catch (HttpClientErrorException.Unauthorized e) {
            tokenProvider.refreshToken();
            try {
                restTemplate.exchange(url, HttpMethod.GET, HttpEntity.EMPTY,
                        new ParameterizedTypeReference<ApiResponse<EntityModel<EventManagerTicketDto>>>() {});
                return true;
            } catch (HttpClientErrorException.NotFound nf) {
                return false;
            }

        } catch (HttpClientErrorException.NotFound e) {
            return false;
        }
    }

    @Override
    public Optional<TicketInfoEntity> getTicketDetails(String ticketCode) {
        String url = eventManagerBaseUrl + "/tickets/" + ticketCode;

        try {
            ResponseEntity<ApiResponse<EntityModel<EventManagerTicketDto>>> response =
                    restTemplate.exchange(url, HttpMethod.GET, HttpEntity.EMPTY,
                            new ParameterizedTypeReference<ApiResponse<EntityModel<EventManagerTicketDto>>>() {});

            return buildTicketInfo(ticketCode, response);

        } catch (HttpClientErrorException.Unauthorized e) {
            tokenProvider.refreshToken();
            ResponseEntity<ApiResponse<EntityModel<EventManagerTicketDto>>> response =
                    restTemplate.exchange(url, HttpMethod.GET, HttpEntity.EMPTY,
                            new ParameterizedTypeReference<ApiResponse<EntityModel<EventManagerTicketDto>>>() {});
            return buildTicketInfo(ticketCode, response);

        } catch (HttpClientErrorException e) {
            log.error("Error getting ticket details for {}: {}", ticketCode, e.getMessage());
            return Optional.empty();
        }
    }

    private Optional<TicketInfoEntity> buildTicketInfo(
            String ticketCode,
            ResponseEntity<ApiResponse<EntityModel<EventManagerTicketDto>>> response
    ) {
        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) return Optional.empty();

        EntityModel<EventManagerTicketDto> entityModel = response.getBody().getData();
        if (entityModel == null || entityModel.getContent() == null) return Optional.empty();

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
            if (packetDetails != null) {
                builder.packetName((String) packetDetails.get("name"));
                builder.packetLocation((String) packetDetails.get("location"));
            }

            builder.eventName(null);
            builder.eventLocation(null);

            List<TicketInfoEntity.EventSummary> summaryList = new ArrayList<>();
            for (Integer id : getEventIdsInPacket(ticket.getPacketId())) {
                Map<String, Object> ev = getEventDetails(id);
                if (ev != null) {
                    summaryList.add(new TicketInfoEntity.EventSummary(
                            (String) ev.get("name"),
                            (String) ev.get("location")
                    ));
                }
            }
            builder.eventsIncludedInPacket(summaryList);
        }

        return Optional.of(builder.build());
    }

    private Map<String, Object> getEventDetails(Integer eventId) {
        String url = eventManagerBaseUrl + "/events/" + eventId;

        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, HttpEntity.EMPTY, Map.class);
            return extractDataMap(response);

        } catch (HttpClientErrorException.Unauthorized e) {
            tokenProvider.refreshToken();
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, HttpEntity.EMPTY, Map.class);
            return extractDataMap(response);

        } catch (Exception e) {
            log.error("Error fetching event details: {}", e.getMessage());
            return null;
        }
    }

    private Map<String, Object> getPacketDetails(Integer packetId) {
        String url = eventManagerBaseUrl + "/packets/" + packetId;

        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, HttpEntity.EMPTY, Map.class);
            return extractDataMap(response);

        } catch (HttpClientErrorException.Unauthorized e) {
            tokenProvider.refreshToken();
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, HttpEntity.EMPTY, Map.class);
            return extractDataMap(response);

        } catch (Exception e) {
            log.error("Error fetching packet details: {}", e.getMessage());
            return null;
        }
    }

    private List<Integer> getEventIdsInPacket(Integer packetId) {
        String url = eventManagerBaseUrl + "/event-packets/" + packetId + "/events";

        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, HttpEntity.EMPTY, Map.class);
            return extractEventIds(response);

        } catch (HttpClientErrorException.Unauthorized e) {
            tokenProvider.refreshToken();
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, HttpEntity.EMPTY, Map.class);
            return extractEventIds(response);

        } catch (Exception e) {
            log.error("Error fetching packet events: {}", e.getMessage());
            return List.of();
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> extractDataMap(ResponseEntity<Map> response) {
        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) return null;

        Object dataObj = response.getBody().get("data");
        if (dataObj instanceof Map<?, ?> m) {
            return (Map<String, Object>) m;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private List<Integer> extractEventIds(ResponseEntity<Map> response) {
        Map<String, Object> data = extractDataMap(response);
        if (data == null) return List.of();

        Object contentObj = data.get("content");
        if (!(contentObj instanceof List<?> content)) return List.of();

        List<Integer> ids = new ArrayList<>();
        for (Object item : content) {
            if (item instanceof Map<?, ?> row) {
                Object eventIdObj = ((Map<?, ?>) row).get("event_id");
                if (eventIdObj instanceof Integer i) ids.add(i);
                else if (eventIdObj instanceof Number n) ids.add(n.intValue());
            }
        }
        return ids;
    }
}
