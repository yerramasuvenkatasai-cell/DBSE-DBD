import React, { useEffect, useState } from 'react';
import api from '../api/api';

export default function Alerts() {
  const [expired, setExpired] = useState([]);
  const [expiring, setExpiring] = useState([]);

  useEffect(() => {
    api.get('/alerts/expired').then((r) => setExpired(r.data));
    api.get('/alerts/expiring-soon?days=30').then((r) => setExpiring(r.data));
  }, []);

  return (
    <div>
      <div className="page-header"><h1>Alerts</h1></div>

      <div className="card">
        <h3>Expired Batches</h3>
        <table>
          <thead><tr><th>Batch #</th><th>Medicine</th><th>Qty</th><th>Expired On</th></tr></thead>
          <tbody>
            {expired.map((b) => (
              <tr key={b.id}>
                <td className="mono">{b.batchNumber}</td>
                <td>{b.medicine?.name}</td>
                <td>{b.quantity}</td>
                <td><span className="badge danger">{b.expiryDate}</span></td>
              </tr>
            ))}
            {expired.length === 0 && <tr><td colSpan={4}>No expired stock. 👍</td></tr>}
          </tbody>
        </table>
      </div>

      <div className="card">
        <h3>Expiring Within 30 Days</h3>
        <table>
          <thead><tr><th>Batch #</th><th>Medicine</th><th>Qty</th><th>Expiry</th></tr></thead>
          <tbody>
            {expiring.map((b) => (
              <tr key={b.id}>
                <td className="mono">{b.batchNumber}</td>
                <td>{b.medicine?.name}</td>
                <td>{b.quantity}</td>
                <td><span className="badge warn">{b.expiryDate}</span></td>
              </tr>
            ))}
            {expiring.length === 0 && <tr><td colSpan={4}>Nothing expiring soon.</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}
