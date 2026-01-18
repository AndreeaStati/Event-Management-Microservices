import { useEffect, useState, FormEvent } from "react";
import Card from "../../components/Card";
import Button from "../../components/Button";
import {
  fetchUsers,
  createUser,
  type ApiUser,
  type CreateUserPayload,
} from "../../services/userService";

export default function Users() {
  const [users, setUsers] = useState<ApiUser[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // form state
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [role, setRole] = useState<CreateUserPayload["role"]>("CLIENT");
  const [creating, setCreating] = useState(false);

  async function reload() {
    setLoading(true);
    setError(null);
    try {
      const data = await fetchUsers();
      setUsers(data);
    } catch (e: any) {
      setError(e?.message ?? "Failed to load users");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    reload();
  }, []);

  async function onCreate(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setCreating(true);

    try {
      const newUser = await createUser({
        email,
        password,
        role,
      });

      // update UI imediat
      setUsers((prev) => [newUser, ...prev]);

      // reset form
      setEmail("");
      setPassword("");
      setRole("CLIENT");
    } catch (err: any) {
      setError(err?.message ?? "Create failed");
    } finally {
      setCreating(false);
    }
  }

  if (loading) return <p className="muted">Loading...</p>;

  return (
    <div className="stack">
      <div>
        <h1>Users (admin)</h1>
        <p className="muted">
          Creezi useri direct în baza de date (idm-service).
        </p>
      </div>

      {/* CREATE USER */}
      <Card>
        <h3 style={{ marginTop: 0 }}>Create user</h3>

        <form className="form" onSubmit={onCreate}>
          <label className="label">
            Email
            <input
              className="input"
              type="email"
              value={email}
              onChange={(ev) => setEmail(ev.target.value)}
              required
            />
          </label>

          <label className="label">
            Password
            <input
              className="input"
              type="password"
              value={password}
              onChange={(ev) => setPassword(ev.target.value)}
              required
            />
          </label>

          <label className="label">
            Role
            <select
              className="input"
              value={role}
              onChange={(ev) => setRole(ev.target.value as any)}
            >
              <option value="CLIENT">CLIENT</option>
              <option value="OWNER_EVENT">OWNER_EVENT</option>
              <option value="ADMIN">ADMIN</option>
            </select>
          </label>

          <div className="card-actions">
            <Button type="submit" disabled={creating}>
              {creating ? "Creating..." : "Create"}
            </Button>
            <Button type="button" variant="ghost" onClick={reload}>
              Refresh
            </Button>
          </div>

          {error && <div className="error">{error}</div>}
        </form>
      </Card>

      {/* USERS TABLE */}
      <Card>
        <table className="table">
          <thead>
            <tr>
              <th>Id</th>
              <th>Email</th>
              <th>Role</th>
            </tr>
          </thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.id}>
                <td>{u.id}</td>
                <td>{u.email}</td>
                <td>{u.role}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
    </div>
  );
}
