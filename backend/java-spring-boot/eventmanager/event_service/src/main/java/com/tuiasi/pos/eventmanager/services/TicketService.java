package com.tuiasi.pos.eventmanager.services;

import com.tuiasi.pos.eventmanager.domain.entities.TicketEntity;

import java.util.List;
import java.util.Optional;

public interface TicketService {
    List<TicketEntity> findAll();
    Optional<TicketEntity> findById(String code);
    TicketEntity createTicket(TicketEntity ticketEntity);
    boolean existsById(String code);
    void deleteById(String code);

    List<TicketEntity> findByEventId(Integer eventId);

    List<TicketEntity> findByPacketId(Integer packetId);

    Optional<TicketEntity> getTicketForPacket(Integer packetId, String code);
    Optional<TicketEntity> getTicketForEvent(Integer eventId, String code);

}
