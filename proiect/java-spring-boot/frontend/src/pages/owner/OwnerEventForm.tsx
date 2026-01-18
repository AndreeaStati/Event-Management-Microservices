import { FormEvent, useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import Card from "../../components/Card";
import Button from "../../components/Button";
import {
  fetchEventById,
  createEvent,
  updateEvent,
} from "../../services/eventService";

export default function OwnerEventForm({ mode }: { mode: "create" | "edit" }) {
  const { id } = useParams();
  const nav = useNavigate();

  const [name, setName] = useState("");
  const [location, setLocation] = useState("");
  const [seats, setSeats] = useState<number>(100);
  const [description, setDescription] = useState("");

  const [loading, setLoading] = useState(mode === "edit");
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let mounted = true;
    async function load() {
      if (mode !== "edit") return;
      setLoading(true);
      setError(null);
      try {
        const e = await fetchEventById(Number(id));
        if (!e) throw new Error("Event not found");
        if (!mounted) return;
        setName(e.name);
        setLocation(e.location ?? "");
        setSeats(e.seats ?? 0);
        setDescription(e.description ?? "");
      } catch (err: any) {
        if (mounted) setError(err?.message ?? "Failed to load");
      } finally {
        if (mounted) setLoading(false);
      }
    }
    load();
    return () => {
      mounted = false;
    };
  }, [mode, id]);

  async function onSubmit(ev: FormEvent) {
    ev.preventDefault();
    setError(null);
    try {
      const payload = { name, location, seats, description };

      if (mode === "create") {
        await createEvent(payload);
      } else {
        await updateEvent(Number(id), payload);
      }
      nav("/owner", { replace: true });
    } catch (err: any) {
      setError(err?.message ?? "Save failed");
    }
  }

  if (loading) return <p className="muted">Loading...</p>;

  return (
    <div>
      <h1>{mode === "create" ? "Create Event" : "Edit Event"}</h1>
      <Card>
        <form className="form" onSubmit={onSubmit}>
          <label className="label">
            Name
            <input
              className="input"
              value={name}
              onChange={(e) => setName(e.target.value)}
              required
            />
          </label>
          <label className="label">
            Location
            <input
              className="input"
              value={location}
              onChange={(e) => setLocation(e.target.value)}
            />
          </label>
          <label className="label">
            Seats
            <input
              className="input"
              type="number"
              value={seats}
              onChange={(e) => setSeats(Number(e.target.value))}
              min={0}
            />
          </label>
          <label className="label">
            Description
            <textarea
              className="input"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              rows={4}
            />
          </label>

          {error && <div className="error">{error}</div>}

          <div className="card-actions">
            <Button type="submit">
              {mode === "create" ? "Create" : "Save"}
            </Button>
            <Button type="button" variant="ghost" onClick={() => nav(-1)}>
              Cancel
            </Button>
          </div>
        </form>
      </Card>
    </div>
  );
}
