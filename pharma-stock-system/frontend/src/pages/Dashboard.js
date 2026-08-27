import React, { useEffect, useState } from 'react';
import api from '../api/api';

export default function Dashboard() {
  const [medicines, setMedicines] = useState([]);
  const [batches, setBatches] = useState([]);
  const [expiring, setExpiring] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    (async () => {
      try {
        const [m, b, e, t] = await Promise.all([
          api.get('/medicines'),
          api.get('/batches'),
          api.get('/alerts/expiring-soon?days=30'),
          api.get('/stock'),
        ]);
        setMedicines(m.data);
        setBatches(b.data);
        setExpiring(e.data);
        setTransactions(t.data);
      } catch (err) {
        console.error(err);
      } finally {
        setLoading(false);
      }
    })();
  }, []);

  const totalUnits = batches.reduce((sum, b) => sum + b.quantity, 0);

  return (
    <div>
      <div className="page-header"><h1>Dashboard</h1></div>

      <div className="stat-grid">
        <div className="stat-card">
          <div className="stat-value">{medicines.length}</div>
          <div className="stat-label">Registered Medicines</div>
        </div>
        <div className="stat-card">
          <div className="stat-value">{batches.length}</div>
          <div className="stat-label">Active Batches</div>
        </div>
        <div className="stat-card">
          <div className="stat-value">{totalUnits}</div>
          <div className="stat-label">Total Units In Stock</div>
        </div>
        <div className="stat-card warn">
          <div className="stat-value">{expiring.length}</div>
          <div className="stat-label">Expiring Within 30 Days</div>
        </div>
      </div>

      <div className="card">
        <h3>Recent Stock Movements</h3>
        {loading ? <p>Loading…</p> : (
          <table>
            <thead>
              <tr><th>Type</th><th>Batch</th><th>Qty</th><th>By</th><th>When</th></tr>
            </thead>
            <tbody>
              {transactions.slice(0, 8).map((t) => (
                <tr key={t.id}>
                  <td><span className="badge ok">{t.type}</span></td>
                  <td className="mono">{t.batch?.batchNumber}</td>
                  <td>{t.quantity}</td>
                  <td>{t.performedBy}</td>
                  <td>{new Date(t.timestamp).toLocaleString()}</td>
                </tr>
              ))}
              {transactions.length === 0 && <tr><td colSpan={5}>No movements recorded yet.</td></tr>}
            </tbody>
          </table>
        )}
      </div>

      <div className="card">
        <h3>Batches Expiring Soon</h3>
        <table>
          <thead>
            <tr><th>Batch</th><th>Medicine</th><th>Qty</th><th>Expiry</th></tr>
          </thead>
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
