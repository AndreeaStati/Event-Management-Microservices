package com.tuiasi.pos.eventmanager.services.impl;

import com.tuiasi.pos.eventmanager.domain.dtos.PacketDto;
import com.tuiasi.pos.eventmanager.domain.entities.PacketEntity;
import com.tuiasi.pos.eventmanager.mappers.Mapper;
import com.tuiasi.pos.eventmanager.repositories.PacketRepository;
import com.tuiasi.pos.eventmanager.services.PacketService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class PacketServiceImpl implements PacketService {

    private final PacketRepository packetRepository;
    private final Mapper<PacketEntity, PacketDto> packetMapper;

    public PacketServiceImpl(PacketRepository packetRepository, Mapper<PacketEntity, PacketDto> packetMapper)
    {
        this.packetRepository = packetRepository;
        this.packetMapper = packetMapper;
    }

    @Override
    public List<PacketDto> findAll() {
        return StreamSupport.stream(packetRepository.findAll().spliterator(), false)
                .map(packetMapper::mapTo)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<PacketDto> findById(Integer id) {
        return packetRepository.findById(id)
                .map(packetMapper::mapTo);
    }

    @Override
    public PacketDto createPacket(PacketDto packetDto) {
        PacketEntity entity = packetMapper.mapFrom(packetDto);
        PacketEntity savedEntity = packetRepository.save(entity);
        return packetMapper.mapTo(savedEntity);
    }

    @Override
    public boolean existById(Integer id) {
        return packetRepository.existsById(id);
    }

    @Override
    public void deleteById(Integer id) {
        packetRepository.deleteById(id);
    }

    @Override
    public boolean existsByName(String name) {
        return packetRepository.existsByName(name);
    }
}
