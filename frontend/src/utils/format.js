// Small formatting helpers shared across pages.

/** "29 Dec, 4:30 PM" */
export function formatDateTime(value) {
  if (!value) return '-';
  const date = new Date(value);
  return date.toLocaleString('en-IN', {
    day: 'numeric',
    month: 'short',
    hour: 'numeric',
    minute: '2-digit',
    hour12: true,
  });
}

/**
 * Human countdown until expiry: "2h 15m left", "45m left", "Expired".
 * Returns { text, urgent } where urgent = under 30 minutes (shown red).
 */
export function timeLeft(expiresAt, now = new Date()) {
  const diffMs = new Date(expiresAt).getTime() - now.getTime();
  if (diffMs <= 0) {
    return { text: 'Expired', urgent: true, expired: true };
  }
  const totalMinutes = Math.floor(diffMs / 60000);
  const hours = Math.floor(totalMinutes / 60);
  const minutes = totalMinutes % 60;
  const text = hours > 0 ? `${hours}h ${minutes}m left` : `${minutes}m left`;
  return { text, urgent: totalMinutes < 30, expired: false };
}

/**
 * Extracts the backend's { error: "..." } message from an Axios error,
 * with friendly fallbacks for network problems (e.g. Render cold start).
 */
export function getErrorMessage(error) {
  if (error?.response?.data?.error) {
    return error.response.data.error;
  }
  if (error?.code === 'ERR_NETWORK' || !error?.response) {
    return 'Cannot reach the server. It may be waking up (free hosting sleeps when idle) — please wait a few seconds and try again.';
  }
  return 'Something went wrong. Please try again.';
}

/** Converts a Date to the value a <input type="datetime-local"> expects. */
export function toDateTimeLocalValue(date) {
  const pad = (n) => String(n).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}` +
    `T${pad(date.getHours())}:${pad(date.getMinutes())}`;
}
