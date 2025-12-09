package com.tuiasi.pos.eventmanager.services;

import com.tuiasi.pos.eventmanager.domain.dtos.EventDto;
import com.tuiasi.pos.eventmanager.domain.entities.EventEntity;

import java.util.List;
import java.util.Optional;

public interface EventService {

    List<EventDto> findAll();

    Optional<EventDto> findById(Integer eventId);

    EventDto createEvent(EventDto eventDto);

    boolean existsById(Integer eventId);

    void deleteById(Integer eventId);

    boolean existsByName(String name);

    List<EventDto> findEventsByLocation(String location);

    List<EventDto> findEventsByName(String name);

}

