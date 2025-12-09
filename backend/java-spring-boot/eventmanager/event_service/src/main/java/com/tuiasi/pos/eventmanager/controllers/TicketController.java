package com.tuiasi.pos.eventmanager.controllers;

import com.tuiasi.pos.eventmanager.ApiResponse;
import com.tuiasi.pos.eventmanager.config.assemblers.TicketModelAssembler;
import com.tuiasi.pos.eventmanager.domain.dtos.TicketDto;
import com.tuiasi.pos.eventmanager.domain.entities.TicketEntity;
import com.tuiasi.pos.eventmanager.mappers.Mapper;
import com.tuiasi.pos.eventmanager.services.EventService;
import com.tuiasi.pos.eventmanager.services.PacketService;
import com.tuiasi.pos.eventmanager.services.TicketService;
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

    @GetMapping("/tickets")
    public ResponseEntity<ApiResponse<CollectionModel<EntityModel<TicketDto>>>> getAllTickets() {

        List<TicketDto> tickets = ticketService.findAll();

        if (tickets.isEmpty()) {
            return ResponseEntity.ok(
                    new ApiResponse<>("No tickets found.", null)
            );
        }

        CollectionModel<EntityModel<TicketDto>> collectionModel =
                ticketAssembler.toCollectionModel(tickets);

        ApiResponse<CollectionModel<EntityModel<TicketDto>>> response =
                new ApiResponse<>("Tickets retrieved successfully", collectionModel);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/tickets/{code}")
    public ResponseEntity<ApiResponse<EntityModel<TicketDto>>> getTicket(
            @PathVariable("code") String code) {

        Optional<TicketDto> foundTicket = ticketService.findById(code);

        if (foundTicket.isEmpty()){
            ApiResponse<EntityModel<TicketDto>> response =
                    new ApiResponse<>("Ticket not found with code " + code, null);

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        EntityModel<TicketDto> model = ticketAssembler.toModel(foundTicket.get());

        ApiResponse<EntityModel<TicketDto>> response =
                new ApiResponse<>("Ticket found successfully", model);

        return ResponseEntity.ok(response);
    }

    @PutMapping(path = "/tickets/{ticketCode}")
    public ResponseEntity<ApiResponse<EntityModel<TicketDto>>> createTicket(
            @PathVariable String ticketCode,
            @RequestBody TicketDto ticketDto
    ) {

        ticketDto.setTicketCode(ticketCode);

        if ((ticketDto.getEventId() == null && ticketDto.getPacketId() == null) ||
                (ticketDto.getEventId() != null && ticketDto.getPacketId() != null)) {

            ApiResponse<EntityModel<TicketDto>> errorResponse =
                    new ApiResponse<>("Ticket must have either event_id or packet_id, but not both", null);
            return ResponseEntity.unprocessableEntity().body(errorResponse); // 422
        }

        // validare eveniment existent
        if (ticketDto.getEventId() != null) {
            boolean eventExists = eventService.findById(ticketDto.getEventId()).isPresent();
            if (!eventExists) {
                ApiResponse<EntityModel<TicketDto>> errorResponse =
                        new ApiResponse<>("Event with ID " + ticketDto.getEventId() + " does not exist", null);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse); // 404
            }
        }

        // validare packet existent
        if (ticketDto.getPacketId() != null) {
            boolean packetExists = packetService.findById(ticketDto.getPacketId()).isPresent();
            if (!packetExists) {
                ApiResponse<EntityModel<TicketDto>> errorResponse =
                        new ApiResponse<>("Packet with ID " + ticketDto.getPacketId() + " does not exist", null);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse); // 404
            }
        }

        try {
            // verificare daca biletul exista deja
            boolean exists = ticketService.existsById(ticketCode);

            TicketDto savedDto = ticketService.createTicket(ticketDto);

            EntityModel<TicketDto> entityModel = ticketAssembler.toModel(savedDto);

            ApiResponse<EntityModel<TicketDto>> response =
                    new ApiResponse<>(exists ? "Ticket updated successfully"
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
            ApiResponse<EntityModel<TicketDto>> errorResponse =
                    new ApiResponse<>("Unexpected error while creating ticket: " + e.getMessage(), null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse); // 500
        }
    }

    @DeleteMapping("/tickets/{code}")
    public ResponseEntity<ApiResponse<EntityModel<TicketDto>>> deleteTicket(@PathVariable String code) {

        Optional<TicketDto> foundTicket = ticketService.findById(code);

        if (foundTicket.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>("Ticket not found with code " + code, null)); // 404
        }

        try {
            ticketService.deleteById(code);

            EntityModel<TicketDto> entityModel = ticketAssembler.toModel(foundTicket.get());

            ApiResponse<EntityModel<TicketDto>> successResponse =
                    new ApiResponse<>("Ticket deleted successfully", entityModel); // 200

            return ResponseEntity.ok(successResponse);

        } catch (Exception e) {
            ApiResponse<EntityModel<TicketDto>> errorResponse =
                    new ApiResponse<>("Unexpected error while deleting ticket: " + e.getMessage(), null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse); // 500
        }
    }
}
