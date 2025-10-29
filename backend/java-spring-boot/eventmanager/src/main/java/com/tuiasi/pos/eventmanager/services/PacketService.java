package com.tuiasi.pos.eventmanager.services;

import com.tuiasi.pos.eventmanager.domain.entities.PacketEntity;

import java.util.List;
import java.util.Optional;

public interface PacketService {
    PacketEntity createPacket(PacketEntity packetEntity);

    List<PacketEntity> findAll();

    Optional<PacketEntity> findById(Integer id);

    boolean existById(Integer id);

    void deleteById(Integer id);

    boolean existsByName(String name);
}

