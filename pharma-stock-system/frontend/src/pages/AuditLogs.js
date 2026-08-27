import React, { useEffect, useState } from 'react';
import api from '../api/api';

export default function AuditLogs() {
  const [logs, setLogs] = useState([]);

  useEffect(() => {
    api.get('/audit-logs').then((r) => setLogs(r.data.reverse()));
  }, []);

  return (
    <div>
      <div className="page-header"><h1>Audit Trail</h1></div>
      <div className="card">
        <table>
          <thead><tr><th>Action</th><th>By</th><th>Details</th><th>When</th></tr></thead>
          <tbody>
            {logs.map((l) => (
              <tr key={l.id}>
                <td><span className="badge ok">{l.action}</span></td>
                <td>{l.performedBy}</td>
                <td>{l.details}</td>
                <td>{new Date(l.timestamp).toLocaleString()}</td>
              </tr>
            ))}
            {logs.length === 0 && <tr><td colSpan={4}>No audit entries yet.</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}
