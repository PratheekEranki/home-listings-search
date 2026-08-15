import React, { useState } from 'react';
import CityAutocomplete from './CityAutocomplete';

const PROPERTY_TYPES = ['', 'SINGLE_FAMILY', 'CONDO', 'TOWNHOUSE', 'MULTI_FAMILY'];
const PT_LABELS = {
  '': 'Any',
  SINGLE_FAMILY: '🏠 Single Family',
  CONDO: '🏢 Condo',
  TOWNHOUSE: '🏘️ Townhouse',
  MULTI_FAMILY: '🏗️ Multi-Family',
};
const SORT_OPTIONS = [
  { value: 'listDate',  label: 'Newest First' },
  { value: 'price',     label: 'Price: Low → High' },
  { value: 'priceDesc', label: 'Price: High → Low' },
  { value: 'sqft',      label: 'Largest First' },
];

/* Shared input style — explicit so Docker CSS-var issues don't affect the filter panel */
const inputStyle = {
  width: '100%',
  padding: '7px 10px',
  border: '1px solid #e2e8f0',
  borderRadius: 8,
  fontSize: '0.875rem',
  background: '#f8fafc',
  color: '#1e293b',
  boxSizing: 'border-box',
  fontFamily: 'inherit',
  outline: 'none',
};

const labelStyle = {
  fontSize: '0.72rem',
  fontWeight: 700,
  textTransform: 'uppercase',
  letterSpacing: '0.06em',
  color: '#64748b',
  marginBottom: 5,
  display: 'block',
};

export default function FilterPanel({ onSearch, loading }) {
  const [city,         setCity]         = useState('');
  const [state,        setState]        = useState('');
  const [minPrice,     setMinPrice]     = useState('');
  const [maxPrice,     setMaxPrice]     = useState('');
  const [minBedrooms,  setMinBedrooms]  = useState('');
  const [minSqft,      setMinSqft]      = useState('');
  const [propertyType, setPropertyType] = useState('');
  const [sortBy,       setSortBy]       = useState('listDate');

  // Called when a city suggestion is selected — fills city + state together
  function handleCitySelect({ city: c, state: s }) {
    setCity(c);
    setState(s);
  }

  function handleSubmit(e) {
    e.preventDefault();
    onSearch({
      city:         city      || null,
      state:        state     || null,
      minPrice:     minPrice  ? parseFloat(minPrice)    : null,
      maxPrice:     maxPrice  ? parseFloat(maxPrice)    : null,
      minBedrooms:  minBedrooms ? parseInt(minBedrooms) : null,
      minSqft:      minSqft   ? parseInt(minSqft)      : null,
      propertyType: propertyType || null,
      sortBy,
      page: 0,
      size: 40,
    });
  }

  function handleReset() {
    setCity(''); setState(''); setMinPrice(''); setMaxPrice('');
    setMinBedrooms(''); setMinSqft(''); setPropertyType(''); setSortBy('listDate');
    onSearch({ page: 0, size: 40 });
  }

  return (
    <aside style={{
      width: 260,
      minWidth: 240,
      background: '#ffffff',
      borderRight: '1px solid #e2e8f0',
      padding: '18px 14px',
      overflowY: 'auto',
      flexShrink: 0,
      fontFamily: 'system-ui, -apple-system, sans-serif',
    }}>
      <h2 style={{ fontSize: '1.05rem', fontWeight: 700, marginBottom: 18, color: '#0f172a', margin: '0 0 18px' }}>
        Find a Home
      </h2>

      <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>

        {/* City — with autocomplete */}
        <div>
          <label style={labelStyle}>City</label>
          <CityAutocomplete
            value={city}
            onChange={setCity}
            onSelect={handleCitySelect}
          />
        </div>

        {/* State */}
        <div>
          <label style={labelStyle}>State</label>
          <input
            type="text"
            value={state}
            onChange={e => setState(e.target.value.toUpperCase().slice(0, 2))}
            placeholder="WA"
            maxLength={2}
            style={inputStyle}
          />
        </div>

        {/* Price Range */}
        <div>
          <label style={labelStyle}>Price Range</label>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr auto 1fr', alignItems: 'center', gap: 6 }}>
            <input
              type="number"
              value={minPrice}
              onChange={e => setMinPrice(e.target.value)}
              placeholder="Min $"
              min={0}
              style={{ ...inputStyle, padding: '7px 8px' }}
            />
            <span style={{ color: '#94a3b8', fontSize: '0.85rem', textAlign: 'center' }}>—</span>
            <input
              type="number"
              value={maxPrice}
              onChange={e => setMaxPrice(e.target.value)}
              placeholder="Max $"
              min={0}
              style={{ ...inputStyle, padding: '7px 8px' }}
            />
          </div>
        </div>

        {/* Min Bedrooms */}
        <div>
          <label style={labelStyle}>Min Bedrooms</label>
          <select value={minBedrooms} onChange={e => setMinBedrooms(e.target.value)} style={inputStyle}>
            <option value="">Any</option>
            {[1,2,3,4,5].map(n => <option key={n} value={n}>{n}+</option>)}
          </select>
        </div>

        {/* Min Sqft */}
        <div>
          <label style={labelStyle}>Min Sqft</label>
          <input
            type="number"
            value={minSqft}
            onChange={e => setMinSqft(e.target.value)}
            placeholder="e.g. 1200"
            min={0}
            style={inputStyle}
          />
        </div>

        {/* Property Type */}
        <div>
          <label style={labelStyle}>Property Type</label>
          <select value={propertyType} onChange={e => setPropertyType(e.target.value)} style={inputStyle}>
            {PROPERTY_TYPES.map(t => (
              <option key={t} value={t}>{PT_LABELS[t]}</option>
            ))}
          </select>
        </div>

        {/* Sort By */}
        <div>
          <label style={labelStyle}>Sort By</label>
          <select value={sortBy} onChange={e => setSortBy(e.target.value)} style={inputStyle}>
            {SORT_OPTIONS.map(o => (
              <option key={o.value} value={o.value}>{o.label}</option>
            ))}
          </select>
        </div>

        {/* Actions */}
        <div style={{ display: 'flex', gap: 8, marginTop: 4 }}>
          <button
            type="submit"
            disabled={loading}
            style={{
              flex: 1,
              padding: '10px',
              background: loading ? '#fca5a5' : '#d02d2e',
              color: '#fff',
              border: 'none',
              borderRadius: 8,
              fontSize: '0.9rem',
              fontWeight: 700,
              cursor: loading ? 'not-allowed' : 'pointer',
              fontFamily: 'inherit',
              transition: 'background 0.15s',
            }}
          >
            {loading ? 'Searching…' : 'Search'}
          </button>
          <button
            type="button"
            onClick={handleReset}
            disabled={loading}
            style={{
              padding: '10px 14px',
              background: 'transparent',
              color: '#64748b',
              border: '1px solid #e2e8f0',
              borderRadius: 8,
              fontSize: '0.85rem',
              cursor: loading ? 'not-allowed' : 'pointer',
              fontFamily: 'inherit',
              transition: 'border-color 0.15s',
            }}
          >
            Reset
          </button>
        </div>
      </form>
    </aside>
  );
}
