package com.tuiasi.pos.eventmanager.controllers;

import com.tuiasi.pos.eventmanager.domain.dto.TicketDto;
import com.tuiasi.pos.eventmanager.domain.entities.EventEntity;
import com.tuiasi.pos.eventmanager.domain.entities.PacketEntity;
import com.tuiasi.pos.eventmanager.domain.entities.TicketEntity;
import com.tuiasi.pos.eventmanager.exceptions.ResourceNotFoundException;
import com.tuiasi.pos.eventmanager.mappers.Mapper;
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
@RequestMapping("/api/event-manager/")
public class TicketController
{

    private final TicketService ticketService;
    private final Mapper<TicketEntity, TicketDto> ticketMapper;
    private final EventService eventService;
    private final PacketService packetService;

    @Autowired
    public TicketController(
            TicketService ticketService,
            Mapper<TicketEntity, TicketDto> ticketMapper,
            EventService eventService,
            PacketService packetService)
    {
       this.ticketMapper = ticketMapper;
       this.ticketService = ticketService;
       this.eventService = eventService;
       this.packetService = packetService;
    }

    @GetMapping("/tickets")
    public ResponseEntity<List<TicketDto>> getAllTickets() {
        List<TicketEntity> tickets = ticketService.findAll();
        List<TicketDto> dtos = tickets.stream().map(ticketMapper::mapTo).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/tickets/{code}")
    public ResponseEntity<Object> getTicket(@PathVariable("code") String code) {
        Optional<TicketEntity> foundTicket = ticketService.findById(code);

        if (foundTicket.isPresent()) {
            TicketDto dto = ticketMapper.mapTo(foundTicket.get());
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Ticket found successfully",
                    "data", dto
            ));
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("status", "error", "message", "Ticket not found with code " + code));
    }

    @PostMapping(path = "/tickets")
    public ResponseEntity<Object> createTicket(@RequestBody TicketDto ticketDto) {
        Map<String, Object> response = new HashMap<>();

        if (ticketDto.getEventId() == null || ticketDto.getPacketId() == null) {
            response.put("status", "error");
            response.put("message", "Both event_id and packet_id are required");
            return new ResponseEntity<>(response, HttpStatus.UNPROCESSABLE_ENTITY);
        }

        boolean eventExists = eventService.findById(ticketDto.getEventId()).isPresent();
        boolean packetExists = packetService.findById(ticketDto.getPacketId()).isPresent();

        if (!eventExists) {
            response.put("status", "error");
            response.put("message", "Event with ID " + ticketDto.getEventId() + " does not exist");
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }

        if (!packetExists) {
            response.put("status", "error");
            response.put("message", "Packet with ID " + ticketDto.getPacketId() + " does not exist");
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }

        try {
            TicketEntity ticketEntity = ticketMapper.mapFrom(ticketDto);
            TicketEntity savedTicket = ticketService.createTicket(ticketEntity);

            response.put("status", "success");
            response.put("message", "Ticket created successfully");
            response.put("ticket", ticketMapper.mapTo(savedTicket));

            return new ResponseEntity<>(response, HttpStatus.CREATED);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Unexpected error while creating ticket: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }



    @DeleteMapping("/tickets/{code}")
    public ResponseEntity<Object> deleteTicket(@PathVariable("code") String code) {
        Optional<TicketEntity> foundTicket = ticketService.findById(code);

        if (foundTicket.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("status", "error", "message", "Ticket not found with code " + code));
        }

        ticketService.deleteById(code);

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Ticket deleted successfully",
                "deletedTicket", ticketMapper.mapTo(foundTicket.get())
        ));
    }


}
