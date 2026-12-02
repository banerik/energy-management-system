import React, { useState } from 'react';

export default function UserManagement({ users, onCreate, onUpdate, onDelete }) {
  const [msg, setMsg] = useState({ type: '', text: '' });

  const [showForm, setShowForm] = useState(false);
  const [editId, setEditId] = useState(null);
  const [form, setForm] = useState({
    username: '',
    password: '',
    name: '',
    address: '',
    role: 'CLIENT'
  });

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const startCreate = () => {
    setEditId(null);
    setForm({ username: '', password: '', name: '', address: '', role: 'CLIENT' });
    setShowForm(true);
  };

  const startEdit = (user) => {
    setEditId(user.id);
    setForm({
      username: user.username,
      password: '',
      name: user.name,
      address: user.address || '',
      role: user.role
    });
    setShowForm(true);
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setMsg({ type: '', text: '' });

    try {
      if (editId) {
        const payload = { ...form };
        if (!payload.password) {
          payload.password = 'unchanged';
        }
        await onUpdate(editId, payload);
        setMsg({ type: 'success', text: `User ${form.name} updated successfully.` });
      } else {
        if (!form.password) {
          setMsg({ type: 'error', text: 'Password is required for new users.' });
          return;
        }
        await onCreate(form);
        setMsg({ type: 'success', text: `User ${form.name} created successfully.` });
      }
      setShowForm(false);
    } catch (err) {
      setMsg({ type: 'error', text: err.message });
    }
  };

  const handleDelete = async (user) => {
    if (!window.confirm(`Delete user ${user.name}?`)) return;
    try {
      await onDelete(user.id);
      setMsg({ type: 'success', text: `User ${user.name} deleted successfully.` });
    } catch (err) {
      setMsg({ type: 'error', text: err.message });
    }
  };

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 15 }}>
        <h2>User Management</h2>
        <button className="btn-primary" onClick={startCreate}>
          Add User
        </button>
      </div>

      {msg.text && (
        <div className={msg.type === 'error' ? 'msg-error' : 'msg-success'}>
          {msg.text}
        </div>
      )}

      {showForm && (
        <fieldset>
          <legend>{editId ? 'Edit User' : 'New User'}</legend>
          <form onSubmit={handleSave}>
            <div className="form-row">
              <div className="form-group">
                <label>Name</label>
                <input
                  type="text"
                  name="name"
                  value={form.name}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="form-group">
                <label>Username</label>
                <input
                  type="text"
                  name="username"
                  value={form.username}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="form-group">
                <label>{editId ? 'Password (leave empty to keep)' : 'Password (4-10 chars)'}</label>
                <input
                  type="password"
                  name="password"
                  value={form.password}
                  onChange={handleChange}
                  minLength={editId && !form.password ? undefined : 4}
                  maxLength={10}
                  required={!editId}
                />
              </div>
              <div className="form-group">
                <label>Role</label>
                <select name="role" value={form.role} onChange={handleChange}>
                  <option value="CLIENT">CLIENT</option>
                  <option value="ADMIN">ADMIN</option>
                </select>
              </div>
            </div>
            <div className="form-row">
              <div className="form-group" style={{ flex: 1 }}>
                <label>Address (min. 4 characters)</label>
                <input
                  type="text"
                  name="address"
                  value={form.address}
                  onChange={handleChange}
                  minLength={4}
                  required
                />
              </div>
            </div>
            <div className="form-actions">
              <button type="submit" className="btn-primary">
                {editId ? 'Update' : 'Create'}
              </button>
              <button type="button" className="btn-secondary" onClick={() => setShowForm(false)}>
                Cancel
              </button>
            </div>
          </form>
        </fieldset>
      )}

      {users.length === 0 ? (
        <p>No users registered.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Name</th>
              <th>Username</th>
              <th>Role</th>
              <th>Address</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.id}>
                <td>{u.name}</td>
                <td>{u.username}</td>
                <td>{u.role}</td>
                <td>{u.address || '-'}</td>
                <td>
                  <button className="btn-sm" onClick={() => startEdit(u)}>
                    Edit
                  </button>
                  <button className="btn-sm btn-delete" onClick={() => handleDelete(u)}>
                    Delete
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
