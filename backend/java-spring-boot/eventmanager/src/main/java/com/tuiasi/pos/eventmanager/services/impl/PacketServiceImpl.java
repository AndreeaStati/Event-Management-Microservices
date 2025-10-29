package com.tuiasi.pos.eventmanager.services.impl;

import com.tuiasi.pos.eventmanager.domain.entities.PacketEntity;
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

    public PacketServiceImpl(PacketRepository packetRepository)
    {
        this.packetRepository = packetRepository;
    }

    @Override
    public PacketEntity createPacket(PacketEntity packetEntity) {
        return packetRepository.save(packetEntity);
    }

    @Override
    public List<PacketEntity> findAll() {
        return StreamSupport.stream(packetRepository.findAll().spliterator(), false).collect(Collectors.toList());
    }

    @Override
    public Optional<PacketEntity> findById(Integer id) {
        return packetRepository.findById(id);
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
