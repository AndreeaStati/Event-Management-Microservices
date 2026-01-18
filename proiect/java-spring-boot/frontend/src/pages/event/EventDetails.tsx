import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import Card from "../../components/Card";
import { fetchEventById } from "../../services/eventService";

export default function EventDetails() {
  const { id } = useParams();
  const [data, setData] = useState<any>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let mounted = true;
    async function load() {
      setLoading(true);
      setError(null);
      try {
        const d = await fetchEventById(Number(id));
        if (mounted) setData(d);
      } catch (e: any) {
        if (mounted) setError(e?.message ?? "Failed");
      } finally {
        if (mounted) setLoading(false);
      }
    }
    load();
    return () => {
      mounted = false;
    };
  }, [id]);

  if (loading) return <p className="muted">Loading...</p>;
  if (error) return <div className="error">{error}</div>;
  if (!data) return <p className="muted">Not found.</p>;

  // daca backend iti intoarce { name, location, ... } direct in data
  const e = data;

  return (
    <div>
      <h1>{e.name}</h1>
      <Card>
        <p className="muted">
          {e.location} • seats: {e.seats}
        </p>
        <p>{e.description}</p>
        <p className="muted">
          event_id: {e.event_id} • owner_id: {e.owner_id}
        </p>
      </Card>
    </div>
  );
}
