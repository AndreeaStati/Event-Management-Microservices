import { FormEvent, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import Button from "../components/Button";
import Card from "../components/Card";

export default function Login() {
  const { login, user } = useAuth(); //
  const nav = useNavigate();
  const loc = useLocation() as any;

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const onSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setLoading(true);

    const r = await login(email, password);

    setLoading(false);

    if (!r.ok) {
      setError(r.message ?? "Login failed");
      return;
    }

    const from = loc.state?.from;
    if (from) {
      nav(from, { replace: true });
      return;
    }

    if (r.role === "ADMIN") nav("/admin/users", { replace: true });
    else if (r.role === "OWNER_EVENT") nav("/owner", { replace: true });
    else if (r.role === "CLIENT") nav("/client", { replace: true });
    else nav("/", { replace: true });
  };

  return (
    <div>
      <h1>Login</h1>

      <Card>
        <form className="form" onSubmit={onSubmit}>
          <label className="label">
            Email
            <input
              className="input"
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </label>

          <label className="label">
            Parolă
            <input
              className="input"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </label>

          {error && <div className="error">{error}</div>}

          <Button type="submit" disabled={loading}>
            {loading ? "Logging in..." : "Login"}
          </Button>
        </form>
      </Card>
    </div>
  );
}
