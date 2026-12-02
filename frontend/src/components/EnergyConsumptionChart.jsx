import React, { useState } from 'react';

export default function EnergyConsumptionChart({ data, loading, error }) {
  const [hovered, setHovered] = useState(null);
  const [showTable, setShowTable] = useState(false);

  if (loading) {
    return <p>Loading hourly consumption data...</p>;
  }

  if (error) {
    return <div className="msg-error">Error: {error}</div>;
  }

  if (!data || !data.hourlyData || data.hourlyData.length === 0) {
    return (
      <div className="assign-box">
        No consumption data found for this device on the selected date.
      </div>
    );
  }

  const { hourlyData, maxHourlyConsumption, totalDailyConsumption } = data;

  // chart max value
  let maxVal = maxHourlyConsumption || 1.0;
  for (let i = 0; i < hourlyData.length; i++) {
    if (hourlyData[i].consumption > maxVal) {
      maxVal = hourlyData[i].consumption;
    }
  }
  // top padding
  const maxY = maxVal * 1.15 || 1.0;

  const chartWidth = 680;
  const chartHeight = 220;
  const paddingLeft = 45;
  const paddingBottom = 30;
  const paddingTop = 20;
  const paddingRight = 20;

  const plotWidth = chartWidth - paddingLeft - paddingRight;
  const plotHeight = chartHeight - paddingTop - paddingBottom;
  const barWidth = 18;
  const barSpacing = plotWidth / 24;

  const exceededCount = hourlyData.filter((item) => item.exceeded).length;

  return (
    <div style={{ marginTop: 15 }}>
      {/* summary */}
      <div className="assign-box">
        <strong>Daily Total:</strong> {totalDailyConsumption?.toFixed(2)} kWh |{' '}
        <strong>Max Limit:</strong> {maxHourlyConsumption != null ? maxHourlyConsumption.toFixed(2) : 'N/A'} kWh/h |{' '}
        <strong>Hours Over Limit:</strong> {exceededCount}
      </div>

      {exceededCount > 0 && (
        <div className="msg-error" style={{ marginBottom: 12 }}>
          Warning: Device exceeded the maximum hourly consumption limit in {exceededCount} hour(s) on this date!
        </div>
      )}

      {/* bar chart */}
      <div style={{ overflowX: 'auto', background: '#fff', border: '1px solid #ddd', padding: '10px 5px' }}>
        <svg width={chartWidth} height={chartHeight} style={{ display: 'block', margin: '0 auto' }}>
          {/* grid lines */}
          {[0, 0.5, 1.0].map((fraction) => {
            const val = maxY * fraction;
            const y = paddingTop + plotHeight - fraction * plotHeight;
            return (
              <g key={fraction}>
                <line
                  x1={paddingLeft}
                  y1={y}
                  x2={chartWidth - paddingRight}
                  y2={y}
                  stroke="#eee"
                  strokeWidth="1"
                />
                <text x={paddingLeft - 6} y={y + 4} fontSize="11" textAnchor="end" fill="#666">
                  {val.toFixed(1)}
                </text>
              </g>
            );
          })}

          {/* axes */}
          <line
            x1={paddingLeft}
            y1={paddingTop + plotHeight}
            x2={chartWidth - paddingRight}
            y2={paddingTop + plotHeight}
            stroke="#444"
            strokeWidth="1"
          />
          <line
            x1={paddingLeft}
            y1={paddingTop}
            x2={paddingLeft}
            y2={paddingTop + plotHeight}
            stroke="#444"
            strokeWidth="1"
          />

          {/* limit line */}
          {maxHourlyConsumption != null && (
            <g>
              <line
                x1={paddingLeft}
                y1={paddingTop + plotHeight - (maxHourlyConsumption / maxY) * plotHeight}
                x2={chartWidth - paddingRight}
                y2={paddingTop + plotHeight - (maxHourlyConsumption / maxY) * plotHeight}
                stroke="#c62828"
                strokeWidth="1.5"
                strokeDasharray="4 4"
              />
              <text
                x={chartWidth - paddingRight}
                y={paddingTop + plotHeight - (maxHourlyConsumption / maxY) * plotHeight - 4}
                textAnchor="end"
                fontSize="11"
                fill="#c62828"
              >
                Limit ({maxHourlyConsumption} kWh)
              </text>
            </g>
          )}

          {/* consumption bars */}
          {hourlyData.map((item) => {
            const barH = (item.consumption / maxY) * plotHeight;
            const x = paddingLeft + item.hour * barSpacing + (barSpacing - barWidth) / 2;
            const y = paddingTop + plotHeight - barH;
            const isHovered = hovered === item.hour;

            return (
              <g
                key={item.hour}
                onMouseEnter={() => setHovered(item.hour)}
                onMouseLeave={() => setHovered(null)}
                style={{ cursor: 'pointer' }}
              >
                <title>{`Hour ${item.hour}:00 - ${item.consumption.toFixed(3)} kWh${item.exceeded ? ' (EXCEEDED LIMIT)' : ''}`}</title>
                <rect
                  x={x}
                  y={y}
                  width={barWidth}
                  height={Math.max(barH, 1)}
                  fill={item.exceeded ? '#c62828' : '#2e7d32'}
                  opacity={isHovered ? 0.75 : 1}
                  stroke={item.exceeded ? '#8e0000' : '#1b5e20'}
                  strokeWidth="1"
                />
                <text
                  x={x + barWidth / 2}
                  y={paddingTop + plotHeight + 15}
                  fontSize="10"
                  textAnchor="middle"
                  fill="#444"
                >
                  {item.hour}
                </text>
              </g>
            );
          })}
        </svg>

        {/* hover details */}
        <div style={{ textAlign: 'center', fontSize: 13, marginTop: 8, minHeight: 20 }}>
          {hovered != null ? (
            (() => {
              const h = hourlyData.find((d) => d.hour === hovered);
              return h ? (
                <span>
                  <strong>Hour {h.hour}:00 - {h.hour}:59:</strong> {h.consumption.toFixed(3)} kWh{' '}
                  {h.exceeded ? (
                    <span style={{ color: '#c62828', fontWeight: 'bold' }}>[Limit Exceeded]</span>
                  ) : (
                    <span style={{ color: '#2e7d32' }}>[OK]</span>
                  )}
                </span>
              ) : null;
            })()
          ) : (
            <span style={{ color: '#777' }}>Hover over any bar to view details</span>
          )}
        </div>
      </div>

      {/* legend */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: 10 }}>
        <div style={{ fontSize: 12 }}>
          <span style={{ display: 'inline-block', width: 12, height: 12, backgroundColor: '#2e7d32', marginRight: 4, verticalAlign: 'middle' }}></span> Normal
          <span style={{ display: 'inline-block', width: 12, height: 12, backgroundColor: '#c62828', marginLeft: 14, marginRight: 4, verticalAlign: 'middle' }}></span> Exceeded
          <span style={{ display: 'inline-block', width: 16, height: 0, borderTop: '2px dashed #c62828', marginLeft: 14, marginRight: 4, verticalAlign: 'middle' }}></span> Limit
        </div>
        <button
          className="btn-secondary"
          onClick={() => setShowTable(!showTable)}
        >
          {showTable ? 'Hide Table' : 'Show Hourly Table'}
        </button>
      </div>

      {/* table */}
      {showTable && (
        <table style={{ marginTop: 12 }}>
          <thead>
            <tr>
              <th>Hour</th>
              <th>Consumption (kWh)</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            {hourlyData.map((d) => (
              <tr key={d.hour} style={{ backgroundColor: d.exceeded ? '#ffebee' : 'transparent' }}>
                <td>{String(d.hour).padStart(2, '0')}:00</td>
                <td>{d.consumption.toFixed(3)}</td>
                <td>
                  {d.exceeded ? (
                    <span style={{ color: '#c62828', fontWeight: 'bold' }}>EXCEEDED</span>
                  ) : (
                    <span style={{ color: '#2e7d32' }}>OK</span>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
