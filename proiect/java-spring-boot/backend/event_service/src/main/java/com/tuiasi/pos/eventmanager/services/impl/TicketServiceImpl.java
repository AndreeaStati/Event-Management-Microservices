package com.tuiasi.pos.eventmanager.services.impl;

import com.tuiasi.pos.eventmanager.domain.dtos.TicketDto;
import com.tuiasi.pos.eventmanager.domain.entities.TicketEntity;
import com.tuiasi.pos.eventmanager.mappers.Mapper;
import com.tuiasi.pos.eventmanager.repositories.TicketRepository;
import com.tuiasi.pos.eventmanager.services.TicketService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final Mapper<TicketEntity, TicketDto> ticketMapper;


    public TicketServiceImpl(TicketRepository ticketRepository, Mapper<TicketEntity, TicketDto> ticketMapper)
    {
        this.ticketRepository = ticketRepository;
        this.ticketMapper = ticketMapper;
    }

    @Override
    public List<TicketDto> findAll() {
        return StreamSupport.stream(ticketRepository.findAll().spliterator(), false)
                .map(ticketMapper::mapTo)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<TicketDto> findById(String code) {
        return ticketRepository.findById(code)
                .map(ticketMapper::mapTo);
    }

    @Override
    public TicketDto createTicket(TicketDto ticketDto) {
        TicketEntity entity = ticketMapper.mapFrom(ticketDto);
        TicketEntity savedEntity = ticketRepository.save(entity);
        return ticketMapper.mapTo(savedEntity);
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
    public List<TicketDto> findByEventId(Integer eventId) {
        List<TicketEntity> entities = ticketRepository.findByEventId_EventId(eventId);
        return entities.stream()
                .map(ticketMapper::mapTo)
                .collect(Collectors.toList());
    }

    @Override
    public List<TicketDto> findByPacketId(Integer packetId) {
        List<TicketEntity> entities = ticketRepository.findByPacketId_PacketId(packetId);
        return entities.stream()
                .map(ticketMapper::mapTo)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<TicketDto> getTicketForPacket(Integer packetId, String code) {
        return ticketRepository
                .findByPacketId_PacketIdAndTicketCode(packetId, code)
                .map(ticketMapper::mapTo);
    }

    @Override
    public Optional<TicketDto> getTicketForEvent(Integer eventId, String code) {
        return ticketRepository.
                findByEventId_EventIdAndTicketCode(eventId, code)
                .map(ticketMapper::mapTo);
    }

}
