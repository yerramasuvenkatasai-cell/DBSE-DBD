import React, { useEffect, useState } from 'react';
import api from '../api/api';

const empty = { batchId: '', type: 'STOCK_IN', quantity: '', fromWarehouse: '', toWarehouse: '', remarks: '' };

export default function Stock() {
  const [transactions, setTransactions] = useState([]);
  const [batches, setBatches] = useState([]);
  const [form, setForm] = useState(empty);
  const [error, setError] = useState(null);

  const loadAll = () => {
    api.get('/stock').then((r) => setTransactions(r.data));
    api.get('/batches').then((r) => setBatches(r.data));
  };

  useEffect(() => { loadAll(); }, []);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    try {
      await api.post('/stock/movement', { ...form, batchId: Number(form.batchId), quantity: Number(form.quantity) });
      setForm(empty);
      loadAll();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to record movement');
    }
  };

  return (
    <div>
      <div className="page-header"><h1>Stock Movements</h1></div>

      <div className="card">
        <h3>Record Movement</h3>
        {error && <div className="error-banner">{error}</div>}
        <form className="stacked" onSubmit={handleSubmit}>
          <div>
            <label>Batch</label>
            <select name="batchId" value={form.batchId} onChange={handleChange} required>
              <option value="">Select…</option>
              {batches.map((b) => (
                <option key={b.id} value={b.id}>
                  {b.batchNumber} — {b.medicine?.name} (qty {b.quantity})
                </option>
              ))}
            </select>
          </div>
          <div>
            <label>Type</label>
            <select name="type" value={form.type} onChange={handleChange}>
              <option value="STOCK_IN">Stock In</option>
              <option value="STOCK_OUT">Stock Out</option>
              <option value="TRANSFER">Transfer</option>
              <option value="RETURN">Return</option>
              <option value="DISPOSAL">Disposal</option>
              <option value="ADJUSTMENT">Adjustment</option>
            </select>
          </div>
          <div><label>Quantity</label><input type="number" name="quantity" value={form.quantity} onChange={handleChange} required /></div>
          {form.type === 'TRANSFER' && (
            <>
              <div><label>From Warehouse</label><input name="fromWarehouse" value={form.fromWarehouse} onChange={handleChange} /></div>
              <div><label>To Warehouse</label><input name="toWarehouse" value={form.toWarehouse} onChange={handleChange} /></div>
            </>
          )}
          <div><label>Remarks</label><textarea name="remarks" value={form.remarks} onChange={handleChange} rows={2} /></div>
          <button type="submit">Record Movement</button>
        </form>
      </div>

      <div className="card">
        <h3>Transaction Log</h3>
        <table>
          <thead>
            <tr><th>Type</th><th>Batch</th><th>Qty</th><th>By</th><th>Remarks</th><th>When</th></tr>
          </thead>
          <tbody>
            {transactions.map((t) => (
              <tr key={t.id}>
                <td><span className="badge ok">{t.type}</span></td>
                <td className="mono">{t.batch?.batchNumber}</td>
                <td>{t.quantity}</td>
                <td>{t.performedBy}</td>
                <td>{t.remarks}</td>
                <td>{new Date(t.timestamp).toLocaleString()}</td>
              </tr>
            ))}
            {transactions.length === 0 && <tr><td colSpan={6}>No transactions yet.</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}
