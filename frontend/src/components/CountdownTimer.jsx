import { useEffect, useState } from 'react';
import { timeLeft } from '../utils/format.js';

// Live "expires in" countdown. Re-renders every 30 seconds and
// turns red when under 30 minutes remain.
export default function CountdownTimer({ expiresAt }) {
  const [now, setNow] = useState(() => new Date());

  useEffect(() => {
    const timer = setInterval(() => setNow(new Date()), 30000);
    return () => clearInterval(timer);
  }, []);

  const { text, urgent } = timeLeft(expiresAt, now);
  return (
    <span className={urgent ? 'countdown countdown-urgent' : 'countdown'}>
      {text}
    </span>
  );
}
