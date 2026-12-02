import React, { useState } from 'react';
import { useAuth } from '../hooks/useAuth';

export default function Login({ onLoginSuccess }) {
  const { login, register, loading, error, setError } = useAuth();
  const [isRegister, setIsRegister] = useState(false);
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

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      let user;
      if (isRegister) {
        user = await register({ ...form, role: 'CLIENT' });
      } else {
        user = await login(form.username, form.password);
      }
      onLoginSuccess(user);
    } catch {
      // Error is tracked in useAuth
    }
  };

  return (
    <div style={{ maxWidth: 380, margin: '50px auto' }}>
      <fieldset>
        <legend>{isRegister ? 'Register Account' : 'Login'}</legend>
        <form onSubmit={handleSubmit}>
          {error && <div className="msg-error">{error}</div>}

          {isRegister && (
            <>
              <div className="form-group" style={{ marginBottom: 10 }}>
                <label>Full Name</label>
                <input
                  type="text"
                  name="name"
                  value={form.name}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="form-group" style={{ marginBottom: 10 }}>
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
            </>
          )}

          <div className="form-group" style={{ marginBottom: 10 }}>
            <label>Username</label>
            <input
              type="text"
              name="username"
              value={form.username}
              onChange={handleChange}
              required
            />
          </div>

          <div className="form-group" style={{ marginBottom: 15 }}>
            <label>Password (4-10 characters)</label>
            <input
              type="password"
              name="password"
              value={form.password}
              onChange={handleChange}
              minLength={4}
              maxLength={10}
              required
            />
          </div>

          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <button type="submit" className="btn-primary" disabled={loading}>
              {loading ? 'Please wait...' : isRegister ? 'Register' : 'Login'}
            </button>
            <button
              type="button"
              style={{ background: 'none', border: 'none', color: '#2e7d32', cursor: 'pointer', textDecoration: 'underline' }}
              onClick={() => {
                setIsRegister(!isRegister);
                setError('');
              }}
            >
              {isRegister ? 'Back to Login' : 'Need an account? Register'}
            </button>
          </div>
        </form>
      </fieldset>
    </div>
  );
}
