import React, { useMemo } from 'react';
import { MapContainer, TileLayer, Marker, Popup, useMap } from 'react-leaflet';
import L from 'leaflet';
import { useNavigate } from 'react-router-dom';
import 'leaflet/dist/leaflet.css';
import './MapView.css';

// Fix missing marker icons in Vite/Webpack bundlers
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
  iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
  shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
});

// Custom red marker for active listings
const redIcon = new L.Icon({
  iconUrl: 'https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-2x-red.png',
  shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
  iconSize: [25, 41],
  iconAnchor: [12, 41],
  popupAnchor: [1, -34],
  shadowSize: [41, 41],
});

/**
 * Re-centers the map whenever the listings change and a center can be derived.
 */
function MapAutoCenter({ center }) {
  const map = useMap();
  React.useEffect(() => {
    if (center) {
      map.setView(center, map.getZoom(), { animate: true });
    }
  }, [center, map]);
  return null;
}

function formatPrice(price) {
  if (!price) return 'N/A';
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', maximumFractionDigits: 0 }).format(price);
}

/**
 * Interactive Leaflet map showing search result markers.
 * Each marker popup links to the ListingDetailPage.
 */
export default function MapView({ listings = [], center }) {
  const navigate = useNavigate();

  const defaultCenter = center || [39.5, -98.35]; // geographic center of US
  const defaultZoom = center ? 11 : 4;

  // Derive map center from first listing if not provided
  const mapCenter = useMemo(() => {
    if (center) return center;
    if (listings.length > 0) {
      return [parseFloat(listings[0].lat), parseFloat(listings[0].lon)];
    }
    return defaultCenter;
  }, [listings, center]);

  return (
    <div className="map-wrapper">
      <MapContainer
        center={mapCenter}
        zoom={defaultZoom}
        className="leaflet-map"
        scrollWheelZoom
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />

        <MapAutoCenter center={listings.length > 0 ? mapCenter : null} />

        {listings.map(listing => (
          <Marker
            key={listing.id}
            position={[parseFloat(listing.lat), parseFloat(listing.lon)]}
            icon={redIcon}
          >
            <Popup maxWidth={240}>
              <div className="marker-popup">
                <div className="popup-price">{formatPrice(listing.price)}</div>
                <div className="popup-address">
                  {listing.streetAddress}<br />
                  {listing.city}, {listing.state} {listing.zip}
                </div>
                <div className="popup-details">
                  {listing.bedrooms} bd · {listing.bathrooms} ba · {listing.sqft?.toLocaleString()} sqft
                </div>
                <button
                  className="popup-link"
                  onClick={() => navigate(`/listing/${listing.id}`)}
                >
                  View details →
                </button>
              </div>
            </Popup>
          </Marker>
        ))}
      </MapContainer>

      {listings.length === 0 && (
        <div className="map-empty-overlay">
          <p>No listings to display.<br />Use the filters to search.</p>
        </div>
      )}
    </div>
  );
}
