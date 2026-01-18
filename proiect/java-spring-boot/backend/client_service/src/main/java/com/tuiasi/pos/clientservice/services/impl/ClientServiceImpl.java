package com.tuiasi.pos.clientservice.services.impl;

import com.tuiasi.pos.clientservice.domain.dtos.ClientDto;
import com.tuiasi.pos.clientservice.domain.dtos.EventManagerTicketDto;
import com.tuiasi.pos.clientservice.domain.dtos.TicketInfoDto;
import com.tuiasi.pos.clientservice.domain.dtos.TicketRequestDto;
import com.tuiasi.pos.clientservice.domain.entities.ClientEntity;
import com.tuiasi.pos.clientservice.domain.entities.TicketInfoEntity;
import com.tuiasi.pos.clientservice.mappers.Mapper;
import com.tuiasi.pos.clientservice.mappers.impl.ClientMapper;
import com.tuiasi.pos.clientservice.repositories.ClientRepository;
import com.tuiasi.pos.clientservice.services.ClientService;
import com.tuiasi.pos.clientservice.services.EventManagerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final EventManagerService eventManagerService;

    private final ClientMapper clientMapper;
    private final Mapper<TicketInfoEntity, TicketInfoDto> ticketInfoMapper;


    public ClientServiceImpl(ClientRepository clientRepository, ClientMapper clientMapper, Mapper<TicketInfoEntity, TicketInfoDto> ticketInfoMapper, EventManagerService eventManagerService) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
        this.ticketInfoMapper = ticketInfoMapper;
        this.eventManagerService = eventManagerService;
    }

    @Override
    public ClientDto createClient(ClientDto clientDto) {
        ClientEntity entity = clientMapper.mapFrom(clientDto);
        ClientEntity saved = clientRepository.save(entity);
        return applyPrivacyRules(saved);
    }

    @Override
    public Optional<ClientDto> findClientById(String clientId) {
        return clientRepository.findById(clientId)
                .map(this::applyPrivacyRules);
    }

    @Override
    public List<ClientDto> findAllClients() {
        return clientRepository.findAll()
                .stream()
                .map(this::applyPrivacyRules)
                .collect(Collectors.toList());
    }

    @Override
    public ClientDto updateClient(String clientId, ClientDto clientDto) {
        return clientRepository.findById(clientId)
                .map(existing -> {
                    if (clientDto.getEmail() != null) {
                        existing.setEmail(clientDto.getEmail());
                    }
                    if (clientDto.getFirstName() != null) {
                        existing.setFirstName(clientDto.getFirstName());
                    }
                    if (clientDto.getLastName() != null) {
                        existing.setLastName(clientDto.getLastName());
                    }
                    if (clientDto.getSocialLinks() != null) {
                        existing.setSocialLinks(clientDto.getSocialLinks());
                    }

                    ClientEntity saved = clientRepository.save(existing);
                    return applyPrivacyRules(saved);
                })
                .orElseThrow(() -> new RuntimeException("Client not found with id: " + clientId));
    }

    @Override
    public void deleteByClientId(String clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new RuntimeException("Client not found with id: " + clientId);
        }
        clientRepository.deleteById(clientId);
    }

    private ClientDto applyPrivacyRules(ClientEntity entity) {
        ClientDto dto = clientMapper.mapTo(entity);

        if (!entity.isLastNamePublic()) {
            dto.setLastName(null);
        }
        if (!entity.isFirstNamePublic()) {
            dto.setFirstName(null);
        }

        if (entity.getSocialLinks() != null && entity.getSocialLinksPublic() != null) {
            Map<String, String> filteredLinks = entity.getSocialLinks().entrySet().stream()
                    .filter(e -> Boolean.TRUE.equals(entity.getSocialLinksPublic().get(e.getKey())))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            dto.setSocialLinks(filteredLinks);
        }

        return dto;
    }

/* -----------------------------------------------------------------------*/

    @Override
    public TicketInfoDto purchaseTicket(String clientId, TicketRequestDto request) {

        // validare client
        ClientEntity client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found with id: " + clientId));

        // validare evnt id / packet id
        if ((request.getEventId() == null && request.getPacketId() == null) ||
                (request.getEventId() != null && request.getPacketId() != null)) {
            throw new IllegalArgumentException("Must specify either eventId or packetId, but not both");
        }

        // generare cod bilet
        String ticketCode = generateTicketCode();
        log.info("Generated ticket code: {} for client: {}", ticketCode, clientId);

        // creare bilet in event manager service
        try {
            EventManagerTicketDto createdTicket = eventManagerService.createTicketInEventManager(
                    ticketCode,
                    request.getEventId(),
                    request.getPacketId()
            );

            //  detalii complete despre bilet
            TicketInfoEntity ticketInfo = eventManagerService.getTicketDetails(ticketCode)
                    .orElseGet(() -> TicketInfoEntity.builder()
                            .code(ticketCode)
                            .build());

            // adaugare bilet in lista de bilete
            if (client.getTickets() == null) {
                client.setTickets(new ArrayList<>());
            }
            client.getTickets().add(ticketInfo);

            // salvare client actualizat
            clientRepository.save(client);

            log.info("Ticket {} successfully purchased by client {}", ticketCode, clientId);
            return ticketInfoMapper.mapTo(ticketInfo);

        } catch (Exception e) {
            log.error("Error purchasing ticket for client {}: {}", clientId, e.getMessage());
            throw new RuntimeException("Failed to purchase ticket: " + e.getMessage());
        }    }

    @Override
    public List<TicketInfoDto> getClientTickets(String clientId) {

        ClientEntity client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found with id: " + clientId));

        if (client.getTickets() == null || client.getTickets().isEmpty()) {
            return new ArrayList<>();
        }

        // validare bilete si obtinere detalii actualizate
        return client.getTickets().stream()
                .map(ticket -> eventManagerService.getTicketDetails(ticket.getCode()).orElse(ticket)) // entity
                .map(ticketInfoMapper::mapTo) // DTO
                .toList();
    }

    private String generateTicketCode() {
        return "B-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}