import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { register } from '../api/authApi.js';
import { AREAS } from '../constants.js';
import { useAuth } from '../context/AuthContext.jsx';
import { getErrorMessage } from '../utils/format.js';

// Sign-up with role selection. Receivers are told clearly that an
// admin must verify them before they can claim food.
export default function Register() {
  const [form, setForm] = useState({
    name: '',
    email: '',
    password: '',
    phone: '',
    role: 'DONOR',
    organisation: '',
    area: '',
  });
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const { loginWith } = useAuth();
  const navigate = useNavigate();

  function update(field, value) {
    setForm({ ...form, [field]: value });
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const auth = await register({
        ...form,
        email: form.email.trim(),
        organisation: form.organisation.trim() || null,
        area: form.area || null,
      });
      loginWith(auth);
      navigate(auth.role === 'DONOR' ? '/create' : '/browse');
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <main className="page page-narrow">
      <div className="page-head">
        <span className="eyebrow">Join FoodSetu</span>
        <h1>Create your account</h1>
        <p className="muted">Two minutes to set up. Choose how you will use FoodSetu:</p>
      </div>

      <div className="role-toggle" role="group" aria-label="Account type">
        <button
          type="button"
          className={form.role === 'DONOR' ? 'role-option selected' : 'role-option'}
          onClick={() => update('role', 'DONOR')}
        >
          <strong>I have surplus food</strong>
          <span>Hotel, hostel, PG, caterer or individual</span>
        </button>
        <button
          type="button"
          className={form.role === 'RECEIVER' ? 'role-option selected' : 'role-option'}
          onClick={() => update('role', 'RECEIVER')}
        >
          <strong>We collect food</strong>
          <span>NGO, community kitchen, shelter</span>
        </button>
      </div>

      {form.role === 'RECEIVER' && (
        <p className="alert alert-info">
          Receiver accounts are verified by our admin before claiming is
          enabled. You can browse food immediately after registering.
        </p>
      )}

      <form className="form card form-card" onSubmit={handleSubmit}>
        <label>
          Your name
          <input required value={form.name}
                 onChange={(e) => update('name', e.target.value)} />
        </label>
        <label>
          Organisation name
          <input value={form.organisation}
                 onChange={(e) => update('organisation', e.target.value)}
                 placeholder="e.g. Sunrise Hostel / Annapurna Trust" />
        </label>
        <label>
          Email
          <input type="email" required value={form.email}
                 onChange={(e) => update('email', e.target.value)} />
        </label>
        <label>
          Phone
          <input required value={form.phone} maxLength={15}
                 onChange={(e) => update('phone', e.target.value)}
                 placeholder="10-digit mobile number" />
        </label>
        <label>
          Area
          <select value={form.area} onChange={(e) => update('area', e.target.value)}>
            <option value="">Select area</option>
            {AREAS.map((area) => (
              <option key={area} value={area}>{area}</option>
            ))}
          </select>
        </label>
        <label>
          Password (min. 6 characters)
          <input type="password" required minLength={6} value={form.password}
                 onChange={(e) => update('password', e.target.value)} />
        </label>
        {error && <p className="alert alert-error">{error}</p>}
        <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
          {submitting ? 'Creating account…' : 'Register'}
        </button>
        <p className="muted center">
          Already registered? <Link to="/login">Login</Link>
        </p>
      </form>
    </main>
  );
}
