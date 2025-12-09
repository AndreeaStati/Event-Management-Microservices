package com.tuiasi.pos.eventmanager.services;

import com.tuiasi.pos.eventmanager.domain.dtos.TicketDto;

import java.util.List;
import java.util.Optional;

public interface TicketService {

    List<TicketDto> findAll();

    Optional<TicketDto> findById(String code);

    TicketDto createTicket(TicketDto ticketDto);

    boolean existsById(String code);

    void deleteById(String code);

    List<TicketDto> findByEventId(Integer eventId);

    List<TicketDto> findByPacketId(Integer packetId);

    Optional<TicketDto> getTicketForPacket(Integer packetId, String code);

    Optional<TicketDto> getTicketForEvent(Integer eventId, String code);

}
