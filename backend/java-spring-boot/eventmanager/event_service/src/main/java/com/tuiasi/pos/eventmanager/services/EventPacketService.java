package com.tuiasi.pos.eventmanager.services;

import com.tuiasi.pos.eventmanager.domain.entities.EventPacketEntity;
import com.tuiasi.pos.eventmanager.domain.entities.EventPacketId;

import java.util.List;
import java.util.Optional;

public interface EventPacketService {
    List<EventPacketEntity> findAll();

    Optional<EventPacketEntity> findById(EventPacketId id);

    Optional<EventPacketEntity> findByPacketIdAndEventId(Integer packetId, Integer eventId);

    EventPacketEntity createEventPacket(EventPacketEntity eventPacketEntity);

    boolean existsById(EventPacketId id);

    void deleteById(EventPacketId id);

    void deleteByPacketIdAndEventId(Integer packetId, Integer eventId);

    List<EventPacketEntity> findByEventId(Integer eventId);

    List<EventPacketEntity> findByPacketId(Integer packetId);
}
