package com.tuiasi.pos.eventmanager.controllers;

import com.tuiasi.pos.eventmanager.ApiResponse;
import com.tuiasi.pos.eventmanager.config.assemblers.EventPacketModelAssembler;
import com.tuiasi.pos.eventmanager.config.assemblers.TicketModelAssembler;
import com.tuiasi.pos.eventmanager.domain.dtos.EventDto;
import com.tuiasi.pos.eventmanager.domain.dtos.EventPacketDto;
import com.tuiasi.pos.eventmanager.domain.dtos.PacketDto;
import com.tuiasi.pos.eventmanager.domain.dtos.TicketDto;
import com.tuiasi.pos.eventmanager.domain.entities.*;
import com.tuiasi.pos.eventmanager.mappers.Mapper;
import com.tuiasi.pos.eventmanager.services.EventPacketService;
import com.tuiasi.pos.eventmanager.services.EventService;
import com.tuiasi.pos.eventmanager.services.PacketService;
import com.tuiasi.pos.eventmanager.services.TicketService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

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
    private Mapper<TicketEntity, TicketDto> ticketMapper;

    private final EventPacketModelAssembler eventPacketAssembler;
    private final TicketModelAssembler ticketAssembler;

    public EventPacketController(Mapper<EventPacketEntity, EventPacketDto> eventPacketMapper,
                                 Mapper<PacketEntity, PacketDto> packetMapper,
                                 Mapper<EventEntity, EventDto> eventMapper,
                                 Mapper<TicketEntity, TicketDto> ticketMapper,

                                 EventPacketService eventPacketService,
                                 EventService eventService,
                                 PacketService packetService,
                                 TicketService ticketService, EventPacketModelAssembler eventPacketAssembler, TicketModelAssembler ticketAssembler)
    {
        this.eventPacketMapper = eventPacketMapper;
        this.eventMapper = eventMapper;
        this.packetMapper = packetMapper;
        this.ticketMapper = ticketMapper;

        this.eventPacketService = eventPacketService;
        this.eventService = eventService;
        this.packetService = packetService;
        this.ticketService = ticketService;
        this.eventPacketAssembler = eventPacketAssembler;
        this.ticketAssembler = ticketAssembler;
    }

    @GetMapping(path = "/event-packets")
    public ResponseEntity<ApiResponse<CollectionModel<EntityModel<EventPacketDto>>>> getAllEventPackets() {

        List<EventPacketDto> eventPackets = eventPacketService.findAll();

        if (eventPackets.isEmpty()) {
            return ResponseEntity.ok(
                    new ApiResponse<>("No event-packets found.", null)
            );
        }

        CollectionModel<EntityModel<EventPacketDto>> collectionModel =
                eventPacketAssembler.toCollectionModel(eventPackets);

        ApiResponse<CollectionModel<EntityModel<EventPacketDto>>> response =
                new ApiResponse<>("Event-packets retrieved successfully", collectionModel);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/event-packets/{packetId}/{eventId}")
    public ResponseEntity<ApiResponse<EntityModel<EventPacketDto>>> getEventPacket(
            @PathVariable Integer packetId,
            @PathVariable Integer eventId) {

        Optional<EventPacketDto> found = eventPacketService.findByPacketIdAndEventId(packetId, eventId);

        if (found.isEmpty()) {
            ApiResponse<EntityModel<EventPacketDto>> notFoundResponse =
                    new ApiResponse<>("Event-Packet association not found for packet_id="
                            + packetId + " and event_id=" + eventId, null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse);
        }

        EntityModel<EventPacketDto> entityModel = eventPacketAssembler.toModel(found.get());

        ApiResponse<EntityModel<EventPacketDto>> response =
                new ApiResponse<>("Event-Packet association found successfully", entityModel);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/event-packets")
    public ResponseEntity<ApiResponse<EntityModel<EventPacketDto>>> createEventPacket(
            @RequestBody EventPacketDto eventPacketDto) {

        // validare input
        if (eventPacketDto.getPacketId() == null || eventPacketDto.getEventId() == null) {
            ApiResponse<EntityModel<EventPacketDto>> errorResponse =
                    new ApiResponse<>("Both packet_id and event_id are required", null);
            return ResponseEntity.unprocessableEntity().body(errorResponse); // 422
        }

        // verificare existenta packet
        Optional<PacketDto> packetOpt = packetService.findById(eventPacketDto.getPacketId());
        if (packetOpt.isEmpty()) {
            ApiResponse<EntityModel<EventPacketDto>> errorResponse =
                    new ApiResponse<>("Packet with ID " + eventPacketDto.getPacketId() + " does not exist", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse); // 404
        }

        // Verificare existenta event
        Optional<EventDto> eventOpt = eventService.findById(eventPacketDto.getEventId());
        if (eventOpt.isEmpty()) {
            ApiResponse<EntityModel<EventPacketDto>> errorResponse =
                    new ApiResponse<>("Event with ID " + eventPacketDto.getEventId() + " does not exist", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse); // 404
        }

        // Verificare daca asocierea exista deja
        EventPacketId id = new EventPacketId(eventPacketDto.getPacketId(), eventPacketDto.getEventId());
        if (eventPacketService.existsById(id)) {
            ApiResponse<EntityModel<EventPacketDto>> errorResponse =
                    new ApiResponse<>("Event-Packet association already exists", null);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse); // 409
        }

        try {
            // Salvare dto
            EventPacketDto savedDto = eventPacketService.createEventPacket(eventPacketDto);

            // HATEOAS
            EntityModel<EventPacketDto> entityModel = eventPacketAssembler.toModel(savedDto);

            ApiResponse<EntityModel<EventPacketDto>> response =
                    new ApiResponse<>("Event-Packet association created successfully", entityModel);

            return ResponseEntity.created(
                            linkTo(methodOn(EventPacketController.class)
                                    .getEventPacket(savedDto.getPacketId(), savedDto.getEventId()))
                                    .toUri())
                    .body(response); // 201

        } catch (Exception e) {
            ApiResponse<EntityModel<EventPacketDto>> errorResponse =
                    new ApiResponse<>("Unexpected error while creating Event-Packet association: " + e.getMessage(), null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse); // 500
        }
    }


    @DeleteMapping("/event-packets/{packetId}/{eventId}")
    public ResponseEntity<ApiResponse<EntityModel<EventPacketDto>>> deleteEventPacket(
            @PathVariable Integer packetId,
            @PathVariable Integer eventId) {

        Optional<EventPacketDto> found = eventPacketService.findByPacketIdAndEventId(packetId, eventId);

        if (found.isEmpty()) {
            ApiResponse<EntityModel<EventPacketDto>> notFoundResponse =
                    new ApiResponse<>("Event-Packet association not found for packet_id=" + packetId +
                            " and event_id=" + eventId, null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse); // 404
        }

        try {
            eventPacketService.deleteByPacketIdAndEventId(packetId, eventId);

            EntityModel<EventPacketDto> entityModel = eventPacketAssembler.toModel(found.get());

            ApiResponse<EntityModel<EventPacketDto>> successsResponse =
                    new ApiResponse<>("Event-Packet association deleted successfully", entityModel);

            return ResponseEntity.ok(successsResponse); // 200

        } catch (Exception e) {
            ApiResponse<EntityModel<EventPacketDto>> errorResponse =
                    new ApiResponse<>("Unexpected error while deleting Event-Packet association: " + e.getMessage(), null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse); // 500
        }
    }

    /* ----------------------------------------------------------------------------------------------------------------------------------------------*/

    @GetMapping(path="/event-packets/{packetId}/events")
    public ResponseEntity<ApiResponse<CollectionModel<EntityModel<EventPacketDto>>>> getPacketEvents(
            @PathVariable Integer packetId) {

        Optional<PacketDto> packet = packetService.findById(packetId);

        if (packet.isEmpty()) {
            ApiResponse<CollectionModel<EntityModel<EventPacketDto>>> notFoundResponse =
                    new ApiResponse<>("Packet not found with ID " + packetId, null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse); // 404
        }

        List<EventPacketDto> eventPackets = eventPacketService.findByPacketId(packetId);

        CollectionModel<EntityModel<EventPacketDto>> collectionModel =
                eventPacketAssembler.toCollectionModel(eventPackets);

        ApiResponse<CollectionModel<EntityModel<EventPacketDto>>> response =
                new ApiResponse<>("Events for packet retrieved successfully", collectionModel);

        return ResponseEntity.ok(response); // 200
    }


    // pot fi gestionate biletele in functie de pachetele de evenimente pt care au fost create
    @GetMapping(path = "/event-packets/{packetId}/tickets/{code}")
    public ResponseEntity<ApiResponse<EntityModel<TicketDto>>> getTicketForPacket(
            @PathVariable Integer packetId,
            @PathVariable String code) {

        Optional<PacketDto> packet = packetService.findById(packetId);
        if (packet.isEmpty()) {
            ApiResponse<EntityModel<TicketDto>> notFoundResponse =
                    new ApiResponse<>("Packet not found with ID " + packetId, null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse); // 404
        }

        // biletul asociat pachetului
        Optional<TicketDto> ticket = ticketService.getTicketForPacket(packetId, code);

        if (ticket.isEmpty()) {
            ApiResponse<EntityModel<TicketDto>> ticketNotFound =
                    new ApiResponse<>("No ticket found for packet ID " + packetId + " and code '" + code + "'", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ticketNotFound); // 404
        }

        // HATEOAS
        EntityModel<TicketDto> model = ticketAssembler.toModel(ticket.get());

        ApiResponse<EntityModel<TicketDto>> response =
                new ApiResponse<>("Ticket found for the specified packet and code", model);

        return ResponseEntity.ok(response); // 200
    }
}
