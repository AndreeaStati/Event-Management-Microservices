package com.tuiasi.pos.eventmanager.services.impl;

import com.tuiasi.pos.eventmanager.domain.entities.EventEntity;
import com.tuiasi.pos.eventmanager.repositories.EventRepository;
import com.tuiasi.pos.eventmanager.services.EventService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;

    public EventServiceImpl(EventRepository eventRepository){
        this.eventRepository = eventRepository;
    }

    @Override
    public List<EventEntity> findAll() {
        return StreamSupport.stream(eventRepository.findAll().spliterator(), false).collect(Collectors.toList());
    }

    @Override
    public Optional<EventEntity> findById(Integer eventId) {
        return eventRepository.findById(eventId);
    }

    @Override
    public EventEntity createEvent(EventEntity eventEntity) {
        return eventRepository.save(eventEntity);
    }

    @Override
    public boolean existsById(Integer eventId) {
        return eventRepository.existsById(eventId);
    }

    @Override
    public void deleteById(Integer eventId) {
        eventRepository.deleteById(eventId);
    }

        @Override
        public boolean existsByName(String name) {
            return eventRepository.existsByName(name);
        }

    @Override
    public List<EventEntity> findEventsByLocation(String location) {
        return StreamSupport.stream(eventRepository.findEventsWithSpecifiedLocation(location).spliterator(), false)
                .collect(Collectors.toList());
    }

    @Override
    public List<EventEntity> findEventsByName(String name) {
        return eventRepository.findEventsByNameContaining(name);
    }

}
