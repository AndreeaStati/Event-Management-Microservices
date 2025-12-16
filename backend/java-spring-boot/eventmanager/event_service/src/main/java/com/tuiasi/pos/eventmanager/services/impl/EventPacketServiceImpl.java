package com.tuiasi.pos.eventmanager.services.impl;

import com.tuiasi.pos.eventmanager.domain.dtos.EventPacketDto;
import com.tuiasi.pos.eventmanager.domain.entities.EventPacketEntity;
import com.tuiasi.pos.eventmanager.domain.entities.EventPacketId;
import com.tuiasi.pos.eventmanager.mappers.Mapper;
import com.tuiasi.pos.eventmanager.repositories.EventPacketRepository;
import com.tuiasi.pos.eventmanager.services.EventPacketService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class EventPacketServiceImpl implements EventPacketService {

    private final EventPacketRepository eventPacketRepository;
    private final Mapper<EventPacketEntity, EventPacketDto> eventPacketMapper;

    public EventPacketServiceImpl(EventPacketRepository eventPacketRepository, Mapper<EventPacketEntity, EventPacketDto> eventPacketMapper)
    {
        this.eventPacketRepository = eventPacketRepository;
        this.eventPacketMapper = eventPacketMapper;
    }

    @Override
    public List<EventPacketDto> findAll() {
        return StreamSupport
                .stream(eventPacketRepository.findAll().spliterator(), false)
                .map(eventPacketMapper::mapTo)
                .collect(Collectors.toList());
    }

    @Override
    public Page<EventPacketDto> findAll(Pageable pageable) {
        return eventPacketRepository.findAll(pageable)
                .map(eventPacketMapper::mapTo);
    }


    @Override
    public Optional<EventPacketDto> findById(EventPacketId id) {
        return eventPacketRepository.findById(id)
                .map(eventPacketMapper::mapTo);
    }

    @Override
    public Optional<EventPacketDto> findByPacketIdAndEventId(Integer packetId, Integer eventId) {
        EventPacketId id = new EventPacketId(packetId, eventId);
        return eventPacketRepository.findById(id).map(eventPacketMapper::mapTo);
    }

    @Override
    public EventPacketDto createEventPacket(EventPacketDto eventPacketDto) {
        EventPacketEntity entity = eventPacketMapper.mapFrom(eventPacketDto);
        EventPacketEntity savedEntity = eventPacketRepository.save(entity);
        return eventPacketMapper.mapTo(savedEntity);
    }

    @Override
    public boolean existsById(EventPacketId id) {
        return eventPacketRepository.existsById(id);
    }

    @Override
    public void deleteById(EventPacketId id) {
        eventPacketRepository.deleteById(id);
    }

    @Override
    public void deleteByPacketIdAndEventId(Integer packetId, Integer eventId) {
        EventPacketId id = new EventPacketId(packetId, eventId);
        eventPacketRepository.deleteById(id);
    }

    @Override
    public List<EventPacketDto> findByEventId(Integer eventId) {
        List<EventPacketEntity> entities = eventPacketRepository.findByEventId(eventId);
        return entities.stream()
                .map(eventPacketMapper::mapTo)
                .collect(Collectors.toList());
    }

    @Override
    public List<EventPacketDto> findByPacketId(Integer packetId) {
        List<EventPacketEntity> entities = eventPacketRepository.findByPacketId(packetId);
        return entities.stream()
                .map(eventPacketMapper::mapTo)
                .collect(Collectors.toList());
    }
}
