import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { login } from '../api/authApi.js';
import { useAuth } from '../context/AuthContext.jsx';
import { getErrorMessage } from '../utils/format.js';

// Demo accounts created by the backend seed data (password: demo123).
const DEMO_ACCOUNTS = [
  { label: 'Donor demo', email: 'donor@demo.com', hint: 'Post & manage surplus' },
  { label: 'NGO demo', email: 'ngo@demo.com', hint: 'Browse & claim food' },
  { label: 'Admin demo', email: 'admin@demo.com', hint: 'Verify organisations' },
];

export default function Login() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const { loginWith } = useAuth();
  const navigate = useNavigate();

  async function doLogin(loginEmail, loginPassword) {
    setError('');
    setSubmitting(true);
    try {
      const auth = await login(loginEmail, loginPassword);
      loginWith(auth);
      // Land each role on its most useful page.
      if (auth.role === 'DONOR') navigate('/my-listings');
      else if (auth.role === 'RECEIVER') navigate('/browse');
      else navigate('/admin');
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  }

  function handleSubmit(event) {
    event.preventDefault();
    doLogin(email.trim(), password);
  }

  return (
    <main className="page page-narrow">
      <form className="form card form-card" onSubmit={handleSubmit}>
        <div className="form-head">
          <span className="eyebrow">Welcome back</span>
          <h1>Login</h1>
          <p>Donors, NGOs and admins sign in here.</p>
        </div>
        <label>
          Email
          <input
            type="email"
            required
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="you@example.com"
          />
        </label>
        <label>
          Password
          <input
            type="password"
            required
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            placeholder="Your password"
          />
        </label>
        {error && <p className="alert alert-error">{error}</p>}
        <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
          {submitting ? 'Logging in…' : 'Login'}
        </button>
        <p className="muted center">
          New here? <Link to="/register">Create an account</Link>
        </p>
      </form>

      <section className="card demo-box">
        <h2>Try the demo</h2>
        <p className="muted">
          One click, no sign-up. Password for all demo accounts: <code>demo123</code>
        </p>
        <div className="demo-buttons">
          {DEMO_ACCOUNTS.map((account) => (
            <button
              key={account.email}
              type="button"
              className="demo-chip"
              disabled={submitting}
              onClick={() => doLogin(account.email, 'demo123')}
            >
              <strong>{account.label}</strong>
              <span>{account.hint}</span>
              <span>{account.email}</span>
            </button>
          ))}
        </div>
      </section>
    </main>
  );
}
