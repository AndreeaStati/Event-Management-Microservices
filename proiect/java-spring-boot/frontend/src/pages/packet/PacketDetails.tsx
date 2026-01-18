import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import Card from "../../components/Card";
import Button from "../../components/Button";

import { fetchPacketById } from "../../services/packetService";
import { fetchEventById } from "../../services/eventService";
import { fetchEventPacketsForPacket } from "../../services/eventPacketService";

import type { ApiPacket } from "../../types/apiPacket";
import type { ApiEvent } from "../../types/apiEvent";

export default function PacketDetails() {
  const { id } = useParams();
  const packetId = Number(id);

  const [packet, setPacket] = useState<ApiPacket | null>(null);
  const [events, setEvents] = useState<ApiEvent[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let mounted = true;

    async function load() {
      setLoading(true);
      setError(null);

      try {
        // 1) detalii pachet
        const p = await fetchPacketById(packetId);
        if (!mounted) return;
        setPacket(p);

        // 2) asociere packet -> events (doar id-uri)
        const relations = await fetchEventPacketsForPacket(packetId);
        const eventIds = relations.map((r) => r.event_id);

        // 3) detalii pentru fiecare event
        const eventDtos = await Promise.all(
          eventIds.map((eid) => fetchEventById(eid)),
        );
        const existing = eventDtos.filter((x): x is ApiEvent => x !== null);

        if (!mounted) return;
        setEvents(existing);
      } catch (e: any) {
        if (!mounted) return;
        setError(e?.message ?? "Failed to load packet details");
      } finally {
        if (mounted) setLoading(false);
      }
    }

    if (!Number.isFinite(packetId)) {
      setError("Invalid packet id");
      setLoading(false);
      return;
    }

    load();
    return () => {
      mounted = false;
    };
  }, [packetId]);

  if (loading) return <p className="muted">Loading...</p>;
  if (error) return <div className="error">{error}</div>;
  if (!packet) return <p className="muted">Packet not found.</p>;

  return (
    <div>
      <h1>{packet.name}</h1>

      <Card>
        <p className="muted">
          {packet.location} • seats: {packet.seats}
        </p>
        <p>{packet.description}</p>
        <p className="muted">
          packet_id: {packet.packet_id} • owner_id: {packet.owner_id}
        </p>
      </Card>

      <h2 style={{ marginTop: 16 }}>Events disponibile pentru acest pachet</h2>

      {events.length === 0 ? (
        <p className="muted">Nu exista evenimente asociate acestui pachet.</p>
      ) : (
        <div className="grid">
          {events.map((e) => (
            <Card key={e.event_id}>
              <div className="card-title">{e.name}</div>
              <div className="muted">
                {e.location} • seats: {e.seats}
              </div>
              <p>{e.description}</p>

              <div className="card-actions">
                <Link to={`/events/${e.event_id}`}>
                  <Button variant="ghost">View</Button>
                </Link>
              </div>
            </Card>
          ))}
        </div>
      )}
    </div>
  );
}
