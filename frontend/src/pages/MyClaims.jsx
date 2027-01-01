import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { myStats } from '../api/adminApi.js';
import { cancelClaim, myClaims } from '../api/claimApi.js';
import CountdownTimer from '../components/CountdownTimer.jsx';
import { BowlIcon, BuildingIcon, ClockIcon, PhoneIcon, PinIcon, ServingsIcon } from '../components/Icons.jsx';
import StatusBadge from '../components/StatusBadge.jsx';
import { foodTypeLabel } from '../constants.js';
import { formatDateTime, getErrorMessage } from '../utils/format.js';

// Receiver dashboard: own claims with donor contact, the pickup code
// (remembered on this device at claim time), and cancel for active claims.
export default function MyClaims() {
  const [claims, setClaims] = useState([]);
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [busyId, setBusyId] = useState(null);

  const savedCodes = (() => {
    try {
      return JSON.parse(localStorage.getItem('foodsetu_codes') || '{}');
    } catch {
      return {};
    }
  })();

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const [claimData, statsData] = await Promise.all([myClaims(), myStats()]);
      setClaims(claimData);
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

  async function handleCancel(claim) {
    if (!window.confirm(
      `Release your claim on "${claim.foodName}"? It will go back to other organisations.`
    )) {
      return;
    }
    setBusyId(claim.id);
    setError('');
    try {
      await cancelClaim(claim.id);
      setMessage(`Claim on "${claim.foodName}" released.`);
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
        <span className="eyebrow">Receiver dashboard</span>
        <h1>My claims</h1>
        <p className="muted">Food you have claimed, donor contact, and your pickup codes.</p>
      </div>

      {stats && !stats.verified && (
        <p className="alert alert-info">
          Your organisation is awaiting admin verification. You can browse
          food now; claiming unlocks after approval.
        </p>
      )}

      {stats && (
        <div className="stats-row">
          <div className="stat-card">
            <span className="stat-number">{stats.totalClaims}</span>
            <span className="stat-label">claims made</span>
          </div>
          <div className="stat-card">
            <span className="stat-number">{stats.totalServingsReceived}</span>
            <span className="stat-label">servings received</span>
          </div>
        </div>
      )}

      {message && <p className="alert alert-success">{message}</p>}
      {error && <p className="alert alert-error">{error}</p>}
      {loading && <p className="loading-state"><span className="spinner" aria-hidden="true" />Loading your claims…</p>}

      {!loading && claims.length === 0 && (
        <div className="empty-state card">
          <span className="empty-icon"><BowlIcon /></span>
          <h2>No claims yet</h2>
          <p className="muted">Browse available surplus and claim what you can collect.</p>
          <Link to="/browse" className="btn btn-primary">Browse food</Link>
        </div>
      )}

      <div className="card-grid">
        {claims.map((claim) => (
          <article key={claim.id} className="card listing-card">
            <div className="card-top">
              <span className={`food-badge food-${claim.foodType.toLowerCase()}`}>
                <span className="food-dot" aria-hidden="true" />
                {foodTypeLabel(claim.foodType)}
              </span>
              <StatusBadge status={claim.status} />
              {claim.status === 'ACTIVE' && (
                <CountdownTimer expiresAt={claim.expiresAt} />
              )}
            </div>

            <h3 className="listing-title">{claim.foodName}</h3>
            <p className="listing-meta">
              <ServingsIcon />
              <span><strong>{claim.servings}</strong> servings</span>
              <PinIcon />
              <span>{claim.pickupArea}</span>
            </p>
            <p className="listing-meta">
              <BuildingIcon />
              <span>From {claim.donorOrganisation || claim.donorName}</span>
            </p>
            <p className="listing-meta">
              <PhoneIcon />
              <a href={`tel:${claim.donorPhone}`}>{claim.donorPhone}</a>
            </p>
            <p className="listing-meta muted">
              <PinIcon />
              <span>{claim.pickupAddress}</span>
            </p>
            <p className="listing-meta muted">
              <ClockIcon />
              <span>
                Claimed {formatDateTime(claim.claimedAt)} · Collect before{' '}
                {formatDateTime(claim.expiresAt)}
              </span>
            </p>

            {claim.status === 'ACTIVE' && (
              <>
                {savedCodes[claim.id] ? (
                  <p className="claim-code">
                    Pickup code: <strong>{savedCodes[claim.id]}</strong>
                  </p>
                ) : (
                  <p className="muted">
                    Pickup code was shown when you claimed (saved on that
                    device only).
                  </p>
                )}
                <button
                  type="button"
                  className="btn btn-outline btn-block"
                  disabled={busyId === claim.id}
                  onClick={() => handleCancel(claim)}
                >
                  Cancel claim
                </button>
              </>
            )}
          </article>
        ))}
      </div>
    </main>
  );
}
