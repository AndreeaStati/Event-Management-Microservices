import { useAuth } from "../../auth/AuthContext";
import Card from "../../components/Card";

export default function Profile() {
  const { user } = useAuth();

  return (
    <div>
      <h1>Profile</h1>
      <Card>
        <p>
          <b>Email:</b> {user?.email}
        </p>
        <p>
          <b>Role:</b> {user?.role}
        </p>
        <p className="muted">Placeholder (API later).</p>
      </Card>
    </div>
  );
}
