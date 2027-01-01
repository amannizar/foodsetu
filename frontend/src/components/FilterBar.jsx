import { AREAS, FOOD_TYPES } from '../constants.js';

// Browse filters: area, food type, minimum servings.
// Controlled component - BrowseListings owns the state.
export default function FilterBar({ filters, onChange }) {
  function update(field, value) {
    onChange({ ...filters, [field]: value });
  }

  return (
    <div className="filter-bar">
      <label>
        Area
        <select value={filters.area} onChange={(e) => update('area', e.target.value)}>
          <option value="">All areas</option>
          {AREAS.map((area) => (
            <option key={area} value={area}>{area}</option>
          ))}
        </select>
      </label>

      <label>
        Food type
        <select value={filters.type} onChange={(e) => update('type', e.target.value)}>
          <option value="">All types</option>
          {FOOD_TYPES.map((t) => (
            <option key={t.value} value={t.value}>{t.label}</option>
          ))}
        </select>
      </label>

      <label>
        Min. servings
        <input
          type="number"
          min="1"
          placeholder="e.g. 30"
          value={filters.minServings}
          onChange={(e) => update('minServings', e.target.value)}
        />
      </label>
    </div>
  );
}
