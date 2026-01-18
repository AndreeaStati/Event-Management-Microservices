import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import Card from "../../components/Card";
import Button from "../../components/Button";
import { useAuth } from "../../auth/AuthContext";

import { fetchEvents } from "../../services/eventService";
import { fetchPackets } from "../../services/packetService";
import { fetchEventPacketsForPacket } from "../../services/eventPacketService";

import type { ApiEvent } from "../../types/apiEvent";
import type { ApiPacket } from "../../types/apiPacket";

type PacketEventsMap = Record<number, ApiEvent[]>; // packet_id -> events[]

export default function OwnerDashboard() {
  const { user } = useAuth();
  const ownerId = Number(user?.id);

  const [myEvents, setMyEvents] = useState<ApiEvent[]>([]);
  const [myPackets, setMyPackets] = useState<ApiPacket[]>([]);
  const [packetEvents, setPacketEvents] = useState<PacketEventsMap>({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const myEventById = useMemo(() => {
    const m = new Map<number, ApiEvent>();
    myEvents.forEach((e) => m.set(e.event_id, e));
    return m;
  }, [myEvents]);

  useEffect(() => {
    let mounted = true;

    async function load() {
      setLoading(true);
      setError(null);

      try {
        const [allEvents, allPackets] = await Promise.all([
          fetchEvents(),
          fetchPackets(),
        ]);

        const ownedEvents = allEvents.filter((e) => e.owner_id === ownerId);
        const ownedPackets = allPackets.filter((p) => p.owner_id === ownerId);

        if (!mounted) return;
        setMyEvents(ownedEvents);
        setMyPackets(ownedPackets);

        const relationsPerPacket = await Promise.all(
          ownedPackets.map((p) => fetchEventPacketsForPacket(p.packet_id)),
        );

        const map: PacketEventsMap = {};
        ownedPackets.forEach((p, idx) => {
          const rels = relationsPerPacket[idx];
          const ids = rels.map((r) => r.event_id);

          const evs = ids
            .map((id) => ownedEvents.find((e) => e.event_id === id))
            .filter((x): x is ApiEvent => Boolean(x));

          map[p.packet_id] = evs;
        });

        if (!mounted) return;
        setPacketEvents(map);
      } catch (e: any) {
        if (!mounted) return;
        setError(e?.message ?? "Failed to load owner dashboard");
      } finally {
        if (mounted) setLoading(false);
      }
    }

    if (!Number.isFinite(ownerId)) {
      setError("Owner not logged in (missing user.id).");
      setLoading(false);
      return;
    }

    load();
    return () => {
      mounted = false;
    };
  }, [ownerId]);

  if (loading) return <p className="muted">Loading...</p>;
  if (error) return <div className="error">{error}</div>;

  return (
    <div className="stack">
      <div>
        <h1>Owner Dashboard</h1>
        <p className="muted">
          Evenimentele si pachetele tale + evenimentele asociate fiecarui
          pachet.
        </p>

        <div className="card-actions">
          <Link to="/owner/events/new">
            <Button>Create Event</Button>
          </Link>
          <Link to="/owner/packets/new">
            <Button variant="ghost">Create Packet</Button>
          </Link>
        </div>
      </div>

      {/* My Events */}
      <div>
        <h2>My Events</h2>
        {myEvents.length === 0 ? (
          <p className="muted">Nu ai evenimente.</p>
        ) : (
          <div className="grid">
            {myEvents.map((e) => (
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

                  <Link to={`/owner/events/${e.event_id}/edit`}>
                    <Button>Edit</Button>
                  </Link>
                </div>
              </Card>
            ))}
          </div>
        )}
      </div>

      {/* My Packets + Events for each packet */}
      <div>
        <h2>My Packets</h2>
        {myPackets.length === 0 ? (
          <p className="muted">Nu ai pachete.</p>
        ) : (
          <div className="grid">
            {myPackets.map((p) => {
              const evs = packetEvents[p.packet_id] ?? [];

              return (
                <Card key={p.packet_id}>
                  <div className="card-title">{p.name}</div>
                  <div className="muted">
                    {p.location} • seats: {p.seats}
                  </div>
                  <p>{p.description}</p>

                  <div style={{ marginTop: 10 }}>
                    <div className="muted" style={{ marginBottom: 6 }}>
                      Evenimentele tale disponibile pentru acest pachet:
                    </div>

                    {evs.length === 0 ? (
                      <div className="muted">
                        Niciun eveniment al tău asociat.
                      </div>
                    ) : (
                      <div className="stack">
                        {evs.map((e) => (
                          <div key={e.event_id} className="user-pill">
                            <span>{e.name}</span>
                            <Link to={`/events/${e.event_id}`}>
                              <Button variant="ghost">Open</Button>
                            </Link>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>

                  <div className="card-actions">
                    <Link to={`/packets/${p.packet_id}`}>
                      <Button variant="ghost">View</Button>
                    </Link>

                    <Link to={`/owner/packets/${p.packet_id}/edit`}>
                      <Button>Edit</Button>
                    </Link>
                  </div>
                </Card>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
}
