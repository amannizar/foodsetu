// Coloured pill for listing/claim status, e.g. AVAILABLE, CLAIMED.
export default function StatusBadge({ status }) {
  const className = `badge badge-${String(status).toLowerCase().replace('_', '-')}`;
  return <span className={className}>{status.replace('_', ' ')}</span>;
}
