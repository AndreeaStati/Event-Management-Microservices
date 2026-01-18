import { Link, NavLink } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import { Role } from "../auth/roles";
import Button from "./Button";

export default function Navbar() {
  const { user, logout } = useAuth();

  return (
    <header className="navbar">
      <div className="container navbar-inner">
        <Link to="/" className="brand">
          EventManager
        </Link>

        <nav className="navlinks">
          <NavLink to="/">Home</NavLink>

          {!user && <NavLink to="/login">Login</NavLink>}

          {user?.role === Role.ADMIN && (
            <NavLink to="/admin/users">Admin</NavLink>
          )}
          {user?.role === Role.OWNER_EVENT && (
            <NavLink to="/owner">Owner</NavLink>
          )}
          {user?.role === Role.CLIENT && <NavLink to="/client">Client</NavLink>}
        </nav>

        <div className="authbox">
          {user ? (
            <div className="user-pill">
              <span>{user.email}</span>
              <b>{user.role}</b>
              <Button variant="ghost" onClick={logout}>
                Logout
              </Button>
            </div>
          ) : (
            <span className="muted">Guest</span>
          )}
        </div>
      </div>
    </header>
  );
}
