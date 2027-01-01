import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { publicStats } from '../api/adminApi.js';
import { ShieldIcon } from '../components/Icons.jsx';
import { getErrorMessage } from '../utils/format.js';

// Landing page: pitch, live impact numbers, how it works.
export default function Home() {
  const [stats, setStats] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    publicStats()
      .then(setStats)
      .catch((err) => setError(getErrorMessage(err)));
  }, []);

  return (
    <main className="page">
      <section className="hero">
        <span className="eyebrow">Bengaluru · Surplus Food Rescue</span>
        <h1>Good food should reach <span className="accent">people</span>, not dustbins.</h1>
        <p className="hero-sub">
          Hotels, hostels and PGs in Bengaluru throw away surplus cooked food
          every day, while NGOs nearby struggle to arrange meals. FoodSetu
          connects the two — before the food expires.
        </p>
        <div className="hero-actions">
          <Link to="/register" className="btn btn-saffron btn-large">
            I have surplus food
          </Link>
          <Link to="/browse" className="btn btn-outline btn-large">
            We need food
          </Link>
        </div>
        <p className="hero-note">
          <ShieldIcon />
          Only admin-verified NGOs can claim — first claim wins, guaranteed
          by the backend.
        </p>
      </section>

      <section className="stats-row" aria-label="Impact so far">
        {error && <p className="alert alert-error">{error}</p>}
        {!stats && !error && (
          <p className="loading-state"><span className="spinner" aria-hidden="true" />Loading impact numbers… (server may be waking up)</p>
        )}
        {stats && (
          <>
            <div className="stat-card">
              <span className="stat-number">{stats.totalServingsRescued}</span>
              <span className="stat-label">servings rescued</span>
            </div>
            <div className="stat-card">
              <span className="stat-number">{stats.totalPickupsCompleted}</span>
              <span className="stat-label">pickups completed</span>
            </div>
            <div className="stat-card">
              <span className="stat-number">{stats.activeListings}</span>
              <span className="stat-label">available right now</span>
            </div>
            <div className="stat-card">
              <span className="stat-number">
                {stats.totalDonors + stats.totalReceivers}
              </span>
              <span className="stat-label">donors &amp; NGOs joined</span>
            </div>
          </>
        )}
      </section>

      <section className="how-it-works">
        <div className="section-head">
          <span className="eyebrow">Simple by design</span>
          <h2>How it works</h2>
          <p>Three steps between surplus food and the people who need it.</p>
        </div>
        <ol className="steps">
          <li>
            <strong>Donor posts surplus food</strong>
            <span>
              A hotel, hostel or PG lists extra food with servings and an
              expiry time.
            </span>
          </li>
          <li>
            <strong>Verified NGO claims it</strong>
            <span>
              Nearby verified organisations browse by area and claim before
              the countdown runs out. First claim wins — guaranteed.
            </span>
          </li>
          <li>
            <strong>Pickup code confirms handover</strong>
            <span>
              The NGO shows a 6-digit code, the donor verifies it, and the
              food reaches people instead of a landfill.
            </span>
          </li>
        </ol>
      </section>
    </main>
  );
}
