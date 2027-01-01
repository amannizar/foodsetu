import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

// Guards private pages. Usage:
//   <ProtectedRoute roles={['DONOR']}><CreateListing /></ProtectedRoute>
// Not logged in -> /login. Wrong role -> home.
// (Real enforcement is on the backend; this is only UX.)
export default function ProtectedRoute({ roles, children }) {
  const { user } = useAuth();

  if (!user) {
    return <Navigate to="/login" replace />;
  }
  if (roles && !roles.includes(user.role)) {
    return <Navigate to="/" replace />;
  }
  return children;
}
