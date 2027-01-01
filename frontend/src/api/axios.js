import axios from 'axios';

// One shared Axios instance for the whole app.
// Base URL comes from VITE_API_BASE_URL (see frontend/.env.example).
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1',
  timeout: 60000, // generous: free hosting (Render) cold starts can take ~50s
});

// Request interceptor: attach the JWT to every request if we have one.
// This is how the backend knows who is calling (stateless auth).
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('foodsetu_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Response interceptor: if the token expired (401), clear the saved
// login so the UI falls back to the logged-out state.
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error?.response?.status === 401) {
      localStorage.removeItem('foodsetu_token');
      localStorage.removeItem('foodsetu_user');
    }
    return Promise.reject(error);
  }
);

export default api;
