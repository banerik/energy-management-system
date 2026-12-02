import React, { useState, useEffect } from 'react';
import UserManagement from './components/UserManagement';
import DeviceManagement from './components/DeviceManagement';
import ClientPortal from './components/ClientPortal';
import Login from './components/Login';
import { useAuth } from './hooks/useAuth';
import { useUsers } from './hooks/useUsers';
import './App.css';

export default function App() {
  const { currentUser, setCurrentUser, logout } = useAuth();
  const { users, fetchUsers, createUser, updateUser, deleteUser, setUsers } = useUsers();
  const [activeTab, setActiveTab] = useState('users');

  useEffect(() => {
    if (currentUser) {
      if (currentUser.role === 'CLIENT') {
        setActiveTab('client');
      } else {
        setActiveTab('users');
        fetchUsers();
      }
    }
  }, [currentUser, fetchUsers]);

  const handleLogout = () => {
    logout();
    setUsers([]);
  };

  if (!currentUser) {
    return (
      <div className="container">
        <header>
          <h1>Energy Management System</h1>
          <p style={{ color: '#555', fontSize: 13, margin: '5px 0 0 0' }}>Please log in to continue.</p>
        </header>
        <Login onLoginSuccess={(user) => setCurrentUser(user)} />
      </div>
    );
  }

  const isAdmin = currentUser.role === 'ADMIN';

  return (
    <div className="container">
      <header>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 15 }}>
          <h1>Energy Management System</h1>
          <div style={{ textAlign: 'right', fontSize: 13 }}>
            <span>Logged in as: <strong>{currentUser.name || currentUser.username}</strong> ({currentUser.role})</span>
            <button
              onClick={handleLogout}
              className="btn-logout"
            >
              Logout
            </button>
          </div>
        </div>

        <div className="nav">
          {isAdmin && (
            <>
              <button
                className={activeTab === 'users' ? 'active' : ''}
                onClick={() => {
                  setActiveTab('users');
                  fetchUsers();
                }}
              >
                Users
              </button>
              <button
                className={activeTab === 'devices' ? 'active' : ''}
                onClick={() => setActiveTab('devices')}
              >
                Devices
              </button>
            </>
          )}
          {!isAdmin && (
            <button className="active" style={{ cursor: 'default' }}>
              My Devices
            </button>
          )}
        </div>
      </header>

      <main>
        {isAdmin && activeTab === 'users' && (
          <UserManagement
            users={users}
            onCreate={createUser}
            onUpdate={updateUser}
            onDelete={deleteUser}
          />
        )}
        {isAdmin && activeTab === 'devices' && (
          <DeviceManagement users={users} />
        )}
        {!isAdmin && (
          <ClientPortal currentUser={currentUser} />
        )}
      </main>
    </div>
  );
}
