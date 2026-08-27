import React from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const links = [
  { to: '/', label: 'Dashboard', end: true },
  { to: '/medicines', label: 'Medicines' },
  { to: '/batches', label: 'Batches' },
  { to: '/stock', label: 'Stock Movements' },
  { to: '/suppliers', label: 'Suppliers' },
  { to: '/purchase-orders', label: 'Purchase Orders' },
  { to: '/alerts', label: 'Alerts' },
  { to: '/audit-logs', label: 'Audit Trail' },
];

export default function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          PharmaStock
          <small>{user?.username} · {user?.role}</small>
        </div>
        <nav>
          {links.map((l) => (
            <NavLink key={l.to} to={l.to} end={l.end}>{l.label}</NavLink>
          ))}
          <button
            type="button"
            className="secondary"
            style={{ margin: '10px 20px', width: 'calc(100% - 40px)' }}
            onClick={() => { logout(); navigate('/login'); }}
          >
            Sign out
          </button>
        </nav>
      </aside>
      <main className="main-content">
        <Outlet />
      </main>
    </div>
  );
}
