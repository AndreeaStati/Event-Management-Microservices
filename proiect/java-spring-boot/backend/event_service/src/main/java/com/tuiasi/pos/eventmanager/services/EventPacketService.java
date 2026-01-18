package com.tuiasi.pos.eventmanager.services;

import com.tuiasi.pos.eventmanager.domain.dtos.EventPacketDto;
import com.tuiasi.pos.eventmanager.domain.entities.EventPacketId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface EventPacketService {

    List<EventPacketDto> findAll();

    Page<EventPacketDto> findAll(Pageable pageable);

    Optional<EventPacketDto> findById(EventPacketId id);

    Optional<EventPacketDto> findByPacketIdAndEventId(Integer packetId, Integer eventId);

    EventPacketDto createEventPacket(EventPacketDto eventPacketDto);

    boolean existsById(EventPacketId id);

    void deleteById(EventPacketId id);

    void deleteByPacketIdAndEventId(Integer packetId, Integer eventId);

    List<EventPacketDto> findByEventId(Integer eventId);

    List<EventPacketDto> findByPacketId(Integer packetId);
}
