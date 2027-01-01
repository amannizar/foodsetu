import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { myStats } from '../api/adminApi.js';
import { verifyPickup } from '../api/claimApi.js';
import { cancelListing, myListings } from '../api/listingApi.js';
import { BowlIcon } from '../components/Icons.jsx';
import ListingCard from '../components/ListingCard.jsx';
import { getErrorMessage } from '../utils/format.js';

// Donor dashboard: impact totals, own listings, cancel button for
// AVAILABLE listings, and pickup-code entry for CLAIMED ones.
export default function MyListings() {
  const [listings, setListings] = useState([]);
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [codes, setCodes] = useState({}); // claimId -> typed code
  const [busyId, setBusyId] = useState(null);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const [listingData, statsData] = await Promise.all([myListings(), myStats()]);
      setListings(listingData);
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

  async function handleCancel(listing) {
    if (!window.confirm(`Cancel "${listing.foodName}"? NGOs will no longer see it.`)) {
      return;
    }
    setBusyId(listing.id);
    setError('');
    try {
      await cancelListing(listing.id);
      setMessage(`"${listing.foodName}" cancelled.`);
      await load();
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  }

  async function handleVerify(listing) {
    const code = (codes[listing.activeClaimId] || '').trim();
    if (!/^\d{6}$/.test(code)) {
      setError('Enter the 6-digit pickup code the NGO shows you.');
      return;
    }
    setBusyId(listing.id);
    setError('');
    try {
      await verifyPickup(listing.activeClaimId, code);
      setMessage(`Pickup confirmed for "${listing.foodName}". Thank you for donating!`);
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
        <span className="eyebrow">Donor dashboard</span>
        <h1>My listings</h1>
        <p className="muted">Your surplus posts, their status, and pickup verification.</p>
      </div>

      {stats && (
        <div className="stats-row">
          <div className="stat-card">
            <span className="stat-number">{stats.totalListingsPosted}</span>
            <span className="stat-label">listings posted</span>
          </div>
          <div className="stat-card">
            <span className="stat-number">{stats.totalServingsDonated}</span>
            <span className="stat-label">servings donated</span>
          </div>
        </div>
      )}

      {message && <p className="alert alert-success">{message}</p>}
      {error && <p className="alert alert-error">{error}</p>}
      {loading && <p className="loading-state"><span className="spinner" aria-hidden="true" />Loading your listings…</p>}

      {!loading && listings.length === 0 && (
        <div className="empty-state card">
          <span className="empty-icon"><BowlIcon /></span>
          <h2>No listings yet</h2>
          <p className="muted">Post your first surplus and nearby NGOs will see it.</p>
          <Link to="/create" className="btn btn-primary">Post surplus food</Link>
        </div>
      )}

      <div className="card-grid">
        {listings.map((listing) => (
          <ListingCard key={listing.id} listing={listing} showStatus>
            {listing.status === 'AVAILABLE' && (
              <button
                type="button"
                className="btn btn-outline btn-block"
                disabled={busyId === listing.id}
                onClick={() => handleCancel(listing)}
              >
                Cancel listing
              </button>
            )}

            {listing.status === 'CLAIMED' && listing.activeClaimId && (
              <div className="verify-box">
                <p className="muted">
                  Claimed by {listing.claimedByOrganisation}. Enter their
                  pickup code at handover:
                </p>
                <div className="verify-row">
                  <input
                    inputMode="numeric"
                    maxLength={6}
                    placeholder="6-digit code"
                    value={codes[listing.activeClaimId] || ''}
                    onChange={(e) =>
                      setCodes({ ...codes, [listing.activeClaimId]: e.target.value })
                    }
                  />
                  <button
                    type="button"
                    className="btn btn-primary"
                    disabled={busyId === listing.id}
                    onClick={() => handleVerify(listing)}
                  >
                    Verify pickup
                  </button>
                </div>
              </div>
            )}
          </ListingCard>
        ))}
      </div>
    </main>
  );
}
