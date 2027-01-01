import { useCallback, useEffect, useState } from 'react';
import { browseListings } from '../api/listingApi.js';
import FilterBar from '../components/FilterBar.jsx';
import { BowlIcon } from '../components/Icons.jsx';
import ListingCard from '../components/ListingCard.jsx';
import { getErrorMessage } from '../utils/format.js';

// Public browse page: AVAILABLE listings, soonest expiry first,
// with area / type / servings filters and pagination.
export default function BrowseListings() {
  const [filters, setFilters] = useState({ area: '', type: '', minServings: '' });
  const [page, setPage] = useState(0);
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const data = await browseListings({
        area: filters.area,
        type: filters.type,
        minServings: filters.minServings ? Number(filters.minServings) : null,
        page,
        size: 12,
      });
      setResult(data);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [filters, page]);

  useEffect(() => {
    load();
  }, [load]);

  function handleFilterChange(nextFilters) {
    setFilters(nextFilters);
    setPage(0); // new filters -> back to the first page
  }

  return (
    <main className="page">
      <div className="page-head">
        <span className="eyebrow">Live listings</span>
        <h1>Available surplus food</h1>
        <p className="muted">
          Sorted by expiry — most urgent first. Claim quickly, cooked food
          has a short safe window.
        </p>
      </div>

      <FilterBar filters={filters} onChange={handleFilterChange} />

      {error && (
        <div className="alert alert-error">
          {error}{' '}
          <button type="button" className="btn btn-ghost" onClick={load}>
            Retry
          </button>
        </div>
      )}

      {loading && <p className="loading-state"><span className="spinner" aria-hidden="true" />Loading listings… (server may be waking up)</p>}

      {!loading && !error && result && result.content.length === 0 && (
        <div className="empty-state card">
          <span className="empty-icon"><BowlIcon /></span>
          <h2>No food available with these filters</h2>
          <p className="muted">
            Try a different area, or check back soon — new surplus is posted
            through the day.
          </p>
        </div>
      )}

      {!loading && result && result.content.length > 0 && (
        <>
          <div className="card-grid">
            {result.content.map((listing) => (
              <ListingCard key={listing.id} listing={listing} />
            ))}
          </div>

          <div className="pagination">
            <button
              type="button"
              className="btn btn-outline"
              disabled={page === 0}
              onClick={() => setPage(page - 1)}
            >
              Previous
            </button>
            <span className="muted">
              Page {result.page + 1} of {result.totalPages} ·{' '}
              {result.totalElements} listing(s)
            </span>
            <button
              type="button"
              className="btn btn-outline"
              disabled={page + 1 >= result.totalPages}
              onClick={() => setPage(page + 1)}
            >
              Next
            </button>
          </div>
        </>
      )}
    </main>
  );
}
