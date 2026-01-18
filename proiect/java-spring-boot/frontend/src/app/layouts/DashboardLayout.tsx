import { NavLink, Outlet } from "react-router-dom";
import { useAuth } from "../../auth/AuthContext";

export default function DashboardLayout() {
  const { user } = useAuth();

  return (
    <div className="container dashboard">
      <aside className="sidebar">
        <div className="sidebar-title">Dashboard</div>
        <div className="sidebar-sub">
          {user?.email} • <b>{user?.role}</b>
        </div>

        {user?.role === "ADMIN" && (
          <nav className="sidebar-nav">
            <NavLink to="/admin/users">Users</NavLink>
          </nav>
        )}

        {user?.role === "OWNER_EVENT" && (
          <nav className="sidebar-nav">
            <NavLink to="/owner">Overview</NavLink>
          </nav>
        )}

        {user?.role === "CLIENT" && (
          <nav className="sidebar-nav">
            <NavLink to="/client">Overview</NavLink>
            <NavLink to="/client/my-tickets">My Tickets</NavLink>
            <NavLink to="/client/profile">Profile</NavLink>
          </nav>
        )}
      </aside>

      <section className="dash-content">
        <Outlet />
      </section>
    </div>
  );
}
