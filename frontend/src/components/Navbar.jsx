import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { LogoMark } from './Icons.jsx';

// Top navigation. Links change with the user's role:
// donors see Create + My Listings, receivers see My Claims,
// admins see the Admin panel.
export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate('/');
  }

  return (
    <header className="navbar">
      <Link to="/" className="brand" aria-label="FoodSetu home">
        <span className="brand-mark"><LogoMark /></span>
        <span>
          FoodSetu
          <span className="brand-tag">Surplus Food Rescue</span>
        </span>
      </Link>

      <nav className="nav-links">
        <NavLink to="/browse">Browse Food</NavLink>
        {user?.role === 'DONOR' && (
          <>
            <NavLink to="/create">Post Surplus</NavLink>
            <NavLink to="/my-listings">My Listings</NavLink>
          </>
        )}
        {user?.role === 'RECEIVER' && <NavLink to="/my-claims">My Claims</NavLink>}
        {user?.role === 'ADMIN' && <NavLink to="/admin">Admin</NavLink>}
      </nav>

      <div className="nav-auth">
        {user ? (
          <>
            <span className="nav-user">
              {user.organisation || user.name}
              <span className="role-chip">{user.role}</span>
            </span>
            <button type="button" className="btn btn-ghost" onClick={handleLogout}>
              Logout
            </button>
          </>
        ) : (
          <>
            <Link to="/login" className="btn btn-ghost">Login</Link>
            <Link to="/register" className="btn btn-primary">Register</Link>
          </>
        )}
      </div>
    </header>
  );
}
