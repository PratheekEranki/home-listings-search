import axios from 'axios';

// Base URL: in dev Vite proxies /api → localhost:8080
// In production Docker, frontend and backend are on the same Docker network
const API_BASE = import.meta.env.VITE_API_BASE_URL || '';

const api = axios.create({
  baseURL: API_BASE,
  headers: { 'Content-Type': 'application/json' },
  timeout: 10000,  // 10 s timeout — well within sub-150ms target for successful searches
});

/**
 * POST /api/search
 * @param {Object} filters — matches SearchRequest DTO fields
 * @returns {Promise<SearchResponse>}
 */
export async function searchListings(filters = {}) {
  const response = await api.post('/api/search', filters);
  return response.data;
}

/**
 * GET /api/listings/:id
 * @param {number} id
 * @returns {Promise<ListingResponse>} — includes priceHistory array
 */
export async function getListingById(id) {
  const response = await api.get(`/api/listings/${id}`);
  return response.data;
}

/**
 * GET /api/listings
 * @returns {Promise<ListingResponse[]>}
 */
export async function getAllListings() {
  const response = await api.get('/api/listings');
  return response.data;
}

export default api;
