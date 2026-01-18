package com.tuiasi.pos.eventmanager.mappers.impl;

import com.tuiasi.pos.eventmanager.domain.dtos.EventDto;
import com.tuiasi.pos.eventmanager.domain.entities.EventEntity;
import com.tuiasi.pos.eventmanager.mappers.Mapper;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class EventMapperImpl implements Mapper<EventEntity, EventDto> {
    private ModelMapper modelMapper;

    @Autowired
    public EventMapperImpl(ModelMapper modelMapper)
    {
        this.modelMapper = modelMapper;
    }

    @Override
    public EventDto mapTo(EventEntity eventEntity) {
        return modelMapper.map(eventEntity, EventDto.class);
    }

    @Override
    public EventEntity mapFrom(EventDto eventDTO) {
        return modelMapper.map(eventDTO, EventEntity.class);
    }
}
