package com.tuiasi.pos.eventmanager.services.impl;

import com.tuiasi.pos.eventmanager.domain.dtos.EventDto;
import com.tuiasi.pos.eventmanager.domain.entities.EventEntity;
import com.tuiasi.pos.eventmanager.mappers.Mapper;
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
    private final Mapper<EventEntity, EventDto> eventMapper;

    public EventServiceImpl(EventRepository eventRepository,
                            Mapper<EventEntity, EventDto> eventMapper){
        this.eventRepository = eventRepository;
        this.eventMapper = eventMapper;
    }


    @Override
    public List<EventDto> findAll() {
        return StreamSupport.stream(eventRepository.findAll().spliterator(), false)
                .map(eventMapper::mapTo)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<EventDto> findById(Integer eventId) {
        return eventRepository.findById(eventId)
                .map(eventMapper::mapTo);
    }

    @Override
    public EventDto createEvent(EventDto eventDto) {
        EventEntity entity = eventMapper.mapFrom(eventDto);
        EventEntity savedEntity = eventRepository.save(entity);
        return eventMapper.mapTo(savedEntity);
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
    public List<EventDto> findEventsByLocation(String location) {
        return eventRepository.findEventsWithSpecifiedLocation(location)
                .stream()
                .map(eventMapper::mapTo)
                .collect(Collectors.toList());
    }

    @Override
    public List<EventDto> findEventsByName(String name) {
        return eventRepository.findEventsByNameContaining(name)
                .stream()
                .map(eventMapper::mapTo)
                .collect(Collectors.toList());
    }
}
