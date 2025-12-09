package com.tuiasi.pos.clientservice.controllers;

import com.tuiasi.pos.clientservice.domain.dtos.ClientDto;
import com.tuiasi.pos.clientservice.domain.dtos.TicketInfoDto;
import com.tuiasi.pos.clientservice.domain.dtos.TicketRequestDto;
import com.tuiasi.pos.clientservice.domain.entities.TicketInfoEntity;
import com.tuiasi.pos.clientservice.services.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/clients")

public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @PostMapping
    public ResponseEntity<ClientDto> createClient(@Valid @RequestBody ClientDto clientDto) {
        ClientDto created = clientService.createClient(clientDto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientDto> getClientById(@PathVariable String id) {
        return clientService.findClientById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<ClientDto>> getAllClients() {
        List<ClientDto> clients = clientService.findAllClients();
        return ResponseEntity.ok(clients);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClientDto> updateClient(
            @PathVariable String id,
            @Valid @RequestBody ClientDto clientDto) {
        try {
            ClientDto updated = clientService.updateClient(id, clientDto);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable String id) {
        try {
            clientService.deleteByClientId(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /* ---------------------------------------------------------------------------------- */

    // achizitionare bilet pt un client
    @PostMapping("/{client_id}/tickets")
    public ResponseEntity<?> purchaseTicket(
            @PathVariable("client_id") String clientId,
            @Valid @RequestBody TicketRequestDto request) {
        try {

            TicketInfoDto ticket = clientService.purchaseTicket(clientId, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(ticket);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // lista de bilete a unui client
    @GetMapping("/{client_id}/tickets")
    public ResponseEntity<?> getClientTickets(@PathVariable("client_id") String clientId) {
        try {
            List<TicketInfoDto> tickets = clientService.getClientTickets(clientId);
            return ResponseEntity.ok(tickets);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }


}