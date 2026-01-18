import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import Card from "../components/Card";
import Button from "../components/Button";
import Tabs from "../components/Tabs";
import { fetchEvents } from "../services/eventService";
import { fetchPackets } from "../services/packetService";
import type { ApiEvent } from "../types/apiEvent";
import type { ApiPacket } from "../types/apiPacket";
import { Role } from "../auth/roles";

export default function Home() {
  const { user } = useAuth();
  const isClient = user?.role === Role.CLIENT;
  const [tab, setTab] = useState<"events" | "packets">("events");

  const [events, setEvents] = useState<ApiEvent[]>([]);
  const [packets, setPackets] = useState<ApiPacket[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const isOwner = user?.role === "OWNER_EVENT";
  const myId = user?.id;

  useEffect(() => {
    let mounted = true;

    async function load() {
      setLoading(true);
      setError(null);
      try {
        const [ev, pk] = await Promise.all([fetchEvents(), fetchPackets()]);
        if (!mounted) return;
        setEvents(ev);
        setPackets(pk);
      } catch (e: any) {
        if (!mounted) return;
        setError(e?.message ?? "Failed to load data");
      } finally {
        if (mounted) setLoading(false);
      }
    }

    load();
    return () => {
      mounted = false;
    };
  }, []);

  const mappedEvents = useMemo(() => {
    return events.map((e) => ({
      id: e.event_id,
      title: e.name,
      location: e.location,
      seats: e.seats,
      ownerId: e.owner_id,
      description: e.description,
    }));
  }, [events]);

  const mappedPackets = useMemo(() => {
    return packets.map((p) => ({
      id: p.packet_id,
      name: p.name,
      location: p.location,
      seats: p.seats,
      ownerId: p.owner_id,
      description: p.description,
    }));
  }, [packets]);

  return (
    <div>
      <h1>Browse</h1>
      <p className="muted">Evenimente si pachete..</p>

      <Tabs value={tab} onChange={setTab} />

      {loading && <p className="muted">Loading...</p>}
      {error && <div className="error">{error}</div>}

      {!loading && !error && tab === "events" && (
        <div className="grid">
          {mappedEvents.map((e) => {
            const mine = isOwner && e.ownerId === myId;
            return (
              <Card key={e.id}>
                <div className="card-title">{e.title}</div>
                <div className="muted">
                  {e.location} • seats: {e.seats}
                </div>
                <p>{e.description}</p>

                <div className="card-actions">
                  <Link to={`/events/${e.id}`}>
                    <Button variant="ghost">View</Button>
                  </Link>

                  {isClient && (
                    <Button
                      onClick={() =>
                        alert(`Cumperi bilet pentru event ${e.id}`)
                      }
                    >
                      Cumpara bilet
                    </Button>
                  )}

                  {mine && (
                    <>
                      <Button disabled title="API later">
                        Edit
                      </Button>
                      <Button disabled variant="ghost" title="API later">
                        Delete
                      </Button>
                    </>
                  )}
                </div>
              </Card>
            );
          })}
          {mappedEvents.length === 0 && <p className="muted">No events.</p>}
        </div>
      )}

      {!loading && !error && tab === "packets" && (
        <div className="grid">
          {mappedPackets.map((p) => {
            const mine = isOwner && p.ownerId === myId;
            return (
              <Card key={p.id}>
                <div className="card-title">{p.name}</div>
                <div className="muted">
                  {p.location} • seats: {p.seats}
                </div>
                <p>{p.description}</p>

                <div className="card-actions">
                  <Link to={`/packets/${p.id}`}>
                    <Button variant="ghost">View</Button>
                  </Link>
                  {isClient && (
                    <Button onClick={() => alert(`Cumperi pachetul ${p.id}`)}>
                      Cumpara pachet
                    </Button>
                  )}
                  {mine && (
                    <>
                      <Button disabled title="API later">
                        Edit
                      </Button>
                      <Button disabled variant="ghost" title="API later">
                        Delete
                      </Button>
                    </>
                  )}
                </div>
              </Card>
            );
          })}
          {mappedPackets.length === 0 && <p className="muted">No packets.</p>}
        </div>
      )}
    </div>
  );
}
