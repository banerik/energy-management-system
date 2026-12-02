import { useState, useCallback } from 'react';
import { deviceApi } from '../services/api';

export function useDevices() {
  const [devices, setDevices] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const fetchDevices = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const data = await deviceApi.getAll();
      setDevices(data);
      return data;
    } catch (err) {
      setError(err.message || 'Failed to load devices.');
      throw err;
    } finally {
      setLoading(false);
    }
  }, []);

  const fetchUserDevices = useCallback(async (userId) => {
    setLoading(true);
    setError('');
    try {
      const data = await deviceApi.getByUserId(userId);
      setDevices(data);
      return data;
    } catch (err) {
      setError(err.message || 'Failed to load user devices.');
      throw err;
    } finally {
      setLoading(false);
    }
  }, []);

  const createDevice = async (payload) => {
    const created = await deviceApi.create(payload);
    await fetchDevices();
    return created;
  };

  const updateDevice = async (id, payload) => {
    const updated = await deviceApi.update(id, payload);
    await fetchDevices();
    return updated;
  };

  const deleteDevice = async (id) => {
    await deviceApi.delete(id);
    await fetchDevices();
  };

  const assignDevice = async (deviceId, userId) => {
    const result = await deviceApi.assignToUser(deviceId, userId);
    await fetchDevices();
    return result;
  };

  return {
    devices,
    loading,
    error,
    setError,
    fetchDevices,
    fetchUserDevices,
    createDevice,
    updateDevice,
    deleteDevice,
    assignDevice
  };
}

