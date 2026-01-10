package com.tuiasi.pos.eventmanager.controllers;

import com.tuiasi.pos.eventmanager.ApiResult;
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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;


@Tag(
        name = "Event-Packets",
        description = "Operations for managing many-to-many associations between events and packets"
)
@RestController
@RequestMapping("/api/event-manager/")
public class EventPacketController {

    private final EventPacketService eventPacketService;
    private final EventService eventService;
    private final PacketService packetService;
    private final TicketService ticketService;

    private final EventPacketModelAssembler eventPacketAssembler;
    private final TicketModelAssembler ticketAssembler;

    public EventPacketController(
            EventPacketService eventPacketService,
            EventService eventService,
            PacketService packetService,
            TicketService ticketService,
            EventPacketModelAssembler eventPacketAssembler,
            TicketModelAssembler ticketAssembler
    )
    {
        this.eventPacketService = eventPacketService;
        this.eventService = eventService;
        this.packetService = packetService;
        this.ticketService = ticketService;
        this.eventPacketAssembler = eventPacketAssembler;
        this.ticketAssembler = ticketAssembler;
    }


    @Operation(
            summary = "Get all event-packet associations",
            description = "Retrieves a paginated list of all Event-Packet associations"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event-Packet associations retrieved successfully")
    })
    @GetMapping(path = "/event-packets")
    public ResponseEntity<ApiResult<CollectionModel<EntityModel<EventPacketDto>>>> getAllEventPackets(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(name="page", defaultValue = "0") int page,

            @Parameter(description = "Number of items per page", example = "10")
            @RequestParam(name = "items_per_page", defaultValue = "10") int size
    ) {

        Pageable pageable = PageRequest.of(page, size);
        Page<EventPacketDto> eventPackets = eventPacketService.findAll(pageable);

        if (eventPackets.isEmpty()) {
            return ResponseEntity.ok(
                    new ApiResult<>("No event-packets found.", null)
            );
        }

        CollectionModel<EntityModel<EventPacketDto>> collectionModel =
                eventPacketAssembler.toCollectionModel(eventPackets.getContent());

        // link next
        if (eventPackets.hasNext()) {
            collectionModel.add(
                    linkTo(methodOn(EventPacketController.class)
                            .getAllEventPackets(page + 1, size))
                            .withRel("next")
            );
        }

        // link previous
        if (eventPackets.hasPrevious()) {
            collectionModel.add(
                    linkTo(methodOn(EventPacketController.class)
                            .getAllEventPackets(page - 1, size))
                            .withRel("previous")
            );
        }

        ApiResult<CollectionModel<EntityModel<EventPacketDto>>> response =
                new ApiResult<>("Event-packets retrieved successfully", collectionModel);

        return ResponseEntity.ok(response);
    }


    @Operation(
            summary = "Get an Event-Packet association",
            description = "Retrieves an Event-Packet association using packet ID and event ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event-Packet association retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Event-Packet association not found")
    })
    @GetMapping("/event-packets/{packetId}/{eventId}")
    public ResponseEntity<ApiResult<EntityModel<EventPacketDto>>> getEventPacket(
            @Parameter(description = "Packet ID", required = true)
            @PathVariable("packetId") Integer packetId,

            @Parameter(description = "Event ID", required = true)
            @PathVariable("eventId") Integer eventId) {

        Optional<EventPacketDto> found = eventPacketService.findByPacketIdAndEventId(packetId, eventId);

        if (found.isEmpty()) {
            ApiResult<EntityModel<EventPacketDto>> notFoundResponse =
                    new ApiResult<>("Event-Packet association not found for packet_id="
                            + packetId + " and event_id=" + eventId, null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse);
        }

        EntityModel<EventPacketDto> entityModel = eventPacketAssembler.toModel(found.get());

        ApiResult<EntityModel<EventPacketDto>> response =
                new ApiResult<>("Event-Packet association found successfully", entityModel);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Create an Event-Packet association",
            description = """
                Creates a many-to-many association between an event and a packet.
                Both the event and the packet must exist.
                The association must not already exist.
                """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Event-Packet association created successfully"),
            @ApiResponse(responseCode = "404", description = "Event or packet not found"),
            @ApiResponse(responseCode = "409", description = "Event-Packet association already exists"),
            @ApiResponse(responseCode = "422", description = "Invalid request payload"),
            @ApiResponse(responseCode = "500", description = "Unexpected internal server error")
    })
    @PostMapping("/event-packets")
    public ResponseEntity<ApiResult<EntityModel<EventPacketDto>>> createEventPacket(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Event-Packet association payload",
                    required = true
            )
            @RequestBody EventPacketDto eventPacketDto) {

        // validare input
        if (eventPacketDto.getPacketId() == null || eventPacketDto.getEventId() == null) {
            ApiResult<EntityModel<EventPacketDto>> errorResponse =
                    new ApiResult<>("Both packet_id and event_id are required", null);
            return ResponseEntity.unprocessableEntity().body(errorResponse); // 422
        }

        // verificare existenta packet
        Optional<PacketDto> packetOpt = packetService.findById(eventPacketDto.getPacketId());
        if (packetOpt.isEmpty()) {
            ApiResult<EntityModel<EventPacketDto>> errorResponse =
                    new ApiResult<>("Packet with ID " + eventPacketDto.getPacketId() + " does not exist", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse); // 404
        }

        // Verificare existenta event
        Optional<EventDto> eventOpt = eventService.findById(eventPacketDto.getEventId());
        if (eventOpt.isEmpty()) {
            ApiResult<EntityModel<EventPacketDto>> errorResponse =
                    new ApiResult<>("Event with ID " + eventPacketDto.getEventId() + " does not exist", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse); // 404
        }

        // Verificare daca asocierea exista deja
        EventPacketId id = new EventPacketId(eventPacketDto.getPacketId(), eventPacketDto.getEventId());
        if (eventPacketService.existsById(id)) {
            ApiResult<EntityModel<EventPacketDto>> errorResponse =
                    new ApiResult<>("Event-Packet association already exists", null);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse); // 409
        }

        try {
            // Salvare dto
            EventPacketDto savedDto = eventPacketService.createEventPacket(eventPacketDto);

            // HATEOAS
            EntityModel<EventPacketDto> entityModel = eventPacketAssembler.toModel(savedDto);

            ApiResult<EntityModel<EventPacketDto>> response =
                    new ApiResult<>("Event-Packet association created successfully", entityModel);

            return ResponseEntity.created(
                            linkTo(methodOn(EventPacketController.class)
                                    .getEventPacket(savedDto.getPacketId(), savedDto.getEventId()))
                                    .toUri())
                    .body(response); // 201

        } catch (Exception e) {
            ApiResult<EntityModel<EventPacketDto>> errorResponse =
                    new ApiResult<>("Unexpected error while creating Event-Packet association: " + e.getMessage(), null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse); // 500
        }
    }


    @Operation(
            summary = "Delete an Event-Packet association",
            description = "Deletes an existing Event-Packet association using packet ID and event ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event-Packet association deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Event-Packet association not found"),
            @ApiResponse(responseCode = "500", description = "Unexpected internal server error")
    })
    @DeleteMapping("/event-packets/{packetId}/{eventId}")
    public ResponseEntity<ApiResult<EntityModel<EventPacketDto>>> deleteEventPacket(
            @Parameter(description = "Packet ID", required = true)
            @PathVariable("packetId") Integer packetId,

            @Parameter(description = "Event ID", required = true)
            @PathVariable("eventId") Integer eventId) {

        Optional<EventPacketDto> found = eventPacketService.findByPacketIdAndEventId(packetId, eventId);

        if (found.isEmpty()) {
            ApiResult<EntityModel<EventPacketDto>> notFoundResponse =
                    new ApiResult<>("Event-Packet association not found for packet_id=" + packetId +
                            " and event_id=" + eventId, null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse); // 404
        }

        try {
            eventPacketService.deleteByPacketIdAndEventId(packetId, eventId);

            EntityModel<EventPacketDto> entityModel = eventPacketAssembler.toModel(found.get());

            ApiResult<EntityModel<EventPacketDto>> successsResponse =
                    new ApiResult<>("Event-Packet association deleted successfully", entityModel);

            return ResponseEntity.ok(successsResponse); // 200

        } catch (Exception e) {
            ApiResult<EntityModel<EventPacketDto>> errorResponse =
                    new ApiResult<>("Unexpected error while deleting Event-Packet association: " + e.getMessage(), null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse); // 500
        }
    }

    /* ----------------------------------------------------------------------------------------------------------------------------------------------*/

    @Operation(
            summary = "Get events for a packet",
            description = "Retrieves all events associated with a specific packet ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Events for packet retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Packet not found")
    })
    @GetMapping(path="/event-packets/{packetId}/events")
    public ResponseEntity<ApiResult<CollectionModel<EntityModel<EventPacketDto>>>> getPacketEvents(
            @Parameter(description = "Packet ID", required = true)
            @PathVariable("packetId") Integer packetId) {

        Optional<PacketDto> packet = packetService.findById(packetId);

        if (packet.isEmpty()) {
            ApiResult<CollectionModel<EntityModel<EventPacketDto>>> notFoundResponse =
                    new ApiResult<>("Packet not found with ID " + packetId, null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse); // 404
        }

        List<EventPacketDto> eventPackets = eventPacketService.findByPacketId(packetId);

        CollectionModel<EntityModel<EventPacketDto>> collectionModel =
                eventPacketAssembler.toCollectionModel(eventPackets);

        ApiResult<CollectionModel<EntityModel<EventPacketDto>>> response =
                new ApiResult<>("Events for packet retrieved successfully", collectionModel);

        return ResponseEntity.ok(response); // 200
    }


    @Operation(
            summary = "Get ticket for a packet",
            description = "Retrieves a ticket associated with a specific packet using the ticket code"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ticket retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Packet or ticket not found")
    })
    @GetMapping(path = "/event-packets/{packetId}/tickets/{code}")
    public ResponseEntity<ApiResult<EntityModel<TicketDto>>> getTicketForPacket(
            @Parameter(description = "Packet ID", required = true)
            @PathVariable("packetId") Integer packetId,

            @Parameter(description = "Unique ticket code", required = true)
            @PathVariable("code") String code) {

        Optional<PacketDto> packet = packetService.findById(packetId);
        if (packet.isEmpty()) {
            ApiResult<EntityModel<TicketDto>> notFoundResponse =
                    new ApiResult<>("Packet not found with ID " + packetId, null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse); // 404
        }

        // biletul asociat pachetului
        Optional<TicketDto> ticket = ticketService.getTicketForPacket(packetId, code);

        if (ticket.isEmpty()) {
            ApiResult<EntityModel<TicketDto>> ticketNotFound =
                    new ApiResult<>("No ticket found for packet ID " + packetId + " and code '" + code + "'", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ticketNotFound); // 404
        }

        // HATEOAS
        EntityModel<TicketDto> model = ticketAssembler.toModel(ticket.get());

        ApiResult<EntityModel<TicketDto>> response =
                new ApiResult<>("Ticket found for the specified packet and code", model);

        return ResponseEntity.ok(response); // 200
    }
}
