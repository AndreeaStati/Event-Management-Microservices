package com.tuiasi.pos.eventmanager.services;

import com.tuiasi.pos.eventmanager.domain.dtos.PacketDto;
import com.tuiasi.pos.eventmanager.domain.entities.PacketEntity;

import java.util.List;
import java.util.Optional;

public interface PacketService {
    PacketDto createPacket(PacketDto packetDto);

    List<PacketDto> findAll();

    Optional<PacketDto> findById(Integer id);

    boolean existById(Integer id);

    void deleteById(Integer id);

    boolean existsByName(String name);
}

