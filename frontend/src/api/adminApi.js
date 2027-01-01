import api from './axios.js';

// GET /admin/receivers/pending (ADMIN) -> UserResponse[]
export function pendingReceivers() {
  return api.get('/admin/receivers/pending').then((res) => res.data);
}

// POST /admin/receivers/{id}/verify (ADMIN) -> UserResponse
export function verifyReceiver(id) {
  return api.post(`/admin/receivers/${id}/verify`).then((res) => res.data);
}

// GET /stats/public -> PublicStatsResponse
export function publicStats() {
  return api.get('/stats/public').then((res) => res.data);
}

// GET /stats/me (logged in) -> MyStatsResponse
export function myStats() {
  return api.get('/stats/me').then((res) => res.data);
}
