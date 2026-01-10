package com.tuiasi.pos.clientservice.controllers;

import com.tuiasi.pos.clientservice.domain.dtos.ClientDto;
import com.tuiasi.pos.clientservice.domain.dtos.TicketInfoDto;
import com.tuiasi.pos.clientservice.domain.dtos.TicketRequestDto;
import com.tuiasi.pos.clientservice.domain.entities.TicketInfoEntity;
import com.tuiasi.pos.clientservice.services.ClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.tags.Tag;


@Tag(
        name = "Clients",
        description = "Operations for managing clients and their purchased tickets"
)
@RestController
@RequestMapping("/api/clients")

public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @Operation(
            summary = "Create a new client",
            description = "Creates a new client profile in the system"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Client created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload")
    })
    @PostMapping
    public ResponseEntity<ClientDto> createClient(@Valid @RequestBody ClientDto clientDto) {
        ClientDto created = clientService.createClient(clientDto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @Operation(
            summary = "Get client by ID",
            description = "Retrieves a client using its unique identifier"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Client retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Client not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ClientDto> getClientById(
            @Parameter(description = "Client ID", required = true)
            @PathVariable("id") String id) {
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
            @PathVariable("id") String id,
            @Valid @RequestBody ClientDto clientDto) {
        try {
            ClientDto updated = clientService.updateClient(id, clientDto);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable("id") String id) {
        try {
            clientService.deleteByClientId(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /* ---------------------------------------------------------------------------------- */

    // achizitionare bilet pt un client
    @Operation(
            summary = "Purchase a ticket for a client",
            description = """
                Purchases a ticket for a client.
                The ticket can be associated with either an event or a packet, but not both.
                """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Ticket purchased successfully"),
            @ApiResponse(responseCode = "422", description = "Invalid ticket request"),
            @ApiResponse(responseCode = "400", description = "Business validation error")
    })
    @PostMapping("/{client_id}/tickets")
    public ResponseEntity<?> purchaseTicket(
            @Parameter(description = "Client ID", required = true)
            @PathVariable("client_id") String clientId,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Ticket purchase request",
                    required = true
            )
            @RequestBody TicketRequestDto request) {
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

    @Operation(
            summary = "Get client tickets",
            description = "Retrieves all tickets purchased by a client"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Client tickets retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Client not found")
    })
    @GetMapping("/{client_id}/tickets")
    public ResponseEntity<?> getClientTickets(
            @Parameter(description = "Client ID", required = true)
            @PathVariable("client_id") String clientId) {
        try {
            List<TicketInfoDto> tickets = clientService.getClientTickets(clientId);
            return ResponseEntity.ok(tickets);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }


}