import { useState, useCallback } from 'react';
import { userApi } from '../services/api';

export function useUsers() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const fetchUsers = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const data = await userApi.getAll();
      setUsers(data);
      return data;
    } catch (err) {
      setError(err.message || 'Failed to fetch users.');
      throw err;
    } finally {
      setLoading(false);
    }
  }, []);

  const createUser = async (payload) => {
    const created = await userApi.create(payload);
    await fetchUsers();
    return created;
  };

  const updateUser = async (id, payload) => {
    const updated = await userApi.update(id, payload);
    await fetchUsers();
    return updated;
  };

  const deleteUser = async (id) => {
    await userApi.delete(id);
    await fetchUsers();
  };

  return {
    users,
    setUsers,
    loading,
    error,
    setError,
    fetchUsers,
    createUser,
    updateUser,
    deleteUser
  };
}

