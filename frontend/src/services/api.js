// API client for Auth, User, and Device services routed via Traefik

const extractErrorMessage = (data, defaultMsg) => {
  return data?.developerMessage || data?.message || defaultMsg;
};

export const authApi = {
  login: async (username, password) => {
    const res = await fetch('/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    });
    const data = await res.json().catch(() => ({}));
    if (!res.ok) {
      throw new Error(extractErrorMessage(data, 'Invalid username or password.'));
    }
    localStorage.setItem('auth_user', JSON.stringify(data));
    return data;
  },

  register: async (userData) => {
    const res = await fetch('/auth/register', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(userData)
    });
    const data = await res.json().catch(() => ({}));
    if (!res.ok) {
      throw new Error(extractErrorMessage(data, 'Registration failed.'));
    }
    localStorage.setItem('auth_user', JSON.stringify(data));
    return data;
  },

  logout: () => {
    localStorage.removeItem('auth_user');
  },

  getUser: () => {
    const raw = localStorage.getItem('auth_user');
    return raw ? JSON.parse(raw) : null;
  },

  getToken: () => {
    const user = authApi.getUser();
    return user ? user.token : null;
  }
};

const getAuthHeaders = () => {
  const token = authApi.getToken();
  const headers = { 'Content-Type': 'application/json' };
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  return headers;
};

export const userApi = {
  getAll: async () => {
    const res = await fetch('/users', { headers: getAuthHeaders() });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(extractErrorMessage(err, `Failed to fetch users (HTTP ${res.status}).`));
    }
    return res.json();
  },

  getById: async (id) => {
    const res = await fetch(`/users/${id}`, { headers: getAuthHeaders() });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(extractErrorMessage(err, `User not found (HTTP ${res.status}).`));
    }
    return res.json();
  },

  create: async (userData) => {
    const res = await fetch('/users', {
      method: 'POST',
      headers: getAuthHeaders(),
      body: JSON.stringify(userData)
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(extractErrorMessage(err, `Failed to create user (HTTP ${res.status}).`));
    }
    return res.json();
  },

  update: async (id, userData) => {
    const res = await fetch(`/users/${id}`, {
      method: 'PUT',
      headers: getAuthHeaders(),
      body: JSON.stringify(userData)
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(extractErrorMessage(err, `Failed to update user (HTTP ${res.status}).`));
    }
    return res.json();
  },

  delete: async (id) => {
    const res = await fetch(`/users/${id}`, {
      method: 'DELETE',
      headers: getAuthHeaders()
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(extractErrorMessage(err, `Failed to delete user (HTTP ${res.status}).`));
    }
  }
};

export const deviceApi = {
  getAll: async () => {
    const res = await fetch('/devices', { headers: getAuthHeaders() });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(extractErrorMessage(err, `Failed to fetch devices (HTTP ${res.status}).`));
    }
    return res.json();
  },

  getById: async (id) => {
    const res = await fetch(`/devices/${id}`, { headers: getAuthHeaders() });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(extractErrorMessage(err, `Device not found (HTTP ${res.status}).`));
    }
    return res.json();
  },

  getByUserId: async (userId) => {
    const res = await fetch(`/devices/user/${userId}`, { headers: getAuthHeaders() });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(extractErrorMessage(err, `Failed to fetch devices for user (HTTP ${res.status}).`));
    }
    return res.json();
  },

  create: async (deviceData) => {
    const res = await fetch('/devices', {
      method: 'POST',
      headers: getAuthHeaders(),
      body: JSON.stringify(deviceData)
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(extractErrorMessage(err, `Failed to create device (HTTP ${res.status}).`));
    }
    return res.json();
  },

  update: async (id, deviceData) => {
    const res = await fetch(`/devices/${id}`, {
      method: 'PUT',
      headers: getAuthHeaders(),
      body: JSON.stringify(deviceData)
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(extractErrorMessage(err, `Failed to update device (HTTP ${res.status}).`));
    }
    return res.json();
  },

  assignToUser: async (deviceId, userId) => {
    const res = await fetch(`/devices/${deviceId}/assign/${userId}`, {
      method: 'PUT',
      headers: getAuthHeaders()
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(extractErrorMessage(err, `Failed to assign device (HTTP ${res.status}).`));
    }
    return res.json();
  },

  delete: async (id) => {
    const res = await fetch(`/devices/${id}`, {
      method: 'DELETE',
      headers: getAuthHeaders()
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(extractErrorMessage(err, `Failed to delete device (HTTP ${res.status}).`));
    }
  }
};

export const monitoringApi = {
  getDailyConsumption: async (deviceId, date) => {
    const res = await fetch(`/monitoring/devices/${deviceId}?date=${date}`, {
      headers: getAuthHeaders()
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(extractErrorMessage(err, `Failed to fetch energy consumption (HTTP ${res.status}).`));
    }
    return res.json();
  }
};
