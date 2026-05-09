import { useAuth } from "../context/AuthContext";

const statusLabel = { "todo": "To Do", "in-progress": "In Progress", "done": "Done" };

export default function TaskCard({ task, onEdit, onDelete }) {
  const { isAdmin, user } = useAuth();
  const canModify = isAdmin || task.createdBy?._id === user?._id;

  return (
    <div className={`task-card priority-${task.priority}`}>
      <div className="task-card-header">
        <span className="task-title">{task.title}</span>
        {canModify && (
          <div className="task-actions">
            <button className="btn btn-secondary btn-sm" onClick={() => onEdit(task)} title="Edit">✏️</button>
            <button className="btn btn-danger btn-sm" onClick={() => onDelete(task._id)} title="Delete">🗑️</button>
          </div>
        )}
      </div>

      {task.description && <p className="task-desc">{task.description}</p>}

      <div className="task-meta">
        <span className={`badge badge-${task.status}`}>{statusLabel[task.status]}</span>
        <span className={`badge badge-${task.priority}`}>{task.priority} priority</span>
        {task.dueDate && (
          <span className="badge" style={{ background: "#f1f5f9", color: "#475569" }}>
            📅 {new Date(task.dueDate).toLocaleDateString()}
          </span>
        )}
        {isAdmin && task.createdBy && (
          <span className="badge" style={{ background: "#ede9fe", color: "#5b21b6" }}>
            👤 {task.createdBy.name}
          </span>
        )}
      </div>
    </div>
  );
}
