package com.tuiasi.pos.eventmanager.repositories;

import com.tuiasi.pos.eventmanager.domain.entities.EventEntity;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class EventRepository {

    private final Map<Integer, EventEntity> events = new HashMap<>();
    private int nextId = 1;

    public List<EventEntity> findAll(){
        return new ArrayList<>(events.values());
    }

    public Optional<EventEntity> findById(int eventId){
        return Optional.ofNullable(events.get(eventId));
    }
}
