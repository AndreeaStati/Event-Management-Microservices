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
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/event-manager/")
public class TicketController
{

    private final TicketService ticketService;
    private final Mapper<TicketEntity, TicketDto> ticketMapper;
    private final EventService eventService;
    private final PacketService packetService;
    private final TicketModelAssembler ticketAssembler;

    @Autowired
    public TicketController(
            TicketService ticketService,
            Mapper<TicketEntity, TicketDto> ticketMapper,
            EventService eventService,
            PacketService packetService, TicketModelAssembler ticketAssembler)
    {
       this.ticketMapper = ticketMapper;
       this.ticketService = ticketService;
       this.eventService = eventService;
       this.packetService = packetService;
       this.ticketAssembler = ticketAssembler;
    }

    @GetMapping("/tickets")
    public ResponseEntity<ApiResponse<CollectionModel<EntityModel<TicketDto>>>> getAllTickets() {

        List<TicketEntity> tickets = ticketService.findAll();

        if (tickets.isEmpty()) {
            new ApiResponse<>("No tickets found.", null);        }

        List<TicketDto> dtos = tickets.stream()
                .map(ticketMapper::mapTo)
                .collect(Collectors.toList());

        CollectionModel<EntityModel<TicketDto>> collectionModel =
                ticketAssembler.toCollectionModel(dtos);

        ApiResponse<CollectionModel<EntityModel<TicketDto>>> response =
                new ApiResponse<>("Tickets retrieved successfully", collectionModel);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/tickets/{code}")
    public ResponseEntity<ApiResponse<EntityModel<TicketDto>>> getTicket(
            @PathVariable("code") String code) {

        Optional<TicketEntity> foundTicket = ticketService.findById(code);

        if (foundTicket.isEmpty()){
            ApiResponse<EntityModel<TicketDto>> response =
                    new ApiResponse<>("Ticket not found with code " + code, null);

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        TicketDto dto = ticketMapper.mapTo(foundTicket.get());

        EntityModel<TicketDto> model = ticketAssembler.toModel(dto);

        ApiResponse<EntityModel<TicketDto>> response =
                new ApiResponse<>("Ticket found successfully", model);

        return ResponseEntity.ok(response);
    }

    @PostMapping(path = "/tickets")
    public ResponseEntity<ApiResponse<EntityModel<TicketDto>>> createTicket(
            @RequestBody TicketDto ticketDto) {

        if ((ticketDto.getEventId() == null && ticketDto.getPacketId() == null) ||
                (ticketDto.getEventId() != null && ticketDto.getPacketId() != null)) {

            ApiResponse<EntityModel<TicketDto>> errorResponse =
                    new ApiResponse<>("Ticket must have either event_id or packet_id, but not both", null);
            return ResponseEntity.unprocessableEntity().body(errorResponse); // 422
        }

        if (ticketDto.getEventId() != null) {
            boolean eventExists = eventService.findById(ticketDto.getEventId()).isPresent();
            if (!eventExists) {
                ApiResponse<EntityModel<TicketDto>> errorResponse =
                        new ApiResponse<>("Event with ID " + ticketDto.getEventId() + " does not exist", null);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse); // 404
            }
        }

        if (ticketDto.getPacketId() != null) {
            boolean packetExists = packetService.findById(ticketDto.getPacketId()).isPresent();
            if (!packetExists) {
                ApiResponse<EntityModel<TicketDto>> errorResponse =
                        new ApiResponse<>("Packet with ID " + ticketDto.getPacketId() + " does not exist", null);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse); // 404
            }
        }

        try {
            TicketEntity ticketEntity = ticketMapper.mapFrom(ticketDto);
            TicketEntity savedTicket = ticketService.createTicket(ticketEntity);

            TicketDto savedDto = ticketMapper.mapTo(savedTicket);
            EntityModel<TicketDto> entityModel = ticketAssembler.toModel(savedDto);

            ApiResponse<EntityModel<TicketDto>> response =
                    new ApiResponse<>("Ticket created successfully", entityModel);

            return ResponseEntity.created(
                            linkTo(methodOn(TicketController.class)
                                    .getTicket(savedDto.getTicketCode())).toUri())
                    .body(response); // 201

        } catch (Exception e) {
            ApiResponse<EntityModel<TicketDto>> errorResponse =
                    new ApiResponse<>("Unexpected error while creating ticket: " + e.getMessage(), null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse); // 500
        }
    }


    @DeleteMapping("/tickets/{code}")
    public ResponseEntity<ApiResponse<EntityModel<TicketDto>>> deleteTicket(@PathVariable String code) {
        Optional<TicketEntity> foundTicket = ticketService.findById(code);

        if (foundTicket.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>("Ticket not found with code " + code, null)); // 404
        }

        try {
            ticketService.deleteById(code);

            TicketDto deletedDto = ticketMapper.mapTo(foundTicket.get());
            EntityModel<TicketDto> entityModel = ticketAssembler.toModel(deletedDto);

            return ResponseEntity.ok(
                    new ApiResponse<>("Ticket deleted successfully", entityModel)); // 200

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Unexpected error while deleting ticket: " + e.getMessage(), null)); // 500
        }
    }
}
