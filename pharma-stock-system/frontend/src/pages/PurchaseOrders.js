import React, { useEffect, useState } from 'react';
import api from '../api/api';

const emptyPO = { supplierId: '', expectedDeliveryDate: '', items: [{ medicineId: '', quantity: '', unitPrice: '' }] };
const emptyReceive = { poItemId: '', receivedQuantity: '', batchNumber: '', manufactureDate: '', expiryDate: '', warehouseId: '' };

export default function PurchaseOrders() {
  const [pos, setPos] = useState([]);
  const [suppliers, setSuppliers] = useState([]);
  const [medicines, setMedicines] = useState([]);
  const [warehouses, setWarehouses] = useState([]);
  const [form, setForm] = useState(emptyPO);
  const [receiveForm, setReceiveForm] = useState(emptyReceive);
  const [error, setError] = useState(null);

  const loadAll = () => {
    api.get('/purchase-orders').then((r) => setPos(r.data));
    api.get('/suppliers').then((r) => setSuppliers(r.data));
    api.get('/medicines').then((r) => setMedicines(r.data));
    api.get('/warehouses').then((r) => setWarehouses(r.data));
  };
  useEffect(() => { loadAll(); }, []);

  const updateItem = (idx, field, value) => {
    const items = [...form.items];
    items[idx][field] = value;
    setForm({ ...form, items });
  };

  const addItemRow = () => setForm({ ...form, items: [...form.items, { medicineId: '', quantity: '', unitPrice: '' }] });

  const submitPO = async (e) => {
    e.preventDefault();
    setError(null);
    try {
      await api.post('/purchase-orders', {
        ...form,
        supplierId: Number(form.supplierId),
        items: form.items.map((i) => ({
          medicineId: Number(i.medicineId), quantity: Number(i.quantity), unitPrice: Number(i.unitPrice),
        })),
      });
      setForm(emptyPO);
      loadAll();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create purchase order');
    }
  };

  const submitReceive = async (e) => {
    e.preventDefault();
    setError(null);
    try {
      await api.post('/purchase-orders/receive', {
        ...receiveForm,
        poItemId: Number(receiveForm.poItemId),
        receivedQuantity: Number(receiveForm.receivedQuantity),
        warehouseId: Number(receiveForm.warehouseId),
      });
      setReceiveForm(emptyReceive);
      loadAll();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to receive goods');
    }
  };

  const allItems = pos.flatMap((po) => po.items.map((it) => ({ ...it, poNumber: po.poNumber })));

  return (
    <div>
      <div className="page-header"><h1>Purchase Orders</h1></div>
      {error && <div className="error-banner">{error}</div>}

      <div className="card">
        <h3>Create Purchase Order</h3>
        <form className="stacked" onSubmit={submitPO}>
          <div>
            <label>Supplier</label>
            <select value={form.supplierId} onChange={(e) => setForm({ ...form, supplierId: e.target.value })} required>
              <option value="">Select…</option>
              {suppliers.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
            </select>
          </div>
          <div>
            <label>Expected Delivery</label>
            <input type="date" value={form.expectedDeliveryDate} onChange={(e) => setForm({ ...form, expectedDeliveryDate: e.target.value })} />
          </div>

          {form.items.map((item, idx) => (
            <div key={idx} style={{ display: 'flex', gap: 8 }}>
              <select value={item.medicineId} onChange={(e) => updateItem(idx, 'medicineId', e.target.value)} required>
                <option value="">Medicine…</option>
                {medicines.map((m) => <option key={m.id} value={m.id}>{m.name}</option>)}
              </select>
              <input type="number" placeholder="Qty" value={item.quantity} onChange={(e) => updateItem(idx, 'quantity', e.target.value)} required style={{ width: 90 }} />
              <input type="number" step="0.01" placeholder="Unit Price" value={item.unitPrice} onChange={(e) => updateItem(idx, 'unitPrice', e.target.value)} required style={{ width: 110 }} />
            </div>
          ))}
          <button type="button" className="secondary" onClick={addItemRow}>+ Add line item</button>
          <button type="submit">Create PO</button>
        </form>
      </div>

      <div className="card">
        <h3>Receive Goods Against PO</h3>
        <form className="stacked" onSubmit={submitReceive}>
          <div>
            <label>PO Line Item</label>
            <select value={receiveForm.poItemId} onChange={(e) => setReceiveForm({ ...receiveForm, poItemId: e.target.value })} required>
              <option value="">Select…</option>
              {allItems.map((it) => (
                <option key={it.id} value={it.id}>
                  {it.poNumber} — {it.medicine?.name} (ordered {it.orderedQuantity}, received {it.receivedQuantity})
                </option>
              ))}
            </select>
          </div>
          <div><label>Received Quantity</label><input type="number" value={receiveForm.receivedQuantity} onChange={(e) => setReceiveForm({ ...receiveForm, receivedQuantity: e.target.value })} required /></div>
          <div><label>New Batch Number</label><input value={receiveForm.batchNumber} onChange={(e) => setReceiveForm({ ...receiveForm, batchNumber: e.target.value })} required /></div>
          <div><label>Manufacture Date</label><input type="date" value={receiveForm.manufactureDate} onChange={(e) => setReceiveForm({ ...receiveForm, manufactureDate: e.target.value })} required /></div>
          <div><label>Expiry Date</label><input type="date" value={receiveForm.expiryDate} onChange={(e) => setReceiveForm({ ...receiveForm, expiryDate: e.target.value })} required /></div>
          <div>
            <label>Warehouse</label>
            <select value={receiveForm.warehouseId} onChange={(e) => setReceiveForm({ ...receiveForm, warehouseId: e.target.value })} required>
              <option value="">Select…</option>
              {warehouses.map((w) => <option key={w.id} value={w.id}>{w.name}</option>)}
            </select>
          </div>
          <button type="submit">Receive &amp; Create Batch</button>
        </form>
      </div>

      <div className="card">
        <h3>All Purchase Orders</h3>
        <table>
          <thead>
            <tr><th>PO #</th><th>Supplier</th><th>Status</th><th>Order Date</th><th>Items</th></tr>
          </thead>
          <tbody>
            {pos.map((po) => (
              <tr key={po.id}>
                <td className="mono">{po.poNumber}</td>
                <td>{po.supplier?.name}</td>
                <td><span className="badge ok">{po.status}</span></td>
                <td>{po.orderDate}</td>
                <td>{po.items.length}</td>
              </tr>
            ))}
            {pos.length === 0 && <tr><td colSpan={5}>No purchase orders yet.</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}
