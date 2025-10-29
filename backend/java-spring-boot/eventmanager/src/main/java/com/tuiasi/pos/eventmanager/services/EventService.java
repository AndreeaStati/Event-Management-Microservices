package com.tuiasi.pos.eventmanager.services;

import com.tuiasi.pos.eventmanager.domain.entities.EventEntity;
import com.tuiasi.pos.eventmanager.repositories.EventRepository;

import java.util.List;
import java.util.Optional;

public interface EventService {

    List<EventEntity> findAll();

    Optional<EventEntity> findById(Integer eventId);

    EventEntity createEvent(EventEntity eventEntity);

    boolean existsById(Integer eventId);

    void deleteById(Integer eventId);

    boolean existsByName(String name);
}
