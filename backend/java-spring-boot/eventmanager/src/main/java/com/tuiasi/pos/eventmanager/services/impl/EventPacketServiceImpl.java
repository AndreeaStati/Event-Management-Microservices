package com.tuiasi.pos.eventmanager.services.impl;

import com.tuiasi.pos.eventmanager.domain.entities.EventPacketEntity;
import com.tuiasi.pos.eventmanager.domain.entities.EventPacketId;
import com.tuiasi.pos.eventmanager.repositories.EventPacketRepository;
import com.tuiasi.pos.eventmanager.services.EventPacketService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class EventPacketServiceImpl  implements EventPacketService {

    private EventPacketRepository eventPacketRepository;

    public EventPacketServiceImpl(EventPacketRepository eventPacketRepository)
    {
        this.eventPacketRepository = eventPacketRepository;
    }

    @Override
    public List<EventPacketEntity> findAll() {
        return StreamSupport
                .stream(
                        eventPacketRepository.findAll().spliterator(),
                        false)
                .collect(Collectors.toList());
    }

    /*@Override
    public List<EventPacketEntity> findAllByEventId(Integer eventId) {
        return eventPacketRepository.findByEventId(eventId);
    }

    @Override
    public List<EventPacketEntity> findAllByPacketId(Integer packetId) {
        return eventPacketRepository.findByPacketId(packetId);
    }*/

    @Override
    public Optional<EventPacketEntity> findById(EventPacketId id) {
        return eventPacketRepository.findById(id);
    }

    @Override
    public Optional<EventPacketEntity> findByPacketIdAndEventId(Integer packetId, Integer eventId) {
        EventPacketId id = new EventPacketId(packetId, eventId);
        return eventPacketRepository.findById(id);
    }

    @Override
    public EventPacketEntity createEventPacket(EventPacketEntity eventPacketEntity) {
        return eventPacketRepository.save(eventPacketEntity);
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
}
