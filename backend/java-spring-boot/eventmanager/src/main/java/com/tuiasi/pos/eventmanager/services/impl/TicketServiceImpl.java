package com.tuiasi.pos.eventmanager.services.impl;

import com.github.benmanes.caffeine.cache.Ticker;
import com.tuiasi.pos.eventmanager.domain.entities.PacketEntity;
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
}
