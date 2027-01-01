import { Link } from 'react-router-dom';
import CountdownTimer from './CountdownTimer.jsx';
import StatusBadge from './StatusBadge.jsx';
import { foodTypeLabel } from '../constants.js';
import { formatDateTime } from '../utils/format.js';
import { BuildingIcon, ClockIcon, PinIcon, ServingsIcon } from './Icons.jsx';

// One food listing as a card. Used on Browse and My Listings.
// Note: no donor phone here - the backend never sends it before a claim.
export default function ListingCard({ listing, showStatus = false, children }) {
  return (
    <article className="card listing-card">
      <div className="card-top">
        <span className={`food-badge food-${listing.foodType.toLowerCase()}`}>
          <span className="food-dot" aria-hidden="true" />
          {foodTypeLabel(listing.foodType)}
        </span>
        <CountdownTimer expiresAt={listing.expiresAt} />
      </div>

      <h3 className="listing-title">
        <Link to={`/listings/${listing.id}`}>{listing.foodName}</Link>
      </h3>

      <p className="listing-meta">
        <ServingsIcon />
        <span><strong>{listing.servings}</strong> servings</span>
        <PinIcon />
        <span>{listing.pickupArea}</span>
      </p>
      <p className="listing-meta">
        <BuildingIcon />
        <span>By {listing.donorOrganisation || listing.donorName}</span>
      </p>
      <p className="listing-meta muted">
        <ClockIcon />
        <span>
          Prepared {formatDateTime(listing.preparedAt)} · Expires{' '}
          {formatDateTime(listing.expiresAt)}
        </span>
      </p>

      {showStatus && (
        <p>
          <StatusBadge status={listing.status} />
        </p>
      )}

      {children}
    </article>
  );
}
