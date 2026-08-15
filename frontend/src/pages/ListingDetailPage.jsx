import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer
} from 'recharts';
import { getListingById } from '../api/listingsApi';
import './ListingDetailPage.css';

function formatPrice(price) {
  return new Intl.NumberFormat('en-US', {
    style: 'currency', currency: 'USD', maximumFractionDigits: 0
  }).format(price);
}

function formatDate(dateStr) {
  if (!dateStr) return '';
  return new Date(dateStr).toLocaleDateString('en-US', { month: 'long', day: 'numeric', year: 'numeric' });
}

const PLACEHOLDER_IMAGE = 'https://placehold.co/800x400/e8e8e8/999?text=No+Photo';

export default function ListingDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [listing, setListing] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error,   setError]   = useState(null);

  useEffect(() => {
    setLoading(true);
    getListingById(id)
      .then(data => { setListing(data); setLoading(false); })
      .catch(() => { setError('Listing not found.'); setLoading(false); });
  }, [id]);

  if (loading) return <div className="detail-status">Loading…</div>;
  if (error)   return <div className="detail-status error">{error}</div>;
  if (!listing) return null;

  const chartData = (listing.priceHistory || []).map(ph => ({
    date: ph.effectiveDate,
    price: parseFloat(ph.price),
  }));

  return (
    <div className="detail-page">
      <div className="detail-container">

        {/* Back */}
        <button className="back-btn" onClick={() => navigate(-1)}>← Back to Search</button>

        {/* Hero image */}
        <img
          className="detail-hero"
          src={listing.imageUrl || PLACEHOLDER_IMAGE}
          alt={listing.streetAddress}
          onError={e => { e.target.src = PLACEHOLDER_IMAGE; }}
        />

        {/* Price + status row */}
        <div className="detail-header">
          <div>
            <div className="detail-price">{formatPrice(listing.price)}</div>
            <div className="detail-address">
              {listing.streetAddress}, {listing.city}, {listing.state} {listing.zip}
            </div>
          </div>
          <span className={`detail-status-badge detail-status-${listing.status?.toLowerCase()}`}>
            {listing.status}
          </span>
        </div>

        {/* Key stats */}
        <div className="detail-stats">
          <div className="stat">
            <span className="stat-value">{listing.bedrooms}</span>
            <span className="stat-label">Bedrooms</span>
          </div>
          <div className="stat">
            <span className="stat-value">{listing.bathrooms}</span>
            <span className="stat-label">Bathrooms</span>
          </div>
          <div className="stat">
            <span className="stat-value">{listing.sqft?.toLocaleString()}</span>
            <span className="stat-label">Sq Ft</span>
          </div>
          <div className="stat">
            <span className="stat-value">{listing.yearBuilt}</span>
            <span className="stat-label">Year Built</span>
          </div>
          <div className="stat">
            <span className="stat-value">{listing.propertyType?.replace(/_/g, ' ')}</span>
            <span className="stat-label">Type</span>
          </div>
          <div className="stat">
            <span className="stat-value">{formatDate(listing.listDate)}</span>
            <span className="stat-label">Listed</span>
          </div>
        </div>

        {/* Description */}
        {listing.description && (
          <section className="detail-section">
            <h2>About this home</h2>
            <p className="detail-description">{listing.description}</p>
          </section>
        )}

        {/* Location */}
        <section className="detail-section">
          <h2>Location</h2>
          <p className="detail-coords">
            {listing.city}, {listing.state} · Lat {parseFloat(listing.lat).toFixed(4)}, Lon {parseFloat(listing.lon).toFixed(4)}
          </p>
        </section>

        {/* Price history chart */}
        {chartData.length > 0 && (
          <section className="detail-section">
            <h2>Price History</h2>
            <div className="price-chart">
              <ResponsiveContainer width="100%" height={220}>
                <LineChart data={chartData} margin={{ top: 5, right: 20, left: 20, bottom: 5 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#e0e0e0" />
                  <XAxis dataKey="date" tick={{ fontSize: 11, fill: '#666' }} />
                  <YAxis
                    tickFormatter={v => `$${(v / 1000).toFixed(0)}k`}
                    tick={{ fontSize: 11, fill: '#666' }}
                  />
                  <Tooltip
                    formatter={v => [formatPrice(v), 'Price']}
                    labelFormatter={l => `Date: ${l}`}
                  />
                  <Line
                    type="monotone"
                    dataKey="price"
                    stroke="#d02d2e"
                    strokeWidth={2}
                    dot={{ r: 4, fill: '#d02d2e' }}
                    activeDot={{ r: 6 }}
                  />
                </LineChart>
              </ResponsiveContainer>
            </div>

            <table className="price-history-table">
              <thead>
                <tr>
                  <th>Date</th>
                  <th>Price</th>
                  <th>Reason</th>
                </tr>
              </thead>
              <tbody>
                {(listing.priceHistory || []).map((ph, i) => (
                  <tr key={i}>
                    <td>{ph.effectiveDate}</td>
                    <td>{formatPrice(ph.price)}</td>
                    <td>{ph.changeReason || '—'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </section>
        )}
      </div>
    </div>
  );
}
