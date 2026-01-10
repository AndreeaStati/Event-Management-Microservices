package com.tuiasi.pos.eventmanager.controllers;

import com.tuiasi.pos.eventmanager.ApiResult;
import com.tuiasi.pos.eventmanager.config.assemblers.TicketModelAssembler;
import com.tuiasi.pos.eventmanager.domain.dtos.TicketDto;
import com.tuiasi.pos.eventmanager.services.EventService;
import com.tuiasi.pos.eventmanager.services.PacketService;
import com.tuiasi.pos.eventmanager.services.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Tag(name = "Tickets", description = "CRUD operations and related resources for tickets")
@RestController
@RequestMapping("/api/event-manager/")
public class TicketController
{

    private final TicketService ticketService;
    private final EventService eventService;
    private final PacketService packetService;
    private final TicketModelAssembler ticketAssembler;

    @Autowired
    public TicketController(
            TicketService ticketService,
            EventService eventService,
            PacketService packetService, TicketModelAssembler ticketAssembler)
    {
       this.ticketService = ticketService;
       this.eventService = eventService;
       this.packetService = packetService;
       this.ticketAssembler = ticketAssembler;
    }

    @Operation(
            summary = "Get all tickets",
            description = "Retrieves all tickets from the system"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tickets retrieved successfully")
    })
    @GetMapping("/tickets")
    public ResponseEntity<ApiResult<CollectionModel<EntityModel<TicketDto>>>> getAllTickets() {

        List<TicketDto> tickets = ticketService.findAll();

        if (tickets.isEmpty()) {
            return ResponseEntity.ok(
                    new ApiResult<>("No tickets found.", null)
            );
        }

        CollectionModel<EntityModel<TicketDto>> collectionModel =
                ticketAssembler.toCollectionModel(tickets);

        ApiResult<CollectionModel<EntityModel<TicketDto>>> response =
                new ApiResult<>("Tickets retrieved successfully", collectionModel);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Get ticket by code",
            description = "Retrieves a ticket using its unique ticket code"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ticket retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Ticket not found")
    })
    @GetMapping("/tickets/{code}")
    public ResponseEntity<ApiResult<EntityModel<TicketDto>>> getTicket(
            @Parameter(description = "Unique ticket code", required = true)
            @PathVariable("code") String code) {

        Optional<TicketDto> foundTicket = ticketService.findById(code);

        if (foundTicket.isEmpty()){
            ApiResult<EntityModel<TicketDto>> response =
                    new ApiResult<>("Ticket not found with code " + code, null);

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        EntityModel<TicketDto> model = ticketAssembler.toModel(foundTicket.get());

        ApiResult<EntityModel<TicketDto>> response =
                new ApiResult<>("Ticket found successfully", model);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Create or update a ticket",
            description = """
                Creates a new ticket or updates an existing one.
                A ticket must be associated with either an event or a packet, but not both.
                """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ticket updated successfully"),
            @ApiResponse(responseCode = "201", description = "Ticket created successfully"),
            @ApiResponse(responseCode = "404", description = "Event or packet not found"),
            @ApiResponse(responseCode = "422", description = "Invalid ticket association"),
            @ApiResponse(responseCode = "500", description = "Unexpected internal server error")
    })
    @PutMapping(path = "/tickets/{ticketCode}")
    public ResponseEntity<ApiResult<EntityModel<TicketDto>>> createTicket(
            @Parameter(description = "Unique ticket code", required = true)
            @PathVariable("ticketCode") String ticketCode,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Ticket payload",
                    required = true
            )
            @RequestBody TicketDto ticketDto
    ) {

        ticketDto.setTicketCode(ticketCode);

        if ((ticketDto.getEventId() == null && ticketDto.getPacketId() == null) ||
                (ticketDto.getEventId() != null && ticketDto.getPacketId() != null)) {

            ApiResult<EntityModel<TicketDto>> errorResponse =
                    new ApiResult<>("Ticket must have either event_id or packet_id, but not both", null);
            return ResponseEntity.unprocessableEntity().body(errorResponse); // 422
        }

        // validare eveniment existent
        if (ticketDto.getEventId() != null) {
            boolean eventExists = eventService.findById(ticketDto.getEventId()).isPresent();
            if (!eventExists) {
                ApiResult<EntityModel<TicketDto>> errorResponse =
                        new ApiResult<>("Event with ID " + ticketDto.getEventId() + " does not exist", null);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse); // 404
            }
        }

        // validare packet existent
        if (ticketDto.getPacketId() != null) {
            boolean packetExists = packetService.findById(ticketDto.getPacketId()).isPresent();
            if (!packetExists) {
                ApiResult<EntityModel<TicketDto>> errorResponse =
                        new ApiResult<>("Packet with ID " + ticketDto.getPacketId() + " does not exist", null);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse); // 404
            }
        }

        try {
            // verificare daca biletul exista deja
            boolean exists = ticketService.existsById(ticketCode);

            TicketDto savedDto = ticketService.createTicket(ticketDto);

            EntityModel<TicketDto> entityModel = ticketAssembler.toModel(savedDto);

            ApiResult<EntityModel<TicketDto>> response =
                    new ApiResult<>(exists ? "Ticket updated successfully"
                            : "Ticket created successfully",
                            entityModel);

            if (!exists) {
                // ticket nou -> 201
                return ResponseEntity.created(
                        linkTo(methodOn(TicketController.class)
                                .getTicket(ticketCode)).toUri()
                ).body(response);
            }

            // ticket existent deja -> 200 ok
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ApiResult<EntityModel<TicketDto>> errorResponse =
                    new ApiResult<>("Unexpected error while creating ticket: " + e.getMessage(), null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse); // 500
        }
    }

    @Operation(
            summary = "Delete ticket by code",
            description = "Deletes a ticket identified by its unique code"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ticket deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Ticket not found"),
            @ApiResponse(responseCode = "500", description = "Unexpected internal server error")
    })
    @DeleteMapping("/tickets/{code}")
    public ResponseEntity<ApiResult<EntityModel<TicketDto>>> deleteTicket(
            @Parameter(description = "Unique ticket code", required = true)
            @PathVariable String code) {

        Optional<TicketDto> foundTicket = ticketService.findById(code);

        if (foundTicket.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResult<>("Ticket not found with code " + code, null)); // 404
        }

        try {
            ticketService.deleteById(code);

            EntityModel<TicketDto> entityModel = ticketAssembler.toModel(foundTicket.get());

            ApiResult<EntityModel<TicketDto>> successResponse =
                    new ApiResult<>("Ticket deleted successfully", entityModel); // 200

            return ResponseEntity.ok(successResponse);

        } catch (Exception e) {
            ApiResult<EntityModel<TicketDto>> errorResponse =
                    new ApiResult<>("Unexpected error while deleting ticket: " + e.getMessage(), null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse); // 500
        }
    }
}
