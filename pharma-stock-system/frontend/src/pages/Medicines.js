import React, { useEffect, useState } from 'react';
import api from '../api/api';

const empty = { name: '', genericName: '', manufacturer: '', dosageForm: '', strength: '', category: '', reorderLevel: 50 };

export default function Medicines() {
  const [medicines, setMedicines] = useState([]);
  const [form, setForm] = useState(empty);
  const [error, setError] = useState(null);

  const load = () => api.get('/medicines').then((r) => setMedicines(r.data));

  useEffect(() => { load(); }, []);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    try {
      await api.post('/medicines', { ...form, reorderLevel: Number(form.reorderLevel) });
      setForm(empty);
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save medicine');
    }
  };

  return (
    <div>
      <div className="page-header"><h1>Medicines</h1></div>

      <div className="card">
        <h3>Register Medicine</h3>
        {error && <div className="error-banner">{error}</div>}
        <form className="stacked" onSubmit={handleSubmit}>
          <div><label>Name</label><input name="name" value={form.name} onChange={handleChange} required /></div>
          <div><label>Generic Name</label><input name="genericName" value={form.genericName} onChange={handleChange} /></div>
          <div><label>Manufacturer</label><input name="manufacturer" value={form.manufacturer} onChange={handleChange} /></div>
          <div><label>Dosage Form</label><input name="dosageForm" value={form.dosageForm} onChange={handleChange} placeholder="Tablet / Syrup / Injection" /></div>
          <div><label>Strength</label><input name="strength" value={form.strength} onChange={handleChange} placeholder="e.g. 500mg" /></div>
          <div><label>Category</label><input name="category" value={form.category} onChange={handleChange} required /></div>
          <div><label>Reorder Level</label><input name="reorderLevel" type="number" value={form.reorderLevel} onChange={handleChange} required /></div>
          <button type="submit">Save Medicine</button>
        </form>
      </div>

      <div className="card">
        <h3>Catalog</h3>
        <table>
          <thead>
            <tr><th>Name</th><th>Category</th><th>Form</th><th>Strength</th><th>Reorder Level</th></tr>
          </thead>
          <tbody>
            {medicines.map((m) => (
              <tr key={m.id}>
                <td>{m.name}</td>
                <td>{m.category}</td>
                <td>{m.dosageForm}</td>
                <td>{m.strength}</td>
                <td>{m.reorderLevel}</td>
              </tr>
            ))}
            {medicines.length === 0 && <tr><td colSpan={5}>No medicines registered yet.</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}
