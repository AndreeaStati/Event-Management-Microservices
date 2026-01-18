package com.tuiasi.pos.eventmanager.repositories;

import com.tuiasi.pos.eventmanager.domain.entities.TicketEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<TicketEntity, String> {
    List<TicketEntity> findByEventId_EventId(Integer eventId);

    List<TicketEntity> findByPacketId_PacketId(Integer packetId);

    Optional<TicketEntity> findByPacketId_PacketIdAndTicketCode(Integer packetId, String code);

    Optional<TicketEntity> findByEventId_EventIdAndTicketCode(Integer eventId, String code);
}
