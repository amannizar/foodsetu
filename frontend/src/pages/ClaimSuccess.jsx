import { Link, Navigate, useLocation } from 'react-router-dom';
import { CheckIcon } from '../components/Icons.jsx';
import { formatDateTime } from '../utils/format.js';

// Shown right after a successful claim. The pickup code appears here
// (and is remembered on this device for My Claims) - the server only
// stores its hash, so this is the one time it is issued.
export default function ClaimSuccess() {
  const location = useLocation();
  const claim = location.state?.claim;

  if (!claim) {
    return <Navigate to="/browse" replace />;
  }

  return (
    <main className="page page-narrow">
      <article className="card success-card">
        <span className="success-icon"><CheckIcon /></span>
        <h1>Claim successful</h1>
        <p>
          You claimed <strong>{claim.foodName}</strong> ({claim.servings}{' '}
          servings) from {claim.donorOrganisation || claim.donorName}.
        </p>

        <p className="muted">Show this pickup code to the donor:</p>
        <p className="pickup-code">{claim.pickupCode}</p>

        <dl className="detail-list">
          <div>
            <dt>Pickup address</dt>
            <dd>{claim.pickupAddress}</dd>
          </div>
          <div>
            <dt>Donor phone</dt>
            <dd>
              <a href={`tel:${claim.donorPhone}`}>{claim.donorPhone}</a>
            </dd>
          </div>
          <div>
            <dt>Collect before</dt>
            <dd>{formatDateTime(claim.expiresAt)}</dd>
          </div>
        </dl>

        <p className="muted">
          Please collect on time — if you cannot make it, cancel the claim
          from My Claims so another organisation can take the food.
        </p>

        <div className="hero-actions">
          <Link to="/my-claims" className="btn btn-primary btn-large">Go to My Claims</Link>
          <Link to="/browse" className="btn btn-outline btn-large">Browse more food</Link>
        </div>
      </article>
    </main>
  );
}
