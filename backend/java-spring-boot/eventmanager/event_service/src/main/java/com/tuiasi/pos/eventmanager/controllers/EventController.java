package com.tuiasi.pos.eventmanager.controllers;

import com.tuiasi.pos.eventmanager.ApiResponse;
import com.tuiasi.pos.eventmanager.config.assemblers.EventModelAssembler;
import com.tuiasi.pos.eventmanager.config.assemblers.EventPacketModelAssembler;
import com.tuiasi.pos.eventmanager.config.assemblers.TicketModelAssembler;
import com.tuiasi.pos.eventmanager.domain.dtos.EventDto;
import com.tuiasi.pos.eventmanager.domain.dtos.EventPacketDto;
import com.tuiasi.pos.eventmanager.domain.dtos.PacketDto;
import com.tuiasi.pos.eventmanager.domain.dtos.TicketDto;
import com.tuiasi.pos.eventmanager.domain.entities.*;
import com.tuiasi.pos.eventmanager.services.EventPacketService;
import com.tuiasi.pos.eventmanager.services.EventService;
import com.tuiasi.pos.eventmanager.services.PacketService;
import com.tuiasi.pos.eventmanager.services.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/event-manager/")
public class EventController {

    private final EventService eventService;
    private final PacketService packetService;
    private final TicketService ticketService;
    private final EventPacketService eventPacketService;


    private final EventModelAssembler eventAssembler;
    private final EventPacketModelAssembler eventPacketAssembler;
    private final TicketModelAssembler ticketAssembler;


    @Autowired
    public EventController(EventService eventService,
                           PacketService packetService,
                           TicketService ticketService,
                           EventPacketService eventPacketService,

                           EventModelAssembler eventAssembler,
                           EventPacketModelAssembler eventPacketAssembler,
                           TicketModelAssembler ticketAssembler) {

        this.eventService = eventService;
        this.packetService = packetService;
        this.ticketService = ticketService;
        this.eventPacketService = eventPacketService;

        this.eventAssembler = eventAssembler;
        this.eventPacketAssembler = eventPacketAssembler;
        this.ticketAssembler = ticketAssembler;
    }

    @GetMapping("/events")
    public ResponseEntity<ApiResponse<CollectionModel<EntityModel<EventDto>>>> getAllEvents(
            @RequestParam(name = "location", required = false) String location,
            @RequestParam(name = "name", required = false) String name) {

        List<EventDto> events;

        if (name != null && !name.isEmpty()) {
            events = eventService.findEventsByName(name);
        } else if (location != null && !location.isEmpty()) {
            events = eventService.findEventsByLocation(location);
        } else {
            events = eventService.findAll();
        }

        if (events.isEmpty()) {
            return ResponseEntity.ok(
                    new ApiResponse<>("No events found for the given filter", null)
            );
        }

        CollectionModel<EntityModel<EventDto>> collectionModel =
                eventAssembler.toCollectionModel(events, location, name);

        ApiResponse<CollectionModel<EntityModel<EventDto>>> response =
                new ApiResponse<>("Events retrieved successfully", collectionModel);

        return ResponseEntity.ok(response);
    }

    @GetMapping(path = "events/{eventId}")
    public ResponseEntity<ApiResponse<EntityModel<EventDto>>> getEvent(
            @PathVariable Integer eventId) {

        Optional<EventDto> foundEvent = eventService.findById(eventId);

        if (foundEvent.isEmpty()) {
            ApiResponse<EntityModel<EventDto>> response =
                    new ApiResponse<>("Event not found with ID " + eventId, null);

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        EntityModel<EventDto> model = eventAssembler.toModel(foundEvent.get());

        ApiResponse<EntityModel<EventDto>> response =
                new ApiResponse<>("Event found successfully", model);

        return ResponseEntity.ok(response);
    }

    @PostMapping(path = "/events")
    public ResponseEntity<ApiResponse<EntityModel<EventDto>>> createEvent(
            @RequestBody EventDto eventDto) {

        if (eventDto.getName() == null || eventDto.getName().isEmpty()) {
            ApiResponse<EntityModel<EventDto>> errorResponse =
                    new ApiResponse<>("Event name is required", null);

            return ResponseEntity.unprocessableEntity().body(errorResponse);
        }

        if (eventService.existsByName(eventDto.getName())) {
            ApiResponse<EntityModel<EventDto>> conflictResponse =
                    new ApiResponse<>("An event with this name already exists", null);

            return ResponseEntity.status(HttpStatus.CONFLICT).body(conflictResponse);
        }

        EventDto savedDto = eventService.createEvent(eventDto);

        EntityModel<EventDto> entityModel = eventAssembler.toModel(savedDto);

        ApiResponse<EntityModel<EventDto>> response =
                new ApiResponse<>("Event created successfully", entityModel);

        return ResponseEntity.created(
                        linkTo(methodOn(EventController.class).getEvent(savedDto.getEventId())).toUri())
                .body(response);
    }

    @DeleteMapping(path = "/events/{eventId}")
    public ResponseEntity<ApiResponse<EntityModel<EventDto>>> deleteEvent(
            @PathVariable Integer eventId)
    {
        Optional<EventDto> foundEvent = eventService.findById(eventId);

        if (foundEvent.isEmpty()) {
            ApiResponse<EntityModel<EventDto>> notFoundResponse =
                    new ApiResponse<>("Event not found with ID " + eventId + ". Please check the event ID and try again.", null);

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse);
        }

        try {
            eventService.deleteById(eventId);

            EntityModel<EventDto> entityModel = eventAssembler.toModel(foundEvent.get());

            ApiResponse<EntityModel<EventDto>> successResponse =
                    new ApiResponse<>("Event deleted successfully", entityModel);

            return ResponseEntity.ok(successResponse);

        } catch (org.springframework.dao.DataIntegrityViolationException e) {

            ApiResponse<EntityModel<EventDto>> conflictResponse =
                    new ApiResponse<>(
                            "Cannot delete event with ID " + eventId
                                    + " because there are related tickets or event-packets. Please delete those first.", null
                    );
            return ResponseEntity.status(HttpStatus.CONFLICT).body(conflictResponse);

        } catch (Exception e) {
            ApiResponse<EntityModel<EventDto>> errorResponse =
                    new ApiResponse<>(
                            "Unexpected error while deleting event: "  + e.getMessage(),
                            null
                    );

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /* _______________________________________________________________________________________________________________________________*/


    @GetMapping(path = "/events/{eventId}/event-packets")
    public ResponseEntity<ApiResponse<CollectionModel<EntityModel<EventPacketDto>>>> getEventPacketsForEvent(
            @PathVariable Integer eventId) {

        // Verificare dacă evenimentul exista

        Optional<EventDto> event = eventService.findById(eventId);
        if (event.isEmpty()) {
            ApiResponse<CollectionModel<EntityModel<EventPacketDto>>> notFoundResponse =
                    new ApiResponse<>("Event not found with ID " + eventId, null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse); // 404
        }

        // Preluare asociere event-packet
        List<EventPacketDto> eventPackets = eventPacketService.findByEventId(eventId);

        // HATEOAS
        CollectionModel<EntityModel<EventPacketDto>> collectionModel =
                eventPacketAssembler.toCollectionModel(eventPackets);

        // raspuns
        ApiResponse<CollectionModel<EntityModel<EventPacketDto>>> response =
                new ApiResponse<>("Event-Packet associations retrieved successfully", collectionModel);

        return ResponseEntity.ok(response); // 200
    }


    @PostMapping(path = "/events/{eventId}/event-packets")
    public ResponseEntity<Object> addPacketToEvent(
            @PathVariable Integer eventId,
            @RequestBody EventPacketDto eventPacketDto) {

        // validare: existenta evenimentului
        Optional<EventDto> foundEvent = eventService.findById(eventId);
        if (foundEvent.isEmpty())
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "status", "error",
                            "message", "Event with ID " + eventId + " not found"
                    ));
        }

