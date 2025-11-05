package com.tuiasi.pos.eventmanager.controllers;

import com.tuiasi.pos.eventmanager.domain.dto.EventDto;
import com.tuiasi.pos.eventmanager.domain.dto.EventPacketDto;
import com.tuiasi.pos.eventmanager.domain.dto.PacketDto;
import com.tuiasi.pos.eventmanager.domain.entities.*;
import com.tuiasi.pos.eventmanager.exceptions.ResourceNotFoundException;
import com.tuiasi.pos.eventmanager.mappers.Mapper;
import com.tuiasi.pos.eventmanager.services.EventPacketService;
import com.tuiasi.pos.eventmanager.services.EventService;
import com.tuiasi.pos.eventmanager.services.PacketService;
import com.tuiasi.pos.eventmanager.services.TicketService;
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
    private final EventService eventService;
    private final PacketService packetService;
    private final TicketService ticketService;

    private Mapper<EventPacketEntity, EventPacketDto> eventPacketMapper;
    private Mapper<PacketEntity, PacketDto> packetMapper;
    private Mapper<EventEntity, EventDto> eventMapper;

    public EventPacketController(Mapper<EventPacketEntity, EventPacketDto> eventPacketMapper,
                                 Mapper<PacketEntity, PacketDto> packetMapper,
                                 Mapper<EventEntity, EventDto> eventMapper,

                                 EventPacketService eventPacketService,
                                 EventService eventService,
                                 PacketService packetService,
                                 TicketService ticketService)
    {
        this.eventPacketMapper = eventPacketMapper;
        this.eventMapper = eventMapper;
        this.packetMapper = packetMapper;

        this.eventPacketService = eventPacketService;
        this.eventService = eventService;
        this.packetService = packetService;
        this.ticketService = ticketService;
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

    /* ----------------------------------------------------------------------------------------------------------------------------------------------*/

    @GetMapping(path="/event-packets/{packetId}/events")
    public ResponseEntity<Object> getPacketEvents(@PathVariable Integer packetId) {
        Optional<PacketEntity> packet = packetService.findById(packetId);
        if (packet.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "status", "error",
                            "message", "Packet not found with ID " + packetId
                    ));
        }

        List<EventPacketEntity> eventPackets = eventPacketService.findByPacketId(packetId);
        List<EventPacketDto> eventPacketDtos = eventPackets.stream()
                .map(eventPacketMapper::mapTo)
                .collect(Collectors.toList());

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", eventPacketDtos
        ));
    }

    // pot fi gestionate biletele in functie de pachetele de evenimente pt care au fost create
    @GetMapping(path = "/event-packets/{packetId}/tickets/{code}")
    public ResponseEntity<Object> getTicketForPacket(
            @PathVariable Integer packetId,
            @PathVariable String code) {

        // pachetul exista
        Optional<PacketEntity> packet = packetService.findById(packetId);
        if (packet.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "status", "error",
                            "message", "Packet not found with ID " + packetId
                    ));
        }

        //  biletul asociat pachetului
        Optional<TicketEntity> ticket = ticketService.getTicketForPacket(packetId, code);

        // biletul nu exista
        if (ticket.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "status", "error",
                            "message", "No ticket found for packet ID " + packetId + " and code '" + code + "'"
                    ));
        }

        // raspunsul de succes
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Ticket found for the specified packet and code",
                "data", ticket.get()
        ));
    }
}
