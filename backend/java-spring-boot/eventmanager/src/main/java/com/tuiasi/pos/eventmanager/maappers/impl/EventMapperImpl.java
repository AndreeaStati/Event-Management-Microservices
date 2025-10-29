package com.tuiasi.pos.eventmanager.maappers.impl;

import com.tuiasi.pos.eventmanager.domain.dto.EventDTO;
import com.tuiasi.pos.eventmanager.domain.entities.EventEntity;
import com.tuiasi.pos.eventmanager.maappers.Mapper;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class EventMapperImpl implements Mapper<EventEntity, EventDTO> {
    private ModelMapper modelMapper;

    @Autowired
    public EventMapperImpl(ModelMapper modelMapper)
    {
        this.modelMapper = modelMapper;
    }

    @Override
    public EventDTO mapTo(EventEntity eventEntity) {
        return modelMapper.map(eventEntity, EventDTO.class);
    }

    @Override
    public EventEntity mapFrom(EventDTO eventDTO) {
        return modelMapper.map(eventDTO, EventEntity.class);
    }
}
