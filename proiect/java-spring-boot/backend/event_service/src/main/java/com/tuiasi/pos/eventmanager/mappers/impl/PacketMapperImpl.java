package com.tuiasi.pos.eventmanager.mappers.impl;

import com.tuiasi.pos.eventmanager.domain.dtos.PacketDto;
import com.tuiasi.pos.eventmanager.domain.entities.PacketEntity;
import com.tuiasi.pos.eventmanager.mappers.Mapper;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PacketMapperImpl implements Mapper<PacketEntity, PacketDto>
{
    private ModelMapper modelMapper;

    @Autowired
    public PacketMapperImpl(ModelMapper modelMapper)
    {
        this.modelMapper = modelMapper;
    }

    @Override
    public PacketDto mapTo(PacketEntity packetEntity)
    {
        return modelMapper.map(packetEntity, PacketDto.class);
    }

    @Override
    public PacketEntity mapFrom(PacketDto packetDto)
    {
        return modelMapper.map(packetDto, PacketEntity.class);
    }
}
