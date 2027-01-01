import { useEffect, useState } from 'react';
import { timeLeft } from '../utils/format.js';
import { ClockIcon } from './Icons.jsx';

// Live "expires in" countdown. Re-renders every 30 seconds and
// turns red when under 30 minutes remain.
export default function CountdownTimer({ expiresAt }) {
  const [now, setNow] = useState(() => new Date());

  useEffect(() => {
    const timer = setInterval(() => setNow(new Date()), 30000);
    return () => clearInterval(timer);
  }, []);

  const { text, urgent } = timeLeft(expiresAt, now);
  // Colour scale: green normally, amber under 2 hours, red under 30 min.
  const minutesLeft = (new Date(expiresAt).getTime() - now.getTime()) / 60000;
  const level = urgent ? 'countdown-urgent' : minutesLeft < 120 ? 'countdown-warning' : '';
  return (
    <span className={`countdown ${level}`.trim()}>
      <ClockIcon />
      {text}
    </span>
  );
}
