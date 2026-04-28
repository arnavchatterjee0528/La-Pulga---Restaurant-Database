// Decorative SVG elements for restaurant theme

export function DecorativeLeaf({ className = "" }: { className?: string }) {
  return (
    <svg
      viewBox="0 0 24 24"
      fill="none"
      className={className}
      xmlns="http://www.w3.org/2000/svg"
    >
      <path
        d="M12 2C6.5 2 2 6.5 2 12s4.5 10 10 10c5 0 9-4 9-9 0-6-4-11-9-11zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8c4 0 7 3.5 7 9 0 4.5-3.5 7-7 7z"
        fill="currentColor"
        opacity="0.2"
      />
      <path
        d="M12 4c-3.5 0-6 2.5-6 6 0 2.5 1.5 4.5 3.5 5.5L12 4z"
        fill="currentColor"
        opacity="0.4"
      />
      <path
        d="M12 4c3.5 0 6 2.5 6 6 0 2.5-1.5 4.5-3.5 5.5L12 4z"
        fill="currentColor"
        opacity="0.3"
      />
    </svg>
  );
}

export function DecorativeFork({ className = "" }: { className?: string }) {
  return (
    <svg
      viewBox="0 0 24 24"
      fill="none"
      className={className}
      xmlns="http://www.w3.org/2000/svg"
    >
      <path
        d="M6 2v7c0 1.1.9 2 2 2h1v11h2V11h1c1.1 0 2-.9 2-2V2h-2v7h-1V2h-2v7H8V2H6z"
        fill="currentColor"
      />
    </svg>
  );
}

export function DecorativeKnife({ className = "" }: { className?: string }) {
  return (
    <svg
      viewBox="0 0 24 24"
      fill="none"
      className={className}
      xmlns="http://www.w3.org/2000/svg"
    >
      <path
        d="M16 2l-6 14h2v6h2v-6h2L16 2z"
        fill="currentColor"
      />
    </svg>
  );
}

export function DecorativePlate({ className = "" }: { className?: string }) {
  return (
    <svg
      viewBox="0 0 24 24"
      fill="none"
      className={className}
      xmlns="http://www.w3.org/2000/svg"
    >
      <circle cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="1.5" fill="none" />
      <circle cx="12" cy="12" r="6" stroke="currentColor" strokeWidth="1" fill="none" opacity="0.3" />
      <circle cx="12" cy="12" r="3" fill="currentColor" opacity="0.1" />
    </svg>
  );
}
