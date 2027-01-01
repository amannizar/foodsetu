import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { createListing } from '../api/listingApi.js';
import { AREAS, FOOD_TYPES } from '../constants.js';
import { useAuth } from '../context/AuthContext.jsx';
import { getErrorMessage, toDateTimeLocalValue } from '../utils/format.js';

// Donor form: post surplus food. Defaults are set so the common case
// (prepared just now, safe for ~3 hours) needs almost no typing.
export default function CreateListing() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const now = new Date();

  const [form, setForm] = useState({
    foodName: '',
    foodType: 'VEG',
    servings: '',
    preparedAt: toDateTimeLocalValue(new Date(now.getTime() - 30 * 60000)),
    expiresAt: toDateTimeLocalValue(new Date(now.getTime() + 3 * 60 * 60000)),
    pickupArea: user?.area || '',
    pickupAddress: '',
    note: '',
  });
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  function update(field, value) {
    setForm({ ...form, [field]: value });
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError('');

    // Friendly client-side checks; the backend enforces the same rules.
    if (new Date(form.preparedAt) > new Date()) {
      setError('Prepared-at time cannot be in the future.');
      return;
    }
    if (new Date(form.expiresAt) <= new Date(form.preparedAt)) {
      setError('Expiry time must be after the prepared-at time.');
      return;
    }
    if (new Date(form.expiresAt) <= new Date()) {
      setError('Expiry time must be in the future.');
      return;
    }

    setSubmitting(true);
    try {
      await createListing({
        foodName: form.foodName.trim(),
        foodType: form.foodType,
        servings: Number(form.servings),
        preparedAt: form.preparedAt,
        expiresAt: form.expiresAt,
        pickupArea: form.pickupArea,
        pickupAddress: form.pickupAddress.trim(),
        note: form.note.trim() || null,
      });
      navigate('/my-listings');
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <main className="page page-narrow">
      <div className="page-head">
        <span className="eyebrow">Donor</span>
        <h1>Post surplus food</h1>
        <p className="muted">
          Verified NGOs nearby will see this immediately, most urgent first.
        </p>
      </div>

      <form className="form card form-card" onSubmit={handleSubmit}>
        <label>
          Food name
          <input required value={form.foodName}
                 onChange={(e) => update('foodName', e.target.value)}
                 placeholder="e.g. Veg Biryani + Raita" />
        </label>

        <div className="form-row">
          <label>
            Food type
            <select value={form.foodType}
                    onChange={(e) => update('foodType', e.target.value)}>
              {FOOD_TYPES.map((t) => (
                <option key={t.value} value={t.value}>{t.label}</option>
              ))}
            </select>
          </label>
          <label>
            Servings (1-5000)
            <input type="number" required min="1" max="5000" value={form.servings}
                   onChange={(e) => update('servings', e.target.value)}
                   placeholder="e.g. 60" />
          </label>
        </div>

        <div className="form-row">
          <label>
            Prepared at
            <input type="datetime-local" required value={form.preparedAt}
                   onChange={(e) => update('preparedAt', e.target.value)} />
          </label>
          <label>
            Safe until (expiry)
            <input type="datetime-local" required value={form.expiresAt}
                   onChange={(e) => update('expiresAt', e.target.value)} />
          </label>
        </div>

        <label>
          Pickup area
          <select required value={form.pickupArea}
                  onChange={(e) => update('pickupArea', e.target.value)}>
            <option value="">Select area</option>
            {AREAS.map((area) => (
              <option key={area} value={area}>{area}</option>
            ))}
          </select>
        </label>

        <label>
          Pickup address
          <input required value={form.pickupAddress}
                 onChange={(e) => update('pickupAddress', e.target.value)}
                 placeholder="Building, street, landmark" />
        </label>

        <label>
          Note (optional)
          <input value={form.note}
                 onChange={(e) => update('note', e.target.value)}
                 placeholder="e.g. Packed in steel containers, bring bags" />
        </label>

        {error && <p className="alert alert-error">{error}</p>}
        <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
          {submitting ? 'Posting…' : 'Post surplus food'}
        </button>
      </form>
    </main>
  );
}
