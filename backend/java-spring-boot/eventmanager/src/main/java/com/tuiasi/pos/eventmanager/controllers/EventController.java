package com.tuiasi.pos.eventmanager.controllers;

import com.tuiasi.pos.eventmanager.domain.dto.EventDto;
import com.tuiasi.pos.eventmanager.domain.dto.EventPacketDto;
import com.tuiasi.pos.eventmanager.domain.dto.PacketDto;
import com.tuiasi.pos.eventmanager.domain.dto.TicketDto;
import com.tuiasi.pos.eventmanager.domain.entities.*;
import com.tuiasi.pos.eventmanager.mappers.Mapper;
import com.tuiasi.pos.eventmanager.services.EventPacketService;
import com.tuiasi.pos.eventmanager.services.EventService;
import com.tuiasi.pos.eventmanager.services.PacketService;
import com.tuiasi.pos.eventmanager.services.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/event-manager/")   // Adaugă prefixul pentru toate endpoint-urile
public class EventController {

    private final EventService eventService;
    private final PacketService packetService;
    private final TicketService ticketService;
    private final EventPacketService eventPacketService;

    private final Mapper<EventEntity, EventDto> eventMapper;
    private final Mapper<PacketEntity, PacketDto> packetMapper;
    private final Mapper<TicketEntity, TicketDto> ticketMapper;
    private final Mapper<EventPacketEntity, EventPacketDto> eventPacketMapper;

    @Autowired
    public EventController(EventService eventService,
                           PacketService packetService,
                           TicketService ticketService,
                           EventPacketService eventPacketService,

                           Mapper<EventEntity, EventDto> eventMapper,
                           Mapper<PacketEntity, PacketDto> packetMapper,
                           Mapper<TicketEntity, TicketDto> ticketMapper,
                           Mapper<EventPacketEntity, EventPacketDto> eventPacketMapper) {

        this.eventService = eventService;
        this.packetService = packetService;
        this.ticketService = ticketService;
        this.eventPacketService = eventPacketService;

        this.eventMapper = eventMapper;
        this.packetMapper = packetMapper;
        this.ticketMapper = ticketMapper;
        this.eventPacketMapper = eventPacketMapper;
    }

    @PostMapping(path = "/events")
    public ResponseEntity<Object> createEvent(@RequestBody EventDto eventDto) {

        // Validare payload obligatoriu
        if (eventDto.getName() == null || eventDto.getName().isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", "Event name is required");
            return new ResponseEntity<>(errorResponse, HttpStatus.UNPROCESSABLE_ENTITY); // 422
        }

        //  Vrificare unicitate nume eveniment
        if (eventService.existsByName(eventDto.getName())) {
            Map<String, Object> conflictResponse = new HashMap<>();
            conflictResponse.put("status", "error");
            conflictResponse.put("message", "An event with this name already exists");
            return new ResponseEntity<>(conflictResponse, HttpStatus.CONFLICT); // 409
        }

        //  Mapare DTO -> Entity
        EventEntity eventEntity = eventMapper.mapFrom(eventDto);

        //  Salvare in baza de date
        EventEntity savedEvent = eventService.createEvent(eventEntity);

        //  Pregatire raspuns detaliat
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Event created successfully");
        response.put("event", eventMapper.mapTo(savedEvent));

        return new ResponseEntity<>(response, HttpStatus.CREATED); // 201
    }


    @GetMapping(path = "/events")
    public List<EventDto> getAllEvents() {
        List<EventEntity> eventEntities = eventService.findAll();
        return eventEntities.stream()
                .map(eventMapper::mapTo)
                .collect(Collectors.toList());
    }

