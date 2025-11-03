package com.tuiasi.pos.eventmanager.domain.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventPacketId implements Serializable {
    private Integer packetId;
    private Integer eventId;

    @Override
    public boolean equals(Object o)
    {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

        EventPacketId that = (EventPacketId) o;
        return Objects.equals(packetId, that.packetId) &&
                Objects.equals(eventId, that.eventId);
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(packetId, eventId);
    }
}
