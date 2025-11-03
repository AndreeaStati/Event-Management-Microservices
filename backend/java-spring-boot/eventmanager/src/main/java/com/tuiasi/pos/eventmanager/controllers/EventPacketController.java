package com.tuiasi.pos.eventmanager.controllers;

import com.tuiasi.pos.eventmanager.domain.dto.EventPacketDto;
import com.tuiasi.pos.eventmanager.domain.entities.EventEntity;
import com.tuiasi.pos.eventmanager.domain.entities.EventPacketEntity;
import com.tuiasi.pos.eventmanager.domain.entities.EventPacketId;
import com.tuiasi.pos.eventmanager.domain.entities.PacketEntity;
import com.tuiasi.pos.eventmanager.exceptions.ResourceNotFoundException;
import com.tuiasi.pos.eventmanager.mappers.Mapper;
import com.tuiasi.pos.eventmanager.services.EventPacketService;
import com.tuiasi.pos.eventmanager.services.EventService;
import com.tuiasi.pos.eventmanager.services.PacketService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/event-manager/")
public class EventPacketController {

    private EventPacketService eventPacketService;
    private Mapper<EventPacketEntity, EventPacketDto> eventPacketMapper;
    private final EventService eventService;
    private final PacketService packetService;


    public EventPacketController(Mapper<EventPacketEntity, EventPacketDto> eventPacketMapper,
                                 EventPacketService eventPacketService,
                                 EventService eventService,
                                 PacketService packetService)
    {
        this.eventPacketMapper = eventPacketMapper;
        this.eventPacketService = eventPacketService;
        this.eventService = eventService;
        this.packetService = packetService;
    }

    @GetMapping(path = "/event-packets")
    public ResponseEntity<List<EventPacketDto>> findAll() {
        List<EventPacketEntity> eventPacketEntities = eventPacketService.findAll();
        List<EventPacketDto> eventPacketDtos = eventPacketEntities.stream()
                .map(eventPacketMapper::mapTo)
                .collect(Collectors.toList());
        return ResponseEntity.ok(eventPacketDtos);
    }

    @GetMapping("/event-packets/{packetId}/{eventId}")
    public ResponseEntity<Object> getEventPacket(
            @PathVariable Integer packetId,
            @PathVariable Integer eventId) {

        Optional<EventPacketEntity> found = eventPacketService.findByPacketIdAndEventId(packetId, eventId);

        if (found.isPresent()) {
            EventPacketDto dto = eventPacketMapper.mapTo(found.get());
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Event-Packet association found",
                    "data", dto
            ));
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "status", "error",
                        "message", "Event-Packet association not found for packet_id=" + packetId + " and event_id=" + eventId
                ));
    }

    @PostMapping("/event-packets")
    public ResponseEntity<Object> createEventPacket(@RequestBody EventPacketDto eventPacketDto) {

        // Validare
        if (eventPacketDto.getPacketId() == null || eventPacketDto.getEventId() == null) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(Map.of(
                            "status", "error",
                            "message", "Both packet_id and event_id are required"
                    ));
        }

        // Verificare existenta packet si event
        PacketEntity packet = packetService.findById(eventPacketDto.getPacketId())
                .orElseThrow(() -> new ResourceNotFoundException("Packet not found with ID " + eventPacketDto.getPacketId()));

        EventEntity event = eventService.findById(eventPacketDto.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with ID " + eventPacketDto.getEventId()));

        // Verificare daca asocierea exista deja
        EventPacketId id = new EventPacketId(eventPacketDto.getPacketId(), eventPacketDto.getEventId());
        if (eventPacketService.existsById(id)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "status", "error",
                            "message", "Event-Packet association already exists"
                    ));
        }

        // Creare entitate
        EventPacketEntity eventPacket = EventPacketEntity.builder()
                .packetId(eventPacketDto.getPacketId())
                .eventId(eventPacketDto.getEventId())
                .packet(packet)
                .event(event)
                .seats(eventPacketDto.getSeats())
                .build();

        // Salvare
        EventPacketEntity saved = eventPacketService.createEventPacket(eventPacket);
        EventPacketDto savedDto = eventPacketMapper.mapTo(saved);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "status", "success",
                        "message", "Event-Packet association created successfully",
                        "data", savedDto
                ));
    }

    @DeleteMapping("/event-packets/{packetId}/{eventId}")
    public ResponseEntity<Object> deleteEventPacket(
            @PathVariable Integer packetId,
            @PathVariable Integer eventId) {

        Optional<EventPacketEntity> found = eventPacketService.findByPacketIdAndEventId(packetId, eventId);

        if (found.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "status", "error",
                            "message", "Event-Packet association not found"
                    ));
        }

        eventPacketService.deleteByPacketIdAndEventId(packetId, eventId);

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Event-Packet association deleted successfully",
                "deletedData", eventPacketMapper.mapTo(found.get())
        ));
    }
}
