import api from './axios.js';

// POST /auth/register -> 201 AuthResponse { token, id, name, email, role, verified, ... }
export function register(payload) {
  return api.post('/auth/register', payload).then((res) => res.data);
}

// POST /auth/login -> AuthResponse
export function login(email, password) {
  return api.post('/auth/login', { email, password }).then((res) => res.data);
}

// GET /auth/me -> UserResponse (needs JWT)
export function fetchMe() {
  return api.get('/auth/me').then((res) => res.data);
}
