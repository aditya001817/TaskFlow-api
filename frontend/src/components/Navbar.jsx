import { Link, useNavigate, useLocation } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function Navbar() {
  const { user, logout, isAdmin } = useAuth();
  const navigate  = useNavigate();
  const location  = useLocation();

  const handleLogout = () => { logout(); navigate("/login"); };

  return (
    <nav className="navbar">
      <div className="navbar-inner">
        <Link to="/dashboard" className="navbar-brand">⚡ TaskFlow</Link>

        <div className="navbar-nav">
          {isAdmin && (
            <Link
              to="/admin"
              className="btn btn-secondary btn-sm"
              style={location.pathname === "/admin" ? { background: "#e0e7ff", color: "var(--primary)" } : {}}
            >
              👑 Admin Panel
            </Link>
          )}

          <span className="nav-user">
            👤 {user?.name}
            <span className="nav-badge">{user?.role}</span>
          </span>

          <button className="btn btn-secondary btn-sm" onClick={handleLogout}>
            Logout
          </button>
        </div>
      </div>
    </nav>
  );
}
