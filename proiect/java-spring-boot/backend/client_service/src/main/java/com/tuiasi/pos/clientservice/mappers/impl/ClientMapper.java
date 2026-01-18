package com.tuiasi.pos.clientservice.mappers.impl;

import com.tuiasi.pos.clientservice.domain.dtos.ClientDto;
import com.tuiasi.pos.clientservice.domain.entities.ClientEntity;
import com.tuiasi.pos.clientservice.mappers.Mapper;
import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;


@Component
public class ClientMapper implements Mapper<ClientEntity, ClientDto> {

    private final ModelMapper modelMapper;

    public ClientMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        configureMappings();
    }

    private void configureMappings() {
        Converter<ClientEntity, String> idConverter = ctx ->
                ctx.getSource().getId() != null ? ctx.getSource().getId().toHexString() : null;

        modelMapper.typeMap(ClientEntity.class, ClientDto.class).addMappings(mapper -> {
            mapper.using(idConverter).map(src -> src, ClientDto::setId);
        });
    }

    @Override
    public ClientDto mapTo(ClientEntity clientEntity) {
        if (clientEntity == null) return null;
        return modelMapper.map(clientEntity, ClientDto.class);
    }

    @Override
    public ClientEntity mapFrom(ClientDto clientDto) {
        if (clientDto == null) return null;

        ClientEntity entity = modelMapper.map(clientDto, ClientEntity.class);

        if (clientDto.getId() != null && !clientDto.getId().isEmpty()) {
            entity.setId(new org.bson.types.ObjectId(clientDto.getId()));
        }

        return entity;
    }
}