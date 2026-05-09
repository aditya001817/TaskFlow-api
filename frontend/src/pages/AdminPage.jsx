import { useState, useEffect } from "react";
import { userAPI } from "../services/api";

export default function AdminPage() {
  const [users, setUsers]   = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError]     = useState("");
  const [success, setSuccess] = useState("");

  const fetchUsers = async () => {
    setLoading(true);
    setError("");
    try {
      const res = await userAPI.getAll();
      setUsers(res.data.data);
    } catch (err) {
      setError(err.response?.data?.message || "Failed to load users");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetchUsers(); }, []);

  const flash = (msg) => { setSuccess(msg); setTimeout(() => setSuccess(""), 3000); };

  const handleRoleToggle = async (user) => {
    const newRole = user.role === "admin" ? "user" : "admin";
    if (!window.confirm(`Change ${user.name}'s role to ${newRole}?`)) return;
    try {
      await userAPI.updateRole(user._id, newRole);
      flash(`${user.name}'s role updated to ${newRole}`);
      fetchUsers();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to update role");
    }
  };

  const handleDeactivate = async (user) => {
    if (!window.confirm(`Deactivate ${user.name}? They won't be able to log in.`)) return;
    try {
      await userAPI.deactivate(user._id);
      flash(`${user.name} has been deactivated`);
      fetchUsers();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to deactivate user");
    }
  };

  return (
    <>
      <div className="page-header">
        <h1 className="page-title">👑 Admin Panel</h1>
        <span style={{ color: "var(--muted)", fontSize: "0.9rem" }}>{users.length} users total</span>
      </div>

      {error   && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">✅ {success}</div>}

      {loading ? (
        <div className="spinner" />
      ) : (
        <div style={{ background: "var(--card)", borderRadius: "var(--radius)", boxShadow: "var(--shadow)", overflow: "hidden" }}>
          <table style={{ width: "100%", borderCollapse: "collapse" }}>
            <thead>
              <tr style={{ background: "var(--secondary)", textAlign: "left" }}>
                <th style={th}>Name</th>
                <th style={th}>Email</th>
                <th style={th}>Role</th>
                <th style={th}>Status</th>
                <th style={th}>Joined</th>
                <th style={th}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {users.map((u) => (
                <tr key={u._id} style={{ borderTop: "1px solid var(--border)" }}>
                  <td style={td}><strong>{u.name}</strong></td>
                  <td style={td}><span style={{ color: "var(--muted)" }}>{u.email}</span></td>
                  <td style={td}>
                    <span className={`badge ${u.role === "admin" ? "badge-high" : "badge-todo"}`}>
                      {u.role === "admin" ? "👑 admin" : "👤 user"}
                    </span>
                  </td>
                  <td style={td}>
                    <span className={`badge ${u.isActive ? "badge-done" : "badge-high"}`}>
                      {u.isActive ? "Active" : "Inactive"}
                    </span>
                  </td>
                  <td style={td}>
                    <span style={{ color: "var(--muted)", fontSize: "0.85rem" }}>
                      {new Date(u.createdAt).toLocaleDateString()}
                    </span>
                  </td>
                  <td style={td}>
                    <div style={{ display: "flex", gap: "0.4rem" }}>
                      <button
                        className="btn btn-secondary btn-sm"
                        onClick={() => handleRoleToggle(u)}
                        title="Toggle role"
                      >
                        {u.role === "admin" ? "→ User" : "→ Admin"}
                      </button>
                      {u.isActive && (
                        <button
                          className="btn btn-danger btn-sm"
                          onClick={() => handleDeactivate(u)}
                          title="Deactivate"
                        >
                          Deactivate
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>

          {users.length === 0 && (
            <div className="empty-state">
              <div className="emoji">👥</div>
              <h3>No users found</h3>
            </div>
          )}
        </div>
      )}
    </>
  );
}

const th = { padding: "0.85rem 1rem", fontSize: "0.8rem", fontWeight: 700, textTransform: "uppercase", letterSpacing: "0.05em", color: "var(--muted)" };
const td = { padding: "0.85rem 1rem", fontSize: "0.9rem" };
