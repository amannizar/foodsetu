import api from './axios.js';

// GET /listings?area=&type=&minServings=&page=&size=
// -> PageResponse { content, page, size, totalElements, totalPages }
export function browseListings({ area, type, minServings, page = 0, size = 12 }) {
  const params = { page, size };
  if (area) params.area = area;
  if (type) params.type = type;
  if (minServings) params.minServings = minServings;
  return api.get('/listings', { params }).then((res) => res.data);
}

// GET /listings/{id} -> ListingResponse (no donor phone - privacy rule)
export function getListing(id) {
  return api.get(`/listings/${id}`).then((res) => res.data);
}

// POST /listings (DONOR) -> 201 ListingResponse
export function createListing(payload) {
  return api.post('/listings', payload).then((res) => res.data);
}

// PUT /listings/{id} (owner donor, only while AVAILABLE)
export function updateListing(id, payload) {
  return api.put(`/listings/${id}`, payload).then((res) => res.data);
}

// DELETE /listings/{id} (owner donor) -> soft cancel, status CANCELLED
export function cancelListing(id) {
  return api.delete(`/listings/${id}`).then((res) => res.data);
}

// GET /listings/mine (DONOR) -> ListingResponse[] with activeClaimId when CLAIMED
export function myListings() {
  return api.get('/listings/mine').then((res) => res.data);
}
