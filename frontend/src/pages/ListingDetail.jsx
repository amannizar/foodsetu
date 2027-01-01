import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { claimListing } from '../api/claimApi.js';
import { getListing } from '../api/listingApi.js';
import CountdownTimer from '../components/CountdownTimer.jsx';
import { ServingsIcon, ShieldIcon } from '../components/Icons.jsx';
import StatusBadge from '../components/StatusBadge.jsx';
import { foodTypeLabel } from '../constants.js';
import { useAuth } from '../context/AuthContext.jsx';
import { formatDateTime, getErrorMessage } from '../utils/format.js';

// Full listing detail + the Claim button.
// The button explains itself for every user state: logged out, donor,
// unverified receiver, verified receiver.
export default function ListingDetail() {
  const { id } = useParams();
  const { user } = useAuth();
  const navigate = useNavigate();
  const [listing, setListing] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [claiming, setClaiming] = useState(false);
  const [claimError, setClaimError] = useState('');

  useEffect(() => {
    getListing(id)
      .then(setListing)
      .catch((err) => setError(getErrorMessage(err)))
      .finally(() => setLoading(false));
  }, [id]);

  async function handleClaim() {
    setClaimError('');
    setClaiming(true);
    try {
      const claim = await claimListing(listing.id);
      // Remember the code on this device so My Claims can show it again.
      // (The server stores only a hash and can never re-show it.)
      const saved = JSON.parse(localStorage.getItem('foodsetu_codes') || '{}');
      saved[claim.id] = claim.pickupCode;
      localStorage.setItem('foodsetu_codes', JSON.stringify(saved));
      navigate('/claim-success', { state: { claim } });
    } catch (err) {
      // Includes the 409 case: another NGO claimed it a moment earlier.
      setClaimError(getErrorMessage(err));
      // Refresh so the status badge shows the truth.
      getListing(id).then(setListing).catch(() => {});
    } finally {
      setClaiming(false);
    }
  }

  if (loading) {
    return (
      <main className="page">
        <p className="loading-state"><span className="spinner" aria-hidden="true" />Loading listing… (server may be waking up)</p>
      </main>
    );
  }
  if (error || !listing) {
    return (
      <main className="page">
        <p className="alert alert-error">{error || 'Listing not found.'}</p>
        <Link to="/browse">Back to browse</Link>
      </main>
    );
  }

  const isAvailable = listing.status === 'AVAILABLE';

  return (
    <main className="page">
      <Link to="/browse" className="back-link">← Back to browse</Link>

      <div className="detail-layout">
      <article className="card detail-card">
        <div className="card-top">
          <span className={`food-badge food-${listing.foodType.toLowerCase()}`}>
            <span className="food-dot" aria-hidden="true" />
            {foodTypeLabel(listing.foodType)}
          </span>
          <StatusBadge status={listing.status} />
          <CountdownTimer expiresAt={listing.expiresAt} />
        </div>

        <h1>{listing.foodName}</h1>
        <p className="detail-servings"><ServingsIcon />{listing.servings} servings</p>

        <dl className="detail-list">
          <div>
            <dt>Donor</dt>
            <dd>{listing.donorOrganisation || listing.donorName}</dd>
          </div>
          <div>
            <dt>Pickup area</dt>
            <dd>{listing.pickupArea}</dd>
          </div>
          <div>
            <dt>Pickup address</dt>
            <dd>{listing.pickupAddress}</dd>
          </div>
          <div>
            <dt>Prepared at</dt>
            <dd>{formatDateTime(listing.preparedAt)}</dd>
          </div>
          <div>
            <dt>Safe until</dt>
            <dd>{formatDateTime(listing.expiresAt)}</dd>
          </div>
          {listing.note && (
            <div>
              <dt>Note from donor</dt>
              <dd>{listing.note}</dd>
            </div>
          )}
        </dl>

        <p className="muted">
          The donor&apos;s phone number is shared after you claim, so donors
          are not spammed by browsers.
        </p>
      </article>

      <aside className="card claim-panel" aria-label="Claim this food">
        <span className="eyebrow">Collect this food</span>
        <h2>Claim panel</h2>
        <p className="muted">
          <ShieldIcon /> First verified NGO to claim wins — the backend
          guarantees a listing is claimed exactly once.
        </p>

        {claimError && <p className="alert alert-error">{claimError}</p>}

        {!isAvailable && (
          <p className="alert alert-info">
            This listing is {listing.status.replace('_', ' ').toLowerCase()} and
            cannot be claimed.
          </p>
        )}

        {isAvailable && !user && (
          <p className="alert alert-info">
            <Link to="/login">Login</Link> as a verified NGO to claim this food.
          </p>
        )}

        {isAvailable && user?.role === 'DONOR' && (
          <p className="alert alert-info">
            You are logged in as a donor. Only receiver (NGO) accounts can
            claim food.
          </p>
        )}

        {isAvailable && user?.role === 'RECEIVER' && !user.verified && (
          <p className="alert alert-info">
            Your organisation is awaiting admin verification. Claiming unlocks
            once an admin approves your account.
          </p>
        )}

        {isAvailable && user?.role === 'RECEIVER' && user.verified && (
          <button
            type="button"
            className="btn btn-primary btn-large btn-block"
            disabled={claiming}
            onClick={handleClaim}
          >
            {claiming ? 'Claiming…' : 'Claim this food'}
          </button>
        )}
      </aside>
      </div>
    </main>
  );
}
