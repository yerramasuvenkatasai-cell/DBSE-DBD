import React, { useEffect, useState } from 'react';
import api from '../api/api';

const empty = {
  batchNumber: '', medicineId: '', supplierId: '', warehouseId: '',
  manufactureDate: '', expiryDate: '', quantity: '', unitPrice: '',
};

function expiryBadge(expiryDate) {
  const days = (new Date(expiryDate) - new Date()) / (1000 * 60 * 60 * 24);
  if (days < 0) return <span className="badge danger">Expired</span>;
  if (days <= 30) return <span className="badge warn">{Math.ceil(days)}d left</span>;
  return <span className="badge ok">OK</span>;
}

export default function Batches() {
  const [batches, setBatches] = useState([]);
  const [medicines, setMedicines] = useState([]);
  const [suppliers, setSuppliers] = useState([]);
  const [warehouses, setWarehouses] = useState([]);
  const [form, setForm] = useState(empty);
  const [error, setError] = useState(null);

  const loadAll = () => {
    api.get('/batches').then((r) => setBatches(r.data));
    api.get('/medicines').then((r) => setMedicines(r.data));
    api.get('/suppliers').then((r) => setSuppliers(r.data));
    api.get('/warehouses').then((r) => setWarehouses(r.data));
  };

  useEffect(() => { loadAll(); }, []);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    try {
      await api.post('/batches', {
        ...form,
        medicineId: Number(form.medicineId),
        supplierId: form.supplierId ? Number(form.supplierId) : null,
        warehouseId: Number(form.warehouseId),
        quantity: Number(form.quantity),
        unitPrice: Number(form.unitPrice),
      });
      setForm(empty);
      loadAll();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to register batch');
    }
  };

  return (
    <div>
      <div className="page-header"><h1>Batches</h1></div>

      <div className="card">
        <h3>Register Batch</h3>
        {error && <div className="error-banner">{error}</div>}
        <form className="stacked" onSubmit={handleSubmit}>
          <div><label>Batch Number</label><input name="batchNumber" value={form.batchNumber} onChange={handleChange} required /></div>
          <div>
            <label>Medicine</label>
            <select name="medicineId" value={form.medicineId} onChange={handleChange} required>
              <option value="">Select…</option>
              {medicines.map((m) => <option key={m.id} value={m.id}>{m.name}</option>)}
            </select>
          </div>
          <div>
            <label>Supplier (optional)</label>
            <select name="supplierId" value={form.supplierId} onChange={handleChange}>
              <option value="">None</option>
              {suppliers.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
            </select>
          </div>
          <div>
            <label>Warehouse</label>
            <select name="warehouseId" value={form.warehouseId} onChange={handleChange} required>
              <option value="">Select…</option>
              {warehouses.map((w) => <option key={w.id} value={w.id}>{w.name}</option>)}
            </select>
          </div>
          <div><label>Manufacture Date</label><input type="date" name="manufactureDate" value={form.manufactureDate} onChange={handleChange} required /></div>
          <div><label>Expiry Date</label><input type="date" name="expiryDate" value={form.expiryDate} onChange={handleChange} required /></div>
          <div><label>Quantity</label><input type="number" name="quantity" value={form.quantity} onChange={handleChange} required /></div>
          <div><label>Unit Price</label><input type="number" step="0.01" name="unitPrice" value={form.unitPrice} onChange={handleChange} required /></div>
          <button type="submit">Register Batch</button>
        </form>
      </div>

      <div className="card">
        <h3>All Batches</h3>
        <table>
          <thead>
            <tr><th>Batch #</th><th>Medicine</th><th>Warehouse</th><th>Qty</th><th>Expiry</th><th>Status</th></tr>
          </thead>
          <tbody>
            {batches.map((b) => (
              <tr key={b.id}>
                <td className="mono">{b.batchNumber}</td>
                <td>{b.medicine?.name}</td>
                <td>{b.warehouse?.name}</td>
                <td>{b.quantity}</td>
                <td>{b.expiryDate}</td>
                <td>{expiryBadge(b.expiryDate)}</td>
              </tr>
            ))}
            {batches.length === 0 && <tr><td colSpan={6}>No batches registered yet.</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}
