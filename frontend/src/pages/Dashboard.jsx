import { useState, useEffect, useCallback } from "react";
import { taskAPI } from "../services/api";
import { useAuth } from "../context/AuthContext";
import TaskCard   from "../components/TaskCard";
import TaskModal  from "../components/TaskModal";

export default function Dashboard() {
  const { user, isAdmin } = useAuth();
  const [tasks, setTasks]       = useState([]);
  const [total, setTotal]       = useState(0);
  const [loading, setLoading]   = useState(true);
  const [error, setError]       = useState("");
  const [showModal, setShowModal] = useState(false);
  const [editTask, setEditTask]   = useState(null);
  const [filters, setFilters]     = useState({ status: "", priority: "" });

  const fetchTasks = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const params = {};
      if (filters.status)   params.status   = filters.status;
      if (filters.priority) params.priority = filters.priority;
      const res = await taskAPI.getAll(params);
      setTasks(res.data.data);
      setTotal(res.data.total);
    } catch (err) {
      setError(err.response?.data?.message || "Failed to load tasks");
    } finally {
      setLoading(false);
    }
  }, [filters]);

  useEffect(() => { fetchTasks(); }, [fetchTasks]);

  const handleCreate = async (data) => {
    await taskAPI.create(data);
    fetchTasks();
  };

  const handleUpdate = async (data) => {
    await taskAPI.update(editTask._id, data);
    fetchTasks();
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Delete this task?")) return;
    try {
      await taskAPI.delete(id);
      fetchTasks();
    } catch (err) {
      alert(err.response?.data?.message || "Failed to delete task");
    }
  };

  const openCreate = () => { setEditTask(null); setShowModal(true); };
  const openEdit   = (task) => { setEditTask(task); setShowModal(true); };

  // Stats derived from ALL tasks (unfiltered shown in cards)
  const stats = {
    total:      total,
    todo:       tasks.filter((t) => t.status === "todo").length,
    inProgress: tasks.filter((t) => t.status === "in-progress").length,
    done:       tasks.filter((t) => t.status === "done").length,
  };

  return (
    <>
      <div className="page-header">
        <h1 className="page-title">
          {isAdmin ? "All Tasks" : `My Tasks`}
          <span style={{ fontSize: "1rem", color: "var(--muted)", fontWeight: 400, marginLeft: "0.75rem" }}>
            Welcome, {user?.name} 👋
          </span>
        </h1>
        <button className="btn btn-primary" onClick={openCreate}>+ New Task</button>
      </div>

      {/* Stats */}
      <div className="stats-grid">
        <div className="stat-card total">
          <div className="stat-label">Total</div>
          <div className="stat-value">{stats.total}</div>
        </div>
        <div className="stat-card todo">
          <div className="stat-label">To Do</div>
          <div className="stat-value">{stats.todo}</div>
        </div>
        <div className="stat-card progress">
          <div className="stat-label">In Progress</div>
          <div className="stat-value">{stats.inProgress}</div>
        </div>
        <div className="stat-card done">
          <div className="stat-label">Done</div>
          <div className="stat-value">{stats.done}</div>
        </div>
      </div>

      {/* Filters */}
      <div className="filters">
        <select value={filters.status} onChange={(e) => setFilters((f) => ({ ...f, status: e.target.value }))}>
          <option value="">All Statuses</option>
          <option value="todo">To Do</option>
          <option value="in-progress">In Progress</option>
          <option value="done">Done</option>
        </select>
        <select value={filters.priority} onChange={(e) => setFilters((f) => ({ ...f, priority: e.target.value }))}>
          <option value="">All Priorities</option>
          <option value="high">High</option>
          <option value="medium">Medium</option>
          <option value="low">Low</option>
        </select>
        {(filters.status || filters.priority) && (
          <button className="btn btn-secondary btn-sm" onClick={() => setFilters({ status: "", priority: "" })}>
            ✕ Clear Filters
          </button>
        )}
      </div>

      {/* Content */}
      {error && <div className="alert alert-error">{error}</div>}

      {loading ? (
        <div className="spinner" />
      ) : tasks.length === 0 ? (
        <div className="empty-state">
          <div className="emoji">📋</div>
          <h3>No tasks found</h3>
          <p>
            {filters.status || filters.priority
              ? "Try adjusting your filters."
              : "Click \"+ New Task\" to get started!"}
          </p>
        </div>
      ) : (
        <div className="tasks-grid">
          {tasks.map((task) => (
            <TaskCard key={task._id} task={task} onEdit={openEdit} onDelete={handleDelete} />
          ))}
        </div>
      )}

      {/* Modal */}
      {showModal && (
        <TaskModal
          task={editTask}
          onSave={editTask?._id ? handleUpdate : handleCreate}
          onClose={() => setShowModal(false)}
        />
      )}
    </>
  );
}
