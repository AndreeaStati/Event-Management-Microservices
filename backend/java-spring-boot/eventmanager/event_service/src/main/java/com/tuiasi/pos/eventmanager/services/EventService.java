package com.tuiasi.pos.eventmanager.services;

import com.tuiasi.pos.eventmanager.domain.entities.EventEntity;

import java.util.List;
import java.util.Optional;

public interface EventService {

    List<EventEntity> findAll();

    Optional<EventEntity> findById(Integer eventId);

    EventEntity createEvent(EventEntity eventEntity);

    boolean existsById(Integer eventId);

    void deleteById(Integer eventId);

    boolean existsByName(String name);

    List<EventEntity> findEventsByLocation(String location);

    List<EventEntity> findEventsByName(String name);

}

