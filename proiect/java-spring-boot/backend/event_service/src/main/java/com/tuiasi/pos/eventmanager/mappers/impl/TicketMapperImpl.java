package com.tuiasi.pos.eventmanager.mappers.impl;

import com.tuiasi.pos.eventmanager.domain.dtos.TicketDto;
import com.tuiasi.pos.eventmanager.domain.entities.EventEntity;
import com.tuiasi.pos.eventmanager.domain.entities.PacketEntity;
import com.tuiasi.pos.eventmanager.domain.entities.TicketEntity;
import com.tuiasi.pos.eventmanager.mappers.Mapper;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TicketMapperImpl implements Mapper<TicketEntity, TicketDto> {

    private ModelMapper modelMapper;

    @Autowired
    public TicketMapperImpl(ModelMapper modelMapper)
    {
        this.modelMapper = modelMapper;
    }

    @Override
    public TicketDto mapTo(TicketEntity ticketEntity) {
        return TicketDto.builder()
                .ticketCode(ticketEntity.getTicketCode())
                .packetId(ticketEntity.getPacketId() != null ?
                        ticketEntity.getPacketId().getPacketId() : null)
                .eventId(ticketEntity.getEventId() != null ?
                        ticketEntity.getEventId().getEventId() : null)
                .build();
    }

    @Override
    public TicketEntity mapFrom(TicketDto ticketDto) {
        TicketEntity.TicketEntityBuilder builder = TicketEntity.builder()
                .ticketCode(ticketDto.getTicketCode());

        if (ticketDto.getPacketId() != null) {
            PacketEntity packet = new PacketEntity();
            packet.setPacketId(ticketDto.getPacketId());
            builder.packetId(packet);
        }

        if (ticketDto.getEventId() != null) {
            EventEntity event = new EventEntity();
            event.setEventId(ticketDto.getEventId());
            builder.eventId(event);
        }

        return builder.build();
    }
}
