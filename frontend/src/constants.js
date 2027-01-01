// Fixed area list so filtering/search always works.
// Free-text areas ("Hebbal", "hebbal ", "Hebal") would break the filter.
export const AREAS = [
  'Hebbal',
  'Koramangala',
  'Whitefield',
  'Indiranagar',
  'Electronic City',
  'Yelahanka',
  'Peenya',
  'Majestic',
  'KR Puram',
  'Bannerghatta Road',
  'HSR Layout',
  'JP Nagar',
  'Malleshwaram',
  'Rajajinagar',
  'Sarjapur Road',
];

export const FOOD_TYPES = [
  { value: 'VEG', label: 'Veg' },
  { value: 'NON_VEG', label: 'Non-veg' },
  { value: 'EGG', label: 'Egg' },
];

export function foodTypeLabel(value) {
  const found = FOOD_TYPES.find((t) => t.value === value);
  return found ? found.label : value;
}
