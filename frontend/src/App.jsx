import { Navigate, Route, Routes } from 'react-router-dom';
import { LogoMark } from './components/Icons.jsx';
import Navbar from './components/Navbar.jsx';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import AdminPanel from './pages/AdminPanel.jsx';
import BrowseListings from './pages/BrowseListings.jsx';
import ClaimSuccess from './pages/ClaimSuccess.jsx';
import CreateListing from './pages/CreateListing.jsx';
import Home from './pages/Home.jsx';
import ListingDetail from './pages/ListingDetail.jsx';
import Login from './pages/Login.jsx';
import MyClaims from './pages/MyClaims.jsx';
import MyListings from './pages/MyListings.jsx';
import Register from './pages/Register.jsx';

// Route map. Public pages need no login; dashboards are role-guarded.
export default function App() {
  return (
    <div className="app">
      <Navbar />
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/browse" element={<BrowseListings />} />
        <Route path="/listings/:id" element={<ListingDetail />} />
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        <Route
          path="/create"
          element={
            <ProtectedRoute roles={['DONOR']}>
              <CreateListing />
            </ProtectedRoute>
          }
        />
        <Route
          path="/my-listings"
          element={
            <ProtectedRoute roles={['DONOR']}>
              <MyListings />
            </ProtectedRoute>
          }
        />
        <Route
          path="/my-claims"
          element={
            <ProtectedRoute roles={['RECEIVER']}>
              <MyClaims />
            </ProtectedRoute>
          }
        />
        <Route
          path="/claim-success"
          element={
            <ProtectedRoute roles={['RECEIVER']}>
              <ClaimSuccess />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin"
          element={
            <ProtectedRoute roles={['ADMIN']}>
              <AdminPanel />
            </ProtectedRoute>
          }
        />

        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
      <footer className="footer">
        <div className="footer-inner">
          <span className="brand">
            <span className="brand-mark"><LogoMark /></span>
            <span>FoodSetu</span>
          </span>
          <p>
            Surplus food rescue for Bengaluru — connecting hotels, hostels
            and PGs with verified NGOs before good food goes to waste.
          </p>
          <span className="footer-stack">Java · Spring Boot · React · MySQL</span>
        </div>
      </footer>
    </div>
  );
}