        // validare: id ul din dto trebuie sa fie identic cu cel din url
        if (!eventId.equals(eventPacketDto.getEventId())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "status", "error",
                            "message", "Event ID mismatch"
                    ));
        }


        // validare: existenta packet
        Optional<PacketDto> packet = packetService.findById(eventPacketDto.getPacketId());
        if (packet.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "status", "error",
                            "message", "Packet not found with ID " + eventPacketDto.getPacketId()
                    ));
        }

        // validare: existenta asociere event-packet
        EventPacketId eventPacketId = new EventPacketId(eventId, eventPacketDto.getPacketId());
        if (eventPacketService.existsById(eventPacketId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "status", "error",
                            "message", "Event-Packet association already exists"
                    ));
        }

        // creare dto
        EventPacketDto savedEventPacket = eventPacketService.createEventPacket(eventPacketDto);

        // hateoas
        EntityModel<EventPacketDto> model = eventPacketAssembler.toModel(savedEventPacket);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Event-Packet association created successfully", model));

    }

    @GetMapping("/events/{eventId}/tickets")
    public ResponseEntity<ApiResponse<CollectionModel<EntityModel<TicketDto>>>> getTicketsForEvent(
            @PathVariable Integer eventId) {

        // validare: evenimentul exista
        Optional<EventDto> foundEvent = eventService.findById(eventId);
        if (foundEvent.isEmpty()) {
            ApiResponse<CollectionModel<EntityModel<TicketDto>>> notFoundResponse =
                    new ApiResponse<>("Event not found with ID " + eventId, null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse);
        }

        // Preluare bilete asociate evenimentului
        List<TicketDto> tickets = ticketService.findByEventId(eventId);

        //  HATEOAS
        CollectionModel<EntityModel<TicketDto>> collectionModel =
                ticketAssembler.toCollectionModel(tickets);

        // raspuns
        String message = tickets.isEmpty()
                ? "No tickets found for this event"
                : "Tickets fetched successfully";

        ApiResponse<CollectionModel<EntityModel<TicketDto>>> response =
                new ApiResponse<>(message, collectionModel);

        return ResponseEntity.ok(response);
    }


    @GetMapping(path = "/events/{eventId}/tickets/{code}")
    public ResponseEntity<ApiResponse<EntityModel<TicketDto>>> getTicketForEvent(
            @PathVariable Integer eventId,
            @PathVariable String code) {

        // Verificare existenta eveniment
        Optional<EventDto> event = eventService.findById(eventId);
        if (event.isEmpty()) {
            ApiResponse<EntityModel<TicketDto>> notFoundResponse =
                    new ApiResponse<>("Event not found with ID " + eventId, null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse); // 404
        }

        // Preluare bilet asociat evenimentului
        Optional<TicketDto> ticket = ticketService.getTicketForEvent(eventId, code);
        if (ticket.isEmpty()) {
            ApiResponse<EntityModel<TicketDto>> notFoundResponse =
                    new ApiResponse<>("No ticket found for event ID " + eventId + " and code '" + code + "'", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse); // 404
        }

        // HATEOAS
        EntityModel<TicketDto> entityModel = ticketAssembler.toModel(ticket.get());

        ApiResponse<EntityModel<TicketDto>> response =
                new ApiResponse<>("Ticket found for the specified event and code", entityModel);

        return ResponseEntity.ok(response); // 200
    }

}
