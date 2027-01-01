import { createContext, useContext, useState } from 'react';

// Holds the logged-in user for the whole app.
// Token + user are kept in localStorage so a page refresh keeps you
// logged in (the JWT itself expires after 24 hours on the server).
const AuthContext = createContext(null);

function readSavedUser() {
  try {
    const raw = localStorage.getItem('foodsetu_user');
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(readSavedUser);

  // Called with the AuthResponse from /auth/login or /auth/register.
  function loginWith(authResponse) {
    const { token, ...profile } = authResponse;
    localStorage.setItem('foodsetu_token', token);
    localStorage.setItem('foodsetu_user', JSON.stringify(profile));
    setUser(profile);
  }

  function logout() {
    localStorage.removeItem('foodsetu_token');
    localStorage.removeItem('foodsetu_user');
    setUser(null);
  }

  return (
    <AuthContext.Provider value={{ user, loginWith, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

// Small hook so components can write: const { user, logout } = useAuth();
export function useAuth() {
  return useContext(AuthContext);
}