    @GetMapping(path = "events/{eventId}")
    public ResponseEntity<EventDto> getEvent(@PathVariable("eventId") Integer eventId) {
        Optional<EventEntity> foundEvent = eventService.findById(eventId);

        if (foundEvent.isPresent()) {
            EventDto eventDto = eventMapper.mapTo(foundEvent.get());

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Event found successfully");
            response.put("data", eventDto);

            return new ResponseEntity<>(eventDto, HttpStatus.OK);
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("meesage", "Event not found with ID " + eventId);

            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping(path = "/events/{eventId}")
    public ResponseEntity<Object> deleteEvent(@PathVariable Integer eventId) {

        Optional<EventEntity> foundEvent = eventService.findById(eventId);

        if (foundEvent.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "status", "error",
                            "message", "Event not found with ID " + eventId + ". Please check the event ID and try again."
                    ));
        }

        try {
            eventService.deleteById(eventId);

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Event deleted successfully",
                    "deletedEvent", eventMapper.mapTo(foundEvent.get())
            ));

        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "status", "error",
                            "message", "Cannot delete event with ID " + eventId
                                    + " because there are related tickets or event-packets. "
                                    + "Please delete those first."
                    ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "status", "error",
                            "message", "Unexpected error while deleting event: " + e.getMessage()
                    ));
        }
    }



    /* -------------------------------------------------------------------------------------------------------------------*/


    @GetMapping(path = "/events/{eventId}/event-packets")
    public ResponseEntity<Object> getEventPackets(@PathVariable Integer eventId) {
        // Verific daca evenimentul exista
        Optional<EventEntity> event = eventService.findById(eventId);
        if (event.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "status", "error",
                            "message", "Event not found with ID " + eventId
                    ));
        }

        // Obtin toate asocierile event-packet pt acest eveniment
        List<EventPacketEntity> eventPackets = eventPacketService.findByEventId(eventId);
        List<EventPacketDto> eventPacketDtos = eventPackets.stream()
                .map(eventPacketMapper::mapTo)
                .collect(Collectors.toList());

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", eventPacketDtos
        ));
    }

    @PostMapping(path = "/events/{eventId}/event-packets")
    public ResponseEntity<Object> addPacketToEvent(
            @PathVariable Integer eventId,
            @RequestBody EventPacketDto eventPacketDto) {

        // verificare existenta eveniment
        Optional<EventEntity> foundEvent = eventService.findById(eventId);
        if (foundEvent.isEmpty())
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "status", "error",
                            "message", "Event with ID " + eventId + " not found"
                    ));
        }

        // Validare: eventId din path trebuie sa corespunda cu cel din DTO
        if (!eventId.equals(eventPacketDto.getEventId())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "status", "error",
                            "message", "Event ID mismatch"
                    ));
        }


        // Verificare existenta pachet
        Optional<PacketEntity> packet = packetService.findById(eventPacketDto.getPacketId());
        if (packet.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "status", "error",
                            "message", "Packet not found with ID " + eventPacketDto.getPacketId()
                    ));
        }

        // Verificare daca asocierea Event-Packet exista deja
        EventPacketId eventPacketId = new EventPacketId(eventId, eventPacketDto.getPacketId());
        if (eventPacketService.existsById(eventPacketId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "status", "error",
                            "message", "Event-Packet association already exists"
                    ));
        }

        // Creare asociere si salvare
        EventPacketEntity eventPacketEntity = EventPacketEntity.builder()
                .eventId(eventPacketDto.getEventId())
                .packetId(eventPacketDto.getPacketId())
                .event(foundEvent.get())
                .packet(packet.get())
                .seats(eventPacketDto.getSeats())
                .build();

        // Salvez asocierea in baza de date
        EventPacketEntity savedEventPacket = eventPacketService.createEventPacket(eventPacketEntity);

        // Returnex un raspuns de succes
        EventPacketDto savedEventPacketDto = eventPacketMapper.mapTo(savedEventPacket);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "status", "success",
                        "message", "Event-Packet association created successfully",
                        "data", savedEventPacketDto
                ));

    }

    @GetMapping("/events/{eventId}/tickets")
    public ResponseEntity<Object> getEventTickets(@PathVariable Integer eventId) {

        // Verifica daca evenimentul exista
        Optional<EventEntity> foundEvent = eventService.findById(eventId);
        if (foundEvent.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "status", "error",
                            "message", "Event not found with ID " + eventId
                    ));
        }

        // obtine toate biletele asociate evenimentului
        List<TicketEntity> tickets = ticketService.findByEventId(eventId);

        if (tickets.isEmpty()) {
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "No tickets found for this event",
                    "data", List.of()
            ));
        }

        // Mapare entitati -> DTO-uri
        List<TicketDto> ticketDtos = tickets.stream()
                .map(ticketMapper::mapTo)
                .collect(Collectors.toList());

        // Returneaza lista intr-un raspuns de succes
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Tickets fetched successfully",
                "data", ticketDtos
        ));
    }

    // pot fi gestionate biletele in functie de evenimentele pt care au fost create
    @GetMapping(path = "/events/{eventId}/tickets/{code}")
    public ResponseEntity<Object> getTicketForEvent(
            @PathVariable Integer eventId,
            @PathVariable String code) {

        // evenimentul exista
        Optional<EventEntity> event = eventService.findById(eventId);
        if (event.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "status", "error",
                            "message", "Event not found with ID " + eventId
                    ));
        }

        //  biletul asociat evenimentului
        Optional<TicketEntity> ticket = ticketService.getTicketForPacket(eventId, code);

        // biletul nu exista
        if (ticket.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "status", "error",
                            "message", "No ticket found for event ID " + eventId + " and code '" + code + "'"
                    ));
        }

        // raspunsul de succes
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Ticket found for the specified event and code",
                "data", ticket.get()
        ));
    }



}
