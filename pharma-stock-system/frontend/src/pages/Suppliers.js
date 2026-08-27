import React, { useEffect, useState } from 'react';
import api from '../api/api';

const empty = { name: '', contactPerson: '', phone: '', email: '', address: '', licenseNumber: '' };

export default function Suppliers() {
  const [suppliers, setSuppliers] = useState([]);
  const [form, setForm] = useState(empty);
  const [error, setError] = useState(null);

  const load = () => api.get('/suppliers').then((r) => setSuppliers(r.data));
  useEffect(() => { load(); }, []);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    try {
      await api.post('/suppliers', form);
      setForm(empty);
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save supplier');
    }
  };

  return (
    <div>
      <div className="page-header"><h1>Suppliers</h1></div>

      <div className="card">
        <h3>Add Supplier</h3>
        {error && <div className="error-banner">{error}</div>}
        <form className="stacked" onSubmit={handleSubmit}>
          <div><label>Name</label><input name="name" value={form.name} onChange={handleChange} required /></div>
          <div><label>Contact Person</label><input name="contactPerson" value={form.contactPerson} onChange={handleChange} /></div>
          <div><label>Phone</label><input name="phone" value={form.phone} onChange={handleChange} /></div>
          <div><label>Email</label><input name="email" type="email" value={form.email} onChange={handleChange} /></div>
          <div><label>Address</label><input name="address" value={form.address} onChange={handleChange} /></div>
          <div><label>License Number</label><input name="licenseNumber" value={form.licenseNumber} onChange={handleChange} /></div>
          <button type="submit">Save Supplier</button>
        </form>
      </div>

      <div className="card">
        <h3>Directory</h3>
        <table>
          <thead>
            <tr><th>Name</th><th>Contact</th><th>Phone</th><th>License</th><th>Status</th></tr>
          </thead>
          <tbody>
            {suppliers.map((s) => (
              <tr key={s.id}>
                <td>{s.name}</td>
                <td>{s.contactPerson}</td>
                <td>{s.phone}</td>
                <td className="mono">{s.licenseNumber}</td>
                <td>{s.active ? <span className="badge ok">Active</span> : <span className="badge danger">Inactive</span>}</td>
              </tr>
            ))}
            {suppliers.length === 0 && <tr><td colSpan={5}>No suppliers yet.</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}
