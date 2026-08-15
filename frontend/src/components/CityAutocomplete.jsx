import React, { useState, useRef, useEffect } from 'react';

/**
 * All cities in the seed dataset with their states.
 * Shown as autocomplete suggestions when the user types in the city field.
 */
const CITY_SUGGESTIONS = [
  { city: 'Seattle',        state: 'WA' },
  { city: 'Portland',       state: 'OR' },
  { city: 'San Francisco',  state: 'CA' },
  { city: 'Los Angeles',    state: 'CA' },
  { city: 'San Diego',      state: 'CA' },
  { city: 'Phoenix',        state: 'AZ' },
  { city: 'Denver',         state: 'CO' },
  { city: 'Austin',         state: 'TX' },
  { city: 'Dallas',         state: 'TX' },
  { city: 'Houston',        state: 'TX' },
  { city: 'Chicago',        state: 'IL' },
  { city: 'Nashville',      state: 'TN' },
  { city: 'Atlanta',        state: 'GA' },
  { city: 'Miami',          state: 'FL' },
  { city: 'Orlando',        state: 'FL' },
  { city: 'Boston',         state: 'MA' },
  { city: 'New York',       state: 'NY' },
  { city: 'Philadelphia',   state: 'PA' },
  { city: 'Washington',     state: 'DC' },
  { city: 'Charlotte',      state: 'NC' },
  { city: 'Minneapolis',    state: 'MN' },
  { city: 'St. Louis',      state: 'MO' },
  { city: 'Kansas City',    state: 'MO' },
  { city: 'Las Vegas',      state: 'NV' },
  { city: 'Salt Lake City', state: 'UT' },
  { city: 'Raleigh',        state: 'NC' },
  { city: 'Columbus',       state: 'OH' },
  { city: 'Indianapolis',   state: 'IN' },
  { city: 'Memphis',        state: 'TN' },
  { city: 'Louisville',     state: 'KY' },
];

/**
 * City input with a dropdown suggestion list.
 * When a suggestion is selected, onSelect({ city, state }) is called
 * so the parent can fill both city and state fields at once.
 */
export default function CityAutocomplete({ value, onChange, onSelect }) {
  const [open, setOpen] = useState(false);
  const [highlighted, setHighlighted] = useState(-1);
  const wrapperRef = useRef(null);

  const filtered = value.trim().length >= 1
    ? CITY_SUGGESTIONS.filter(s =>
        s.city.toLowerCase().startsWith(value.toLowerCase()) ||
        s.city.toLowerCase().includes(value.toLowerCase())
      ).slice(0, 8)
    : CITY_SUGGESTIONS.slice(0, 8);

  // Close dropdown on outside click
  useEffect(() => {
    function handleClick(e) {
      if (wrapperRef.current && !wrapperRef.current.contains(e.target)) {
        setOpen(false);
      }
    }
    document.addEventListener('mousedown', handleClick);
    return () => document.removeEventListener('mousedown', handleClick);
  }, []);

  function handleKeyDown(e) {
    if (!open) {
      if (e.key === 'ArrowDown') { setOpen(true); setHighlighted(0); e.preventDefault(); }
      return;
    }
    if (e.key === 'ArrowDown') {
      setHighlighted(h => Math.min(h + 1, filtered.length - 1));
      e.preventDefault();
    } else if (e.key === 'ArrowUp') {
      setHighlighted(h => Math.max(h - 1, 0));
      e.preventDefault();
    } else if (e.key === 'Enter' && highlighted >= 0) {
      selectSuggestion(filtered[highlighted]);
      e.preventDefault();
    } else if (e.key === 'Escape') {
      setOpen(false);
    }
  }

  function selectSuggestion(s) {
    onSelect(s);          // fills city + state in parent
    setOpen(false);
    setHighlighted(-1);
  }

  return (
    <div ref={wrapperRef} style={{ position: 'relative' }}>
      <input
        type="text"
        value={value}
        placeholder="Seattle, Austin…"
        onChange={e => { onChange(e.target.value); setOpen(true); setHighlighted(-1); }}
        onFocus={() => setOpen(true)}
        onKeyDown={handleKeyDown}
        autoComplete="off"
        style={{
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
        }}
        onFocusCapture={e => (e.target.style.borderColor = '#d02d2e')}
        onBlurCapture={e => (e.target.style.borderColor = '#e2e8f0')}
      />

      {open && filtered.length > 0 && (
        <ul style={{
          position: 'absolute',
          top: 'calc(100% + 4px)',
          left: 0,
          right: 0,
          background: '#fff',
          border: '1px solid #e2e8f0',
          borderRadius: 8,
          boxShadow: '0 8px 24px rgba(0,0,0,0.12)',
          listStyle: 'none',
          margin: 0,
          padding: '4px 0',
          zIndex: 9999,
          maxHeight: 260,
          overflowY: 'auto',
        }}>
          <li style={{
            padding: '4px 12px 2px',
            fontSize: '0.68rem',
            fontWeight: 700,
            textTransform: 'uppercase',
            letterSpacing: '0.06em',
            color: '#94a3b8',
          }}>
            Suggested Cities
          </li>
          {filtered.map((s, i) => (
            <li
              key={`${s.city}-${s.state}`}
              onMouseDown={() => selectSuggestion(s)}
              onMouseEnter={() => setHighlighted(i)}
              style={{
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                padding: '8px 12px',
                cursor: 'pointer',
                background: highlighted === i ? '#fef2f2' : 'transparent',
                borderLeft: highlighted === i ? '3px solid #d02d2e' : '3px solid transparent',
                transition: 'background 0.1s',
              }}
            >
              <span style={{ fontSize: '0.875rem', fontWeight: 600, color: '#1e293b' }}>
                {s.city}
              </span>
              <span style={{
                fontSize: '0.75rem',
                fontWeight: 700,
                color: '#64748b',
                background: '#f1f5f9',
                padding: '1px 6px',
                borderRadius: 4,
              }}>
                {s.state}
              </span>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
