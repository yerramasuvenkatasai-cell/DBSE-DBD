import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Login() {
  const { login, register, error } = useAuth();
  const navigate = useNavigate();
  const [mode, setMode] = useState('login');
  const [form, setForm] = useState({ username: '', password: '', email: '', role: 'INVENTORY_CLERK' });
  const [busy, setBusy] = useState(false);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setBusy(true);
    const ok = mode === 'login'
      ? await login(form.username, form.password)
      : await register(form);
    setBusy(false);
    if (ok) navigate('/');
  };

  return (
    <div className="login-shell">
      <div className="login-card">
        <h1>PharmaStock</h1>
        <div className="subtitle">enterprise inventory &amp; batch control</div>

        {error && <div className="error-banner">{error}</div>}

        <form className="stacked" onSubmit={handleSubmit}>
          <div>
            <label>Username</label>
            <input name="username" value={form.username} onChange={handleChange} required />
          </div>

          {mode === 'register' && (
            <div>
              <label>Email</label>
              <input name="email" type="email" value={form.email} onChange={handleChange} required />
            </div>
          )}

          <div>
            <label>Password</label>
            <input name="password" type="password" value={form.password} onChange={handleChange} required />
          </div>

          {mode === 'register' && (
            <div>
              <label>Role</label>
              <select name="role" value={form.role} onChange={handleChange}>
                <option value="ADMIN">Administrator</option>
                <option value="PHARMACIST">Pharmacist</option>
                <option value="INVENTORY_CLERK">Inventory Clerk</option>
                <option value="PROCUREMENT_OFFICER">Procurement Officer</option>
                <option value="AUDITOR">Auditor</option>
              </select>
            </div>
          )}

          <button type="submit" disabled={busy}>
            {busy ? 'Please wait…' : mode === 'login' ? 'Sign in' : 'Create account'}
          </button>
        </form>

        <p style={{ marginTop: 16, fontSize: '0.82rem' }}>
          {mode === 'login' ? (
            <>No account?{' '}
              <button type="button" className="secondary" style={{ padding: '2px 8px' }} onClick={() => setMode('register')}>
                Register
              </button>
            </>
          ) : (
            <>Already have an account?{' '}
              <button type="button" className="secondary" style={{ padding: '2px 8px' }} onClick={() => setMode('login')}>
                Sign in
              </button>
            </>
          )}
        </p>
      </div>
    </div>
  );
}
