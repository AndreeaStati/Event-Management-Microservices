package com.tuiasi.pos.clientservice.services;

import com.tuiasi.pos.clientservice.domain.dtos.EventManagerTicketDto;
import com.tuiasi.pos.clientservice.domain.entities.TicketInfoEntity;

import java.util.Optional;

public interface EventManagerService {

    // Creeaza un bilet in serviciul Event Manager
    EventManagerTicketDto createTicketInEventManager(String ticketCode, Integer eventId, Integer packetId);

    // Valideaza un bilet
    boolean validateTicket(String ticketCode);

    // Obtine informatii detaliate despre un bilet
    Optional<TicketInfoEntity> getTicketDetails(String ticketCode);

}
