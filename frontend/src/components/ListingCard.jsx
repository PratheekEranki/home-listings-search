import React from 'react';
import { useNavigate } from 'react-router-dom';

function formatPrice(price) {
  if (price == null) return 'N/A';
  const num = typeof price === 'string' ? parseFloat(price) : price;
  if (num >= 1_000_000) return `$${(num / 1_000_000).toFixed(2)}M`;
  if (num >= 1_000) return `$${Math.round(num / 1_000)}K`;
  return `$${num.toLocaleString()}`;
}

function formatDate(d) {
  if (!d) return '';
  return new Date(d).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });
}

const TYPE_META = {
  SINGLE_FAMILY: { bg: '#fef9e7', border: '#f0b429', icon: '🏠', label: 'Single Family' },
  CONDO:         { bg: '#f3f0ff', border: '#7c3aed', icon: '🏢', label: 'Condo' },
  TOWNHOUSE:     { bg: '#f0fdf4', border: '#22c55e', icon: '🏘️', label: 'Townhouse' },
  MULTI_FAMILY:  { bg: '#fff1f2', border: '#f43f5e', icon: '🏗️', label: 'Multi-Family' },
};
const DEFAULT_META = { bg: '#f8fafc', border: '#94a3b8', icon: '⌂', label: 'Property' };

const STATUS_STYLE = {
  ACTIVE:    { bg: '#dcfce7', color: '#15803d' },
  PENDING:   { bg: '#fef9c3', color: '#a16207' },
  SOLD:      { bg: '#f1f5f9', color: '#475569' },
  WITHDRAWN: { bg: '#ffe4e6', color: '#be123c' },
  EXPIRED:   { bg: '#ffe4e6', color: '#be123c' },
};

export default function ListingCard({ listing }) {
  const navigate = useNavigate();
  const meta = TYPE_META[listing.propertyType] || DEFAULT_META;
  const statusStyle = STATUS_STYLE[listing.status] || { bg: '#f1f5f9', color: '#475569' };

  return (
    <div
      onClick={() => navigate(`/listing/${listing.id}`)}
      onKeyDown={e => e.key === 'Enter' && navigate(`/listing/${listing.id}`)}
      role="button"
      tabIndex={0}
      aria-label={`${listing.streetAddress} — ${formatPrice(listing.price)}`}
      style={{
        background: '#ffffff',
        border: '1px solid #e2e8f0',
        borderRadius: '10px',
        overflow: 'hidden',
        cursor: 'pointer',
        outline: 'none',
        /* CRITICAL: prevent flex-shrink collapsing card height in the column flex listings-list */
        flexShrink: 0,
        /* Explicit font stack + px size so rem/CSS-var issues can't affect text height */
        fontFamily: 'Arial, Helvetica, sans-serif',
        fontSize: '14px',
        color: '#1e293b',
        lineHeight: '1.4',
        boxSizing: 'border-box',
      }}
      onMouseEnter={e => {
        e.currentTarget.style.boxShadow = '0 4px 16px rgba(0,0,0,0.12)';
        e.currentTarget.style.transform = 'translateY(-1px)';
      }}
      onMouseLeave={e => {
        e.currentTarget.style.boxShadow = 'none';
        e.currentTarget.style.transform = 'none';
      }}
    >
      {/* ── Colour header band ── */}
      <div style={{
        background: meta.bg,
        borderLeft: `5px solid ${meta.border}`,
        padding: '12px 14px',
        display: 'flex',
        flexDirection: 'row',
        alignItems: 'center',
        gap: '10px',
        borderBottom: '1px solid #e2e8f0',
        minHeight: '52px',
        boxSizing: 'border-box',
      }}>
        <span style={{ fontSize: '24px', lineHeight: '1', flexShrink: 0 }}>{meta.icon}</span>
        <div style={{ flex: 1, minWidth: 0 }}>
          <div style={{ fontSize: '18px', fontWeight: '800', color: '#0f172a', lineHeight: '1.2' }}>
            {formatPrice(listing.price)}
          </div>
          <div style={{ marginTop: '4px', display: 'flex', flexDirection: 'row', alignItems: 'center', gap: '6px' }}>
            <span style={{
              display: 'inline-block',
              padding: '2px 7px',
              borderRadius: '4px',
              fontSize: '11px',
              fontWeight: '700',
              textTransform: 'uppercase',
              letterSpacing: '0.05em',
              background: statusStyle.bg,
              color: statusStyle.color,
              lineHeight: '1.4',
            }}>{listing.status || '—'}</span>
            <span style={{ fontSize: '11px', color: '#64748b', fontWeight: '600' }}>{meta.label}</span>
          </div>
        </div>
      </div>

      {/* ── Details body ── */}
      <div style={{
        padding: '10px 14px 12px',
        background: '#ffffff',
        minHeight: '68px',
        boxSizing: 'border-box',
      }}>
        {/* Address */}
        <div style={{
          fontSize: '14px',
          fontWeight: '600',
          color: '#1e293b',
          marginBottom: '2px',
          overflow: 'hidden',
          textOverflow: 'ellipsis',
          whiteSpace: 'nowrap',
          lineHeight: '1.4',
        }}>
          {listing.streetAddress || '—'}
        </div>
        <div style={{ fontSize: '13px', color: '#64748b', marginBottom: '8px', lineHeight: '1.4' }}>
          {listing.city || ''}{listing.city && listing.state ? ', ' : ''}{listing.state || ''} {listing.zip || ''}
        </div>

        {/* Stats pills */}
        <div style={{ display: 'flex', flexDirection: 'row', flexWrap: 'wrap', gap: '5px', marginBottom: '8px' }}>
          {[
            listing.bedrooms != null ? `🛏 ${listing.bedrooms} bd` : null,
            listing.bathrooms != null ? `🚿 ${listing.bathrooms} ba` : null,
            listing.sqft != null ? `📐 ${Number(listing.sqft).toLocaleString()} ft²` : null,
            listing.yearBuilt ? `📅 ${listing.yearBuilt}` : null,
          ].filter(Boolean).map(label => (
            <span key={label} style={{
              fontSize: '12px',
              color: '#334155',
              background: '#f8fafc',
              border: '1px solid #e2e8f0',
              borderRadius: '20px',
              padding: '2px 8px',
              whiteSpace: 'nowrap',
              lineHeight: '1.4',
            }}>{label}</span>
          ))}
        </div>

        {/* Footer */}
        <div style={{ display: 'flex', flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' }}>
          <span style={{
            fontSize: '11px',
            fontWeight: '700',
            textTransform: 'uppercase',
            letterSpacing: '0.05em',
            color: meta.border,
            lineHeight: '1.4',
          }}>
            {meta.label}
          </span>
          <span style={{ fontSize: '11px', color: '#94a3b8', lineHeight: '1.4' }}>
            Listed {formatDate(listing.listDate)}
          </span>
        </div>
      </div>
    </div>
  );
}
