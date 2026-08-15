import React, { useState, useCallback } from 'react';
import FilterPanel from '../components/FilterPanel';
import MapView from '../components/MapView';
import ListingCard from '../components/ListingCard';
import { searchListings } from '../api/listingsApi';
import './SearchPage.css';

export default function SearchPage() {
  const [listings,      setListings]      = useState([]);
  const [totalElements, setTotalElements] = useState(null);
  const [loading,       setLoading]       = useState(false);
  const [error,         setError]         = useState(null);
  const [currentPage,   setCurrentPage]   = useState(0);
  const [totalPages,    setTotalPages]    = useState(0);
  const [lastFilters,   setLastFilters]   = useState({});
  const [view,          setView]          = useState('split'); // 'split' | 'list' | 'map'

  const doSearch = useCallback(async (filters, page = 0) => {
    setLoading(true);
    setError(null);
    try {
      const data = await searchListings({ ...filters, page });
      setListings(data.listings || []);
      setTotalElements(data.totalElements);
      setTotalPages(data.totalPages);
      setCurrentPage(data.currentPage);
      setLastFilters(filters);
    } catch (err) {
      // Preserve previous results — just show a dismissible warning
      setError(err?.response?.data?.message || 'Search failed — showing previous results. Check your filters or try again.');
      console.error(err);
    } finally {
      setLoading(false);
    }
  }, []);

  // Derive map center from first result's city
  const mapCenter = listings.length > 0
    ? [parseFloat(listings[0].lat), parseFloat(listings[0].lon)]
    : null;

  return (
    <div className="search-page">
      <FilterPanel onSearch={filters => doSearch(filters, 0)} loading={loading} />

      <div className="results-area">
        {/* View toggle */}
        <div className="results-header">
          <span className="results-count">
            {totalElements !== null
              ? `${totalElements.toLocaleString()} listing${totalElements !== 1 ? 's' : ''} found`
              : 'Enter search criteria to find listings'}
          </span>
          <div className="view-toggle">
            <button className={view === 'split' ? 'active' : ''} onClick={() => setView('split')}>Split</button>
            <button className={view === 'list'  ? 'active' : ''} onClick={() => setView('list')}>List</button>
            <button className={view === 'map'   ? 'active' : ''} onClick={() => setView('map')}>Map</button>
          </div>
        </div>

        {error && (
          <div className="error-banner" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <span>⚠️ {error}</span>
            <button
              onClick={() => setError(null)}
              style={{ background: 'none', border: 'none', cursor: 'pointer', fontSize: '1rem', color: 'inherit', padding: '0 4px', lineHeight: 1 }}
              aria-label="Dismiss"
            >✕</button>
          </div>
        )}

        <div className={`results-body results-body--${view}`}>
          {/* Listings list */}
          {view !== 'map' && (
            <div className="listings-list">
              {loading && <div className="loading-spinner">Searching…</div>}
              {!loading && listings.length === 0 && totalElements !== null && (
                <div className="no-results">No listings match your filters. Try broadening your search.</div>
              )}
              {listings.map(l => <ListingCard key={l.id} listing={l} />)}

              {/* Pagination */}
              {totalPages > 1 && (
                <div className="pagination">
                  <button
                    disabled={currentPage === 0 || loading}
                    onClick={() => doSearch(lastFilters, currentPage - 1)}
                  >
                    ← Prev
                  </button>
                  <span>Page {currentPage + 1} of {totalPages}</span>
                  <button
                    disabled={currentPage >= totalPages - 1 || loading}
                    onClick={() => doSearch(lastFilters, currentPage + 1)}
                  >
                    Next →
                  </button>
                </div>
              )}
            </div>
          )}

          {/* Map */}
          {view !== 'list' && (
            <MapView listings={listings} center={mapCenter} />
          )}
        </div>
      </div>
    </div>
  );
}
