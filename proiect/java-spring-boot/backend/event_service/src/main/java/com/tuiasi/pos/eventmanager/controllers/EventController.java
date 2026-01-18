package com.tuiasi.pos.eventmanager.controllers;

import com.tuiasi.pos.eventmanager.ApiResult;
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
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.util.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Tag(name = "Events", description = "CRUD operations and related resources for events")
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

    @Operation(summary = "Get all events", description = "Retrieve events, optionally filtered by name or location")
    @GetMapping("/events")
    public ResponseEntity<ApiResult<CollectionModel<EntityModel<EventDto>>>> getAllEvents(
            @Parameter(description = "Filter by event location")
            @RequestParam(name = "location", required = false) String location,

            @Parameter(description = "Filter by event name")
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
                    new ApiResult<>("No events found for the given filter", null)
            );
        }

        CollectionModel<EntityModel<EventDto>> collectionModel =
                eventAssembler.toCollectionModel(events, location, name);

        ApiResult<CollectionModel<EntityModel<EventDto>>> response =
                new ApiResult<>("Events retrieved successfully", collectionModel);

        return ResponseEntity.ok(response);
    }


    @Operation(
            summary = "Get event by ID",
            description = "Returns details about a specific event using its ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Event not found")
    })
    @GetMapping(path = "events/{eventId}")
    public ResponseEntity<ApiResult<EntityModel<EventDto>>> getEvent(
            @PathVariable("eventId") Integer eventId) {

        Optional<EventDto> foundEvent = eventService.findById(eventId);

        if (foundEvent.isEmpty()) {
            ApiResult<EntityModel<EventDto>> response =
                    new ApiResult<>("Event not found with ID " + eventId, null);

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        EntityModel<EventDto> model = eventAssembler.toModel(foundEvent.get());

        ApiResult<EntityModel<EventDto>> response =
                new ApiResult<>("Event found successfully", model);

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Create a new event")
    @PostMapping(path = "/events")
    public ResponseEntity<ApiResult<EntityModel<EventDto>>> createEvent(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "The event details",
                    required = true
            )
            @RequestBody EventDto eventDto) {

        if (eventDto.getName() == null || eventDto.getName().isEmpty()) {
            ApiResult<EntityModel<EventDto>> errorResponse =
                    new ApiResult<>("Event name is required", null);

            return ResponseEntity.unprocessableEntity().body(errorResponse);
        }

        if (eventService.existsByName(eventDto.getName())) {
            ApiResult<EntityModel<EventDto>> conflictResponse =
                    new ApiResult<>("An event with this name already exists", null);

            return ResponseEntity.status(HttpStatus.CONFLICT).body(conflictResponse);
        }

        EventDto savedDto = eventService.createEvent(eventDto);

        EntityModel<EventDto> entityModel = eventAssembler.toModel(savedDto);

        ApiResult<EntityModel<EventDto>> response =
                new ApiResult<>("Event created successfully", entityModel);

        return ResponseEntity.created(
                        linkTo(methodOn(EventController.class).getEvent(savedDto.getEventId())).toUri())
                .body(response);
    }

    @Operation(
            summary = "Delete event by ID",
            description = "Deletes an event identified by its ID. The event cannot be deleted if it has related tickets or event-packets."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Event not found"),
            @ApiResponse(responseCode = "409", description = "Event cannot be deleted due to existing related data"),
            @ApiResponse(responseCode = "500", description = "Unexpected internal server error")
    })
    @DeleteMapping(path = "/events/{eventId}")
    public ResponseEntity<ApiResult<EntityModel<EventDto>>> deleteEvent(
            @Parameter(description = "ID of the event to be deleted", required = true)
            @PathVariable("eventId") Integer eventId)
    {
        Optional<EventDto> foundEvent = eventService.findById(eventId);

        if (foundEvent.isEmpty()) {
            ApiResult<EntityModel<EventDto>> notFoundResponse =
                    new ApiResult<>("Event not found with ID " + eventId + ". Please check the event ID and try again.", null);

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse);
        }

        try {
            eventService.deleteById(eventId);

            EntityModel<EventDto> entityModel = eventAssembler.toModel(foundEvent.get());

            ApiResult<EntityModel<EventDto>> successResponse =
                    new ApiResult<>("Event deleted successfully", entityModel);

            return ResponseEntity.ok(successResponse);

        } catch (org.springframework.dao.DataIntegrityViolationException e) {

            ApiResult<EntityModel<EventDto>> conflictResponse =
                    new ApiResult<>(
                            "Cannot delete event with ID " + eventId
                                    + " because there are related tickets or event-packets. Please delete those first.", null
                    );
            return ResponseEntity.status(HttpStatus.CONFLICT).body(conflictResponse);

        } catch (Exception e) {
            ApiResult<EntityModel<EventDto>> errorResponse =
                    new ApiResult<>(
                            "Unexpected error while deleting event: "  + e.getMessage(),
                            null
                    );

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /* _______________________________________________________________________________________________________________________________*/


    @Operation(
            summary = "Get all event-packet associations for an event",
            description = "Retrieves a list of all packet associations belonging to a given event."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event-packet associations retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Event not found")
    })
    @GetMapping(path = "/events/{eventId}/event-packets")
    public ResponseEntity<ApiResult<CollectionModel<EntityModel<EventPacketDto>>>> getEventPacketsForEvent(
            @Parameter(description = "ID of the event for which packets are retrieved", required = true)
            @PathVariable("eventId") Integer eventId)
    {

        // Verificare dacă evenimentul exista
        Optional<EventDto> event = eventService.findById(eventId);
        if (event.isEmpty()) {
            ApiResult<CollectionModel<EntityModel<EventPacketDto>>> notFoundResponse =
                    new ApiResult<>("Event not found with ID " + eventId, null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse); // 404
        }

        // Preluare asociere event-packet
        List<EventPacketDto> eventPackets = eventPacketService.findByEventId(eventId);

        // HATEOAS
        CollectionModel<EntityModel<EventPacketDto>> collectionModel =
                eventPacketAssembler.toCollectionModel(eventPackets);

        // raspuns
        ApiResult<CollectionModel<EntityModel<EventPacketDto>>> response =
                new ApiResult<>("Event-Packet associations retrieved successfully", collectionModel);

        return ResponseEntity.ok(response); // 200
    }


    @Operation(
            summary = "Add a packet to an event",
            description = "Creates an Event-Packet association. The packet and event must exist, and the association must not already exist."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Event-Packet association created successfully"),
            @ApiResponse(responseCode = "400", description = "Event ID mismatch in URL and body"),
            @ApiResponse(responseCode = "404", description = "Event or packet not found"),
            @ApiResponse(responseCode = "409", description = "Event-Packet association already exists")
    })


    @PostMapping(path = "/events/{eventId}/event-packets")
    public ResponseEntity<Object> addPacketToEvent(
            @Parameter(description = "ID of the event", required = true)
            @PathVariable("eventId") Integer eventId,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Event-Packet association payload", required = true
            )
            @RequestBody EventPacketDto eventPacketDto)
    {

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
                .body(new ApiResult<>("Event-Packet association created successfully", model));

    }

    @Operation(
            summary = "Get all tickets for an event",
            description = "Retrieves all tickets associated with a specific event ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tickets retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Event not found")
    })
    @GetMapping("/events/{eventId}/tickets")
    public ResponseEntity<ApiResult<CollectionModel<EntityModel<TicketDto>>>> getTicketsForEvent(
            @Parameter(description = "ID of the event for which tickets are retrieved", required = true)
            @PathVariable("eventId") Integer eventId)
    {

        // validare: evenimentul exista
        Optional<EventDto> foundEvent = eventService.findById(eventId);
        if (foundEvent.isEmpty()) {
            ApiResult<CollectionModel<EntityModel<TicketDto>>> notFoundResponse =
                    new ApiResult<>("Event not found with ID " + eventId, null);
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

        ApiResult<CollectionModel<EntityModel<TicketDto>>> response =
                new ApiResult<>(message, collectionModel);

        return ResponseEntity.ok(response);
    }


    @Operation(
            summary = "Get a ticket by event ID and ticket code",
            description = "Retrieves a specific ticket associated with an event using its unique code."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ticket retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Event or ticket not found")
    })
    @GetMapping(path = "/events/{eventId}/tickets/{code}")
    public ResponseEntity<ApiResult<EntityModel<TicketDto>>> getTicketForEvent(
            @Parameter(description = "ID of the event that owns the ticket", required = true)
            @PathVariable("eventId") Integer eventId,

            @Parameter(description = "Unique ticket code", required = true)
            @PathVariable String code)
    {

        // Verificare existenta eveniment
        Optional<EventDto> event = eventService.findById(eventId);
        if (event.isEmpty()) {
            ApiResult<EntityModel<TicketDto>> notFoundResponse =
                    new ApiResult<>("Event not found with ID " + eventId, null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse); // 404
        }

        // Preluare bilet asociat evenimentului
        Optional<TicketDto> ticket = ticketService.getTicketForEvent(eventId, code);
        if (ticket.isEmpty()) {
            ApiResult<EntityModel<TicketDto>> notFoundResponse =
                    new ApiResult<>("No ticket found for event ID " + eventId + " and code '" + code + "'", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse); // 404
        }

        // HATEOAS
        EntityModel<TicketDto> entityModel = ticketAssembler.toModel(ticket.get());

        ApiResult<EntityModel<TicketDto>> response =
                new ApiResult<>("Ticket found for the specified event and code", entityModel);

        return ResponseEntity.ok(response); // 200
    }

}
