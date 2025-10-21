package com.tuiasi.pos.eventmanager.services;

import com.tuiasi.pos.eventmanager.domain.entities.EventEntity;

import java.util.List;
import java.util.Optional;

public interface EventService {

    List<EventEntity> findAll();

    Optional<EventEntity> findById(Integer eventId);
}
