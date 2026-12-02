import React, { useState, useEffect } from 'react';
import { useDevices } from '../hooks/useDevices';

export default function DeviceManagement({ users }) {
  const {
    devices,
    loading,
    fetchDevices,
    createDevice,
    updateDevice,
    deleteDevice,
    assignDevice
  } = useDevices();

  const [msg, setMsg] = useState({ type: '', text: '' });
  const [showForm, setShowForm] = useState(false);
  const [editId, setEditId] = useState(null);
  const [form, setForm] = useState({
    description: '',
    address: '',
    maxHourlyConsumption: '',
    userId: ''
  });

  const [assignTargetDevice, setAssignTargetDevice] = useState(null);
  const [assignUserId, setAssignUserId] = useState('');

  useEffect(() => {
    fetchDevices();
  }, [fetchDevices]);

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const startCreate = () => {
    setEditId(null);
    setForm({ description: '', address: '', maxHourlyConsumption: '', userId: '' });
    setShowForm(true);
  };

  const startEdit = (dev) => {
    setEditId(dev.id);
    setForm({
      description: dev.description,
      address: dev.address,
      maxHourlyConsumption: dev.maxHourlyConsumption,
      userId: dev.userId || ''
    });
    setShowForm(true);
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setMsg({ type: '', text: '' });

    const payload = {
      description: form.description,
      address: form.address,
      maxHourlyConsumption: parseFloat(form.maxHourlyConsumption),
      userId: form.userId || null
    };

    try {
      if (editId) {
        await updateDevice(editId, payload);
        setMsg({ type: 'success', text: `Device updated successfully.` });
      } else {
        await createDevice(payload);
        setMsg({ type: 'success', text: `Device created successfully.` });
      }
      setShowForm(false);
    } catch (err) {
      setMsg({ type: 'error', text: err.message });
    }
  };

  const handleDelete = async (dev) => {
    if (!window.confirm(`Delete device ${dev.description}?`)) return;
    try {
      await deleteDevice(dev.id);
      setMsg({ type: 'success', text: `Device deleted successfully.` });
    } catch (err) {
      setMsg({ type: 'error', text: err.message });
    }
  };

  const handleAssignSave = async (e) => {
    e.preventDefault();
    if (!assignUserId) return;
    try {
      await assignDevice(assignTargetDevice.id, assignUserId);
      setMsg({ type: 'success', text: `Device assigned successfully.` });
      setAssignTargetDevice(null);
    } catch (err) {
      setMsg({ type: 'error', text: err.message });
    }
  };

  const getUserName = (userId) => {
    if (!userId) return 'None';
    const u = users.find((x) => x.id === userId);
    return u ? `${u.name} (${u.username})` : userId;
  };

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 15 }}>
        <h2>Device Management</h2>
        <button className="btn-primary" onClick={startCreate}>
          Add Device
        </button>
      </div>

      {msg.text && (
        <div className={msg.type === 'error' ? 'msg-error' : 'msg-success'}>
          {msg.text}
        </div>
      )}

      {assignTargetDevice && (
        <div className="assign-box">
          <form onSubmit={handleAssignSave}>
            <strong>Assign Device: </strong> {assignTargetDevice.description} &nbsp;|&nbsp;
            <label style={{ marginLeft: 10 }}>User: </label>
            <select
              value={assignUserId}
              onChange={(e) => setAssignUserId(e.target.value)}
              required
              style={{ padding: 4, margin: '0 10px' }}
            >
              <option value="">Select User</option>
              {users.map((u) => (
                <option key={u.id} value={u.id}>
                  {u.name} ({u.username})
                </option>
              ))}
            </select>
            <button type="submit" className="btn-primary" style={{ padding: '4px 10px' }}>
              Save
            </button>
            <button
              type="button"
              className="btn-secondary"
              onClick={() => setAssignTargetDevice(null)}
              style={{ padding: '4px 10px', marginLeft: 5 }}
            >
              Cancel
            </button>
          </form>
        </div>
      )}

      {showForm && (
        <fieldset>
          <legend>{editId ? 'Edit Device' : 'New Device'}</legend>
          <form onSubmit={handleSave}>
            <div className="form-row">
              <div className="form-group">
                <label>Description</label>
                <input
                  type="text"
                  name="description"
                  value={form.description}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="form-group">
                <label>Address</label>
                <input
                  type="text"
                  name="address"
                  value={form.address}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="form-group">
                <label>Max Consumption (kWh)</label>
                <input
                  type="number"
                  step="0.1"
                  name="maxHourlyConsumption"
                  value={form.maxHourlyConsumption}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="form-group">
                <label>Assigned User</label>
                <select name="userId" value={form.userId} onChange={handleChange}>
                  <option value="">None</option>
                  {users.map((u) => (
                    <option key={u.id} value={u.id}>
                      {u.name} ({u.username})
                    </option>
                  ))}
                </select>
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

      {loading ? (
        <p>Loading devices...</p>
      ) : devices.length === 0 ? (
        <p>No devices registered.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Description</th>
              <th>Address</th>
              <th>Max Consumption (kWh)</th>
              <th>Assigned User</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {devices.map((d) => (
              <tr key={d.id}>
                <td>{d.description}</td>
                <td>{d.address}</td>
                <td>{d.maxHourlyConsumption}</td>
                <td>{getUserName(d.userId)}</td>
                <td>
                  <button
                    className="btn-sm"
                    onClick={() => {
                      setAssignTargetDevice(d);
                      setAssignUserId(d.userId || '');
                    }}
                  >
                    Assign
                  </button>
                  <button className="btn-sm" onClick={() => startEdit(d)}>
                    Edit
                  </button>
                  <button className="btn-sm btn-delete" onClick={() => handleDelete(d)}>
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
