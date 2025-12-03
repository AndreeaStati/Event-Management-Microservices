package com.tuiasi.pos.eventmanager.services.impl;

import com.tuiasi.pos.eventmanager.domain.entities.TicketEntity;
import com.tuiasi.pos.eventmanager.repositories.TicketRepository;
import com.tuiasi.pos.eventmanager.services.TicketService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class TicketServiceImpl implements TicketService {

    TicketRepository ticketRepository;

    public TicketServiceImpl(TicketRepository ticketRepository)
    {
        this.ticketRepository = ticketRepository;
    }

    @Override
    public List<TicketEntity> findAll() {
        return StreamSupport.stream(ticketRepository.findAll().spliterator(), false).collect(Collectors.toList());
    }

    @Override
    public Optional<TicketEntity> findById(String code) {
        return ticketRepository.findById(code);
    }

    @Override
    public TicketEntity createTicket(TicketEntity ticketEntity) {
        return ticketRepository.save(ticketEntity);
    }

    @Override
    public boolean existsById(String code) {
        return ticketRepository.existsById(code);
    }

    @Override
    public void deleteById(String code) {
        ticketRepository.deleteById(code);
    }

    @Override
    public List<TicketEntity> findByEventId(Integer eventId) {
        return ticketRepository.findByEventId_EventId(eventId);
    }

    @Override
    public List<TicketEntity> findByPacketId(Integer packetId) {
        return ticketRepository.findByPacketId_PacketId(packetId);
    }

    @Override
    public Optional<TicketEntity> getTicketForPacket(Integer packetId, String code) {
        return ticketRepository.findByPacketId_PacketIdAndTicketCode(packetId, code);
    }

    @Override
    public Optional<TicketEntity> getTicketForEvent(Integer eventId, String code) {
        return ticketRepository.findByEventId_EventIdAndTicketCode(eventId, code);
    }
}
