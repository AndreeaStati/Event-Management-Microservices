package com.tuiasi.pos.clientservice.mappers.impl;

import com.tuiasi.pos.clientservice.domain.dtos.TicketInfoDto;
import com.tuiasi.pos.clientservice.domain.entities.TicketInfoEntity;
import com.tuiasi.pos.clientservice.mappers.Mapper;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class TicketInfoMapper implements Mapper<TicketInfoEntity, TicketInfoDto> {

    private final ModelMapper modelMapper;

    public TicketInfoMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    @Override
    public TicketInfoDto mapTo(TicketInfoEntity ticketInfoEntity) {
        return modelMapper.map(ticketInfoEntity, TicketInfoDto.class);    }

    @Override
    public TicketInfoEntity mapFrom(TicketInfoDto ticketInfoDto) {
        return modelMapper.map(ticketInfoDto, TicketInfoEntity.class);    }
}
