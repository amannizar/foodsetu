import api from './axios.js';

// POST /listings/{id}/claim (verified RECEIVER)
// -> 201 ClaimResponse including pickupCode (shown only this once) and donorPhone.
// 409 if another organisation claimed it first.
export function claimListing(listingId) {
  return api.post(`/listings/${listingId}/claim`).then((res) => res.data);
}

// POST /claims/{id}/verify-pickup (owner donor) body { code: "123456" }
export function verifyPickup(claimId, code) {
  return api.post(`/claims/${claimId}/verify-pickup`, { code }).then((res) => res.data);
}

// POST /claims/{id}/cancel (claiming receiver)
export function cancelClaim(claimId) {
  return api.post(`/claims/${claimId}/cancel`).then((res) => res.data);
}

// GET /claims/mine (RECEIVER) -> ClaimResponse[] (pickupCode always null here)
export function myClaims() {
  return api.get('/claims/mine').then((res) => res.data);
}
