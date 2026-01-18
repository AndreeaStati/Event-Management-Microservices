package com.tuiasi.pos.clientservice.services;

import com.tuiasi.pos.clientservice.domain.dtos.ClientDto;
import com.tuiasi.pos.clientservice.domain.dtos.TicketInfoDto;
import com.tuiasi.pos.clientservice.domain.dtos.TicketRequestDto;
import com.tuiasi.pos.clientservice.domain.entities.ClientEntity;
import com.tuiasi.pos.clientservice.domain.entities.TicketInfoEntity;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

public interface ClientService {

    ClientDto createClient(ClientDto clientDto);
    Optional<ClientDto> findClientById(String clientId);
    List<ClientDto> findAllClients();
    ClientDto updateClient(String clientId, ClientDto clientDto);
    void deleteByClientId(String clientId);

    TicketInfoDto purchaseTicket(String clientId, TicketRequestDto request);
    List<TicketInfoDto> getClientTickets(String clientId);

}
