// Small hand-written inline SVG icons (stroke style, currentColor).
// No icon library and no external files, so the UI works offline
// and every icon is easy to explain in an interview.

function baseProps() {
  return {
    viewBox: '0 0 24 24',
    fill: 'none',
    stroke: 'currentColor',
    strokeWidth: 2,
    strokeLinecap: 'round',
    strokeLinejoin: 'round',
    'aria-hidden': true,
    focusable: false,
  };
}

// Logo mark: a leaf resting on a bridge arc ("setu" = bridge).
export function LogoMark() {
  return (
    <svg {...baseProps()}>
      <path d="M12 3c3.2 1.8 5 4.6 5 8.2 0 2.4-1.4 4-3.4 4.4C11 15.9 9.4 13.7 9.4 10.6 9.4 7.4 10.5 4.8 12 3Z" fill="currentColor" stroke="none" opacity="0.95" />
      <path d="M3 19.5c3-2.6 6-3.9 9-3.9s6 1.3 9 3.9" />
      <path d="M6.5 17.8v2.2M12 16.4v3.1M17.5 17.8v2.2" />
    </svg>
  );
}

export function PinIcon() {
  return (
    <svg {...baseProps()}>
      <path d="M12 21s-7-5.6-7-11a7 7 0 1 1 14 0c0 5.4-7 11-7 11Z" />
      <circle cx="12" cy="10" r="2.8" />
    </svg>
  );
}

export function ServingsIcon() {
  return (
    <svg {...baseProps()}>
      <path d="M4 17h16" />
      <path d="M5.5 17a6.5 6.5 0 0 1 13 0" />
      <path d="M12 7.5V6M10 6h4" />
      <path d="M3 20.5h18" />
    </svg>
  );
}

export function ClockIcon() {
  return (
    <svg {...baseProps()}>
      <circle cx="12" cy="12" r="8.5" />
      <path d="M12 7.5V12l3 2" />
    </svg>
  );
}

export function BuildingIcon() {
  return (
    <svg {...baseProps()}>
      <path d="M5 21V5a2 2 0 0 1 2-2h6a2 2 0 0 1 2 2v16" />
      <path d="M15 10h2a2 2 0 0 1 2 2v9" />
      <path d="M3 21h18" />
      <path d="M8.5 7h3M8.5 11h3M8.5 15h3" />
    </svg>
  );
}

export function PhoneIcon() {
  return (
    <svg {...baseProps()}>
      <path d="M5 4h4l1.5 4.5L8 10a12 12 0 0 0 6 6l1.5-2.5L20 15v4a2 2 0 0 1-2.2 2A16.5 16.5 0 0 1 3 6.2 2 2 0 0 1 5 4Z" />
    </svg>
  );
}

export function CheckIcon() {
  return (
    <svg {...baseProps()} strokeWidth={2.6}>
      <path d="m4.5 12.5 5 5 10-11" />
    </svg>
  );
}

export function ShieldIcon() {
  return (
    <svg {...baseProps()}>
      <path d="M12 3 5 5.8v5.4c0 4.6 3 7.8 7 9.8 4-2 7-5.2 7-9.8V5.8L12 3Z" />
      <path d="m9 11.8 2.2 2.2L15.4 9.8" />
    </svg>
  );
}

export function BowlIcon() {
  return (
    <svg {...baseProps()}>
      <path d="M3.5 12h17a8.5 8.5 0 0 1-17 0Z" />
      <path d="M8 8.5c0-1.4 1.2-1.6 1.2-3M13 8.5c0-1.4 1.2-1.6 1.2-3" />
      <path d="M7 20.5h10" />
    </svg>
  );
}

export function MailIcon() {
  return (
    <svg {...baseProps()}>
      <rect x="3" y="5.5" width="18" height="13" rx="2" />
      <path d="m4 7 8 6 8-6" />
    </svg>
  );
}
