package com.tuiasi.pos.eventmanager.mappers.impl;

import com.tuiasi.pos.eventmanager.domain.dto.EventPacketDto;
import com.tuiasi.pos.eventmanager.domain.entities.EventPacketEntity;
import com.tuiasi.pos.eventmanager.mappers.Mapper;
import org.springframework.stereotype.Component;

@Component
public class EventPacketMapperImpl implements Mapper<EventPacketEntity, EventPacketDto> {

    @Override
    public EventPacketDto mapTo(EventPacketEntity entity) {
        return EventPacketDto.builder()
                .packetId(entity.getPacketId())
                .eventId(entity.getEventId())
                .seats(entity.getSeats())
                .build();
    }

    @Override
    public EventPacketEntity mapFrom(EventPacketDto dto) {
        return EventPacketEntity.builder()
                .packetId(dto.getPacketId())
                .eventId(dto.getEventId())
                .seats(dto.getSeats())
                .build();
    }
}