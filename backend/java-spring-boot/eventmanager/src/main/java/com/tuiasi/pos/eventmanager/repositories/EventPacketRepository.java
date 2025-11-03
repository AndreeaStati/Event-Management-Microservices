package com.tuiasi.pos.eventmanager.repositories;

import com.tuiasi.pos.eventmanager.domain.entities.EventPacketEntity;
import com.tuiasi.pos.eventmanager.domain.entities.EventPacketId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventPacketRepository extends JpaRepository<EventPacketEntity, EventPacketId> {

}
