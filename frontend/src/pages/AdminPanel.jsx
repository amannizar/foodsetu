import { useCallback, useEffect, useState } from 'react';
import { pendingReceivers, publicStats, verifyReceiver } from '../api/adminApi.js';
import { BuildingIcon, CheckIcon, MailIcon, PhoneIcon } from '../components/Icons.jsx';
import { getErrorMessage } from '../utils/format.js';

// Admin: platform totals + verify receiver organisations.
// Verification is the trust gate: unverified receivers cannot claim.
export default function AdminPanel() {
  const [pending, setPending] = useState([]);
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [busyId, setBusyId] = useState(null);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const [pendingData, statsData] = await Promise.all([
        pendingReceivers(),
        publicStats(),
      ]);
      setPending(pendingData);
      setStats(statsData);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  async function handleVerify(receiver) {
    setBusyId(receiver.id);
    setError('');
    try {
      await verifyReceiver(receiver.id);
      setMessage(`${receiver.organisation || receiver.name} is now verified and can claim food.`);
      await load();
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  }

  return (
    <main className="page">
      <div className="page-head">
        <span className="eyebrow">Platform admin</span>
        <h1>Admin panel</h1>
        <p className="muted">Platform impact and the receiver verification queue.</p>
      </div>

      {stats && (
        <div className="stats-row">
          <div className="stat-card">
            <span className="stat-number">{stats.totalServingsRescued}</span>
            <span className="stat-label">servings rescued</span>
          </div>
          <div className="stat-card">
            <span className="stat-number">{stats.totalListings}</span>
            <span className="stat-label">total listings</span>
          </div>
          <div className="stat-card">
            <span className="stat-number">{stats.activeListings}</span>
            <span className="stat-label">available now</span>
          </div>
          <div className="stat-card">
            <span className="stat-number">{stats.totalReceivers}</span>
            <span className="stat-label">receivers</span>
          </div>
        </div>
      )}

      {message && <p className="alert alert-success">{message}</p>}
      {error && <p className="alert alert-error">{error}</p>}
      {loading && <p className="loading-state"><span className="spinner" aria-hidden="true" />Loading admin data…</p>}

      <h2>Receivers awaiting verification</h2>
      {!loading && pending.length === 0 && (
        <div className="empty-state card">
          <span className="empty-icon"><CheckIcon /></span>
          <h2>All caught up</h2>
          <p className="muted">No pending receivers. All organisations are verified.</p>
        </div>
      )}

      <div className="card-grid">
        {pending.map((receiver) => (
          <article key={receiver.id} className="card listing-card">
            <h3 className="listing-title">
              {receiver.organisation || receiver.name}
            </h3>
            <p className="listing-meta">
              <BuildingIcon />
              <span>Contact: {receiver.name}</span>
            </p>
            <p className="listing-meta">
              <MailIcon />
              <span>{receiver.email}</span>
            </p>
            <p className="listing-meta">
              <PhoneIcon />
              <span>
                {receiver.phone}
                {receiver.area ? ` · ${receiver.area}` : ''}
              </span>
            </p>
            <button
              type="button"
              className="btn btn-primary btn-block"
              disabled={busyId === receiver.id}
              onClick={() => handleVerify(receiver)}
            >
              {busyId === receiver.id ? 'Verifying…' : 'Verify organisation'}
            </button>
          </article>
        ))}
      </div>
    </main>
  );
}
