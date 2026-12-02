import React, { useState, useEffect, useCallback } from 'react';
import { useDevices } from '../hooks/useDevices';
import { monitoringApi } from '../services/api';
import EnergyConsumptionChart from './EnergyConsumptionChart';

const getTodayString = () => {
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  const day = String(now.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
};

export default function ClientPortal({ currentUser }) {
  const { devices, loading: devicesLoading, error: devicesError, fetchUserDevices } = useDevices();

  const [selectedDeviceId, setSelectedDeviceId] = useState('');
  const [selectedDate, setSelectedDate] = useState(getTodayString());
  const [consumptionData, setConsumptionData] = useState(null);
  const [chartLoading, setChartLoading] = useState(false);
  const [chartError, setChartError] = useState(null);

  // Fetch client devices on mount
  useEffect(() => {
    if (currentUser?.id) {
      fetchUserDevices(currentUser.id);
    }
  }, [currentUser, fetchUserDevices]);

  // Select first device by default
  useEffect(() => {
    if (devices && devices.length > 0 && !selectedDeviceId) {
      setSelectedDeviceId(devices[0].id);
    }
  }, [devices, selectedDeviceId]);

  // Load consumption data from monitoring service
  const loadConsumption = useCallback(async (deviceId, date) => {
    if (!deviceId || !date) return;
    setChartLoading(true);
    setChartError(null);
    try {
      const data = await monitoringApi.getDailyConsumption(deviceId, date);
      setConsumptionData(data);
    } catch (err) {
      setChartError(err.message || 'Failed to load energy consumption.');
      setConsumptionData(null);
    } finally {
      setChartLoading(false);
    }
  }, []);

  useEffect(() => {
    if (selectedDeviceId && selectedDate) {
      loadConsumption(selectedDeviceId, selectedDate);
    }
  }, [selectedDeviceId, selectedDate, loadConsumption]);

  const shiftDate = (days) => {
    const parts = selectedDate.split('-');
    const dt = new Date(parseInt(parts[0]), parseInt(parts[1]) - 1, parseInt(parts[2]));
    dt.setDate(dt.getDate() + days);
    const yr = dt.getFullYear();
    const mo = String(dt.getMonth() + 1).padStart(2, '0');
    const da = String(dt.getDate()).padStart(2, '0');
    setSelectedDate(`${yr}-${mo}-${da}`);
  };

  const selectedDevice = devices?.find((d) => d.id === selectedDeviceId);

  return (
    <div>
      <h2>My Devices</h2>
      <p style={{ color: '#555', fontSize: 14 }}>
        Smart energy metering devices assigned to your client account.
      </p>

      {devicesError && <div className="msg-error">{devicesError}</div>}

      {devicesLoading ? (
        <p>Loading devices...</p>
      ) : devices.length === 0 ? (
        <p>No devices currently assigned to your account.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Description</th>
              <th>Address</th>
              <th>Max Limit (kWh)</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {devices.map((d) => {
              const isSelected = d.id === selectedDeviceId;
              return (
                <tr key={d.id} style={{ backgroundColor: isSelected ? '#e8f5e9' : 'transparent' }}>
                  <td>
                    <strong>{d.description}</strong>
                    {isSelected && (
                      <span style={{ marginLeft: 8, fontSize: 11, color: '#2e7d32' }}>
                        (Selected)
                      </span>
                    )}
                  </td>
                  <td>{d.address}</td>
                  <td>{d.maxHourlyConsumption}</td>
                  <td>
                    <button
                      className="btn-sm"
                      onClick={() => setSelectedDeviceId(d.id)}
                      disabled={isSelected}
                    >
                      {isSelected ? 'Viewing' : 'Select'}
                    </button>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      )}

      {/* Energy consumption section */}
      {selectedDeviceId && (
        <div style={{ marginTop: 28 }}>
          <h3>Hourly Energy Consumption</h3>
          {selectedDevice && (
            <p style={{ color: '#555', fontSize: 14 }}>
              Selected Device: <strong>{selectedDevice.description}</strong> ({selectedDevice.address})
            </p>
          )}

          <fieldset>
            <legend>Select Date</legend>
            <div className="form-row">
              <div className="form-group" style={{ maxWidth: 180 }}>
                <label>Date:</label>
                <input
                  type="date"
                  value={selectedDate}
                  onChange={(e) => setSelectedDate(e.target.value)}
                />
              </div>
              <div style={{ display: 'flex', alignItems: 'flex-end', gap: 6, marginBottom: 10 }}>
                <button
                  type="button"
                  className="btn-secondary"
                  onClick={() => shiftDate(-1)}
                >
                  Previous Day
                </button>
                <button
                  type="button"
                  className="btn-secondary"
                  onClick={() => setSelectedDate(getTodayString())}
                >
                  Today
                </button>
                <button
                  type="button"
                  className="btn-secondary"
                  onClick={() => shiftDate(1)}
                >
                  Next Day
                </button>
                <button
                  type="button"
                  className="btn-primary"
                  onClick={() => loadConsumption(selectedDeviceId, selectedDate)}
                >
                  Refresh
                </button>
              </div>
            </div>
          </fieldset>

          <EnergyConsumptionChart
            data={consumptionData}
            loading={chartLoading}
            error={chartError}
          />
        </div>
      )}
    </div>
  );
}
