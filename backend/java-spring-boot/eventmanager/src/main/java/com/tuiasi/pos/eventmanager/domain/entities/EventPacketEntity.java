package com.tuiasi.pos.eventmanager.domain.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name="event_packets")
@IdClass(EventPacketId.class)
public class EventPacketEntity {

    @Id
    @Column(name = "packet_id")
    private Integer packetId;

    @Id
    @Column(name = "event_id")
    private Integer eventId;

    @ManyToOne
    @JoinColumn(name = "packet_id", insertable = false, updatable = false)
    private PacketEntity packet;

    @ManyToOne
    @JoinColumn(name = "event_id", insertable = false, updatable = false)
    private EventEntity event;

    @Column(name = "seats")
    private Integer seats;
}
