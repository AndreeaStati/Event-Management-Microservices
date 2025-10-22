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

    public Optional<EventEntity> findById(Integer eventId){
        return Optional.ofNullable(events.get(eventId));
    }


    public EventEntity save(EventEntity eventEntity){
        if (eventEntity.getEventId() == null) {
            eventEntity.setEventId(nextId++);
        }
        events.put(eventEntity.getEventId(), eventEntity);
        return eventEntity;
    }

    public boolean existsById(Integer eventId){
        return events.containsKey(eventId);
    }

    public void deleteById(Integer eventId) {
        events.remove(eventId);
    }
}
