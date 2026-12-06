import React from "react";

interface IconProps {
  className?: string;
}

/** 3D Volumetric Console Lightning Chip Emblem */
export function Logo3DIcon({ className = "w-10 h-10" }: IconProps) {
  return (
    <svg viewBox="0 0 64 64" fill="none" className={className} aria-hidden="true">
      <defs>
        <linearGradient id="l3d_bg" x1="6" y1="4" x2="58" y2="60" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#9333EA" />
          <stop offset="55%" stopColor="#6D28D9" />
          <stop offset="100%" stopColor="#3B0764" />
        </linearGradient>
        <linearGradient id="l3d_bolt" x1="22" y1="14" x2="42" y2="52" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#FEF08A" />
          <stop offset="55%" stopColor="#F59E0B" />
          <stop offset="100%" stopColor="#D97706" />
        </linearGradient>
        <filter id="l3d_shadow" x="-10%" y="-10%" width="125%" height="130%">
          <feDropShadow dx="0" dy="4" stdDeviation="3" floodColor="#1E1B4B" floodOpacity="0.45" />
        </filter>
      </defs>
      <rect x="6" y="8" width="52" height="50" rx="16" fill="#2E1065" />
      <rect x="6" y="4" width="52" height="50" rx="16" fill="url(#l3d_bg)" />
      <rect x="7.5" y="5.5" width="49" height="47" rx="14.5" stroke="rgba(255,255,255,0.32)" strokeWidth="1.5" />
      <ellipse cx="22" cy="14" rx="14" ry="5" fill="rgba(255,255,255,0.22)" />
      <path
        d="M36 14L21 33H32L28 48L43 28H32L36 14Z"
        fill="url(#l3d_bolt)"
        filter="url(#l3d_shadow)"
      />
      <path d="M36 14L21 33H25L35.2 19L36 14Z" fill="rgba(255,255,255,0.45)" />
    </svg>
  );
}

/** 3D Volumetric Arcade Joystick Icon */
export function Joystick3DIcon({ className = "w-12 h-12" }: IconProps) {
  return (
    <svg viewBox="0 0 64 64" fill="none" className={className} aria-hidden="true">
      <defs>
        <radialGradient id="joy_ball" cx="35%" cy="30%" r="70%">
          <stop offset="0%" stopColor="#FDA4AF" />
          <stop offset="45%" stopColor="#EF4444" />
          <stop offset="100%" stopColor="#991B1B" />
        </radialGradient>
        <linearGradient id="joy_base" x1="12" y1="36" x2="52" y2="56" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#334155" />
          <stop offset="100%" stopColor="#0F172A" />
        </linearGradient>
        <linearGradient id="joy_shaft" x1="28" y1="24" x2="36" y2="42" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#E2E8F0" />
          <stop offset="100%" stopColor="#64748B" />
        </linearGradient>
      </defs>
      <ellipse cx="32" cy="51" rx="22" ry="8" fill="#090D16" />
      <ellipse cx="32" cy="46" rx="22" ry="9" fill="url(#joy_base)" stroke="rgba(255,255,255,0.18)" strokeWidth="1.5" />
      <ellipse cx="32" cy="45" rx="12" ry="4.5" fill="#1E293B" />
      <rect x="29" y="25" width="6" height="20" rx="3" fill="url(#joy_shaft)" />
      <circle cx="32" cy="21" r="12" fill="url(#joy_ball)" />
      <ellipse cx="27.5" cy="16.5" rx="4" ry="2.6" transform="rotate(-25 27.5 16.5)" fill="rgba(255,255,255,0.55)" />
    </svg>
  );
}

/** 3D Non-Custodial Hardware Vault Shield */
export function Shield3DIcon({ className = "w-12 h-12" }: IconProps) {
  return (
    <svg viewBox="0 0 64 64" fill="none" className={className} aria-hidden="true">
      <defs>
        <linearGradient id="sh3d_body" x1="12" y1="8" x2="52" y2="56" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#34D399" />
          <stop offset="55%" stopColor="#059669" />
          <stop offset="100%" stopColor="#064E3B" />
        </linearGradient>
        <linearGradient id="sh3d_rim" x1="32" y1="6" x2="32" y2="58" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#A7F3D0" />
          <stop offset="100%" stopColor="#047857" />
        </linearGradient>
      </defs>
      <path d="M32 8L52 16V32C52 44.5 42.8 54 32 58C21.2 54 12 44.5 12 32V16L32 8Z" fill="#022C22" transform="translate(0 3)" />
      <path d="M32 6L52 14V30C52 42.5 42.8 52 32 56C21.2 52 12 42.5 12 30V14L32 6Z" fill="url(#sh3d_body)" stroke="url(#sh3d_rim)" strokeWidth="1.5" />
      <path d="M32 6L12 14V30C12 42.5 21.2 52 32 56V6Z" fill="rgba(255,255,255,0.14)" />
      <path d="M24 31L29.5 36.5L41 24.5" stroke="#ECFDF5" strokeWidth="4.2" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

/** 3D Volatility Alert Bell */
export function AlertBell3DIcon({ className = "w-12 h-12" }: IconProps) {
  return (
    <svg viewBox="0 0 64 64" fill="none" className={className} aria-hidden="true">
      <defs>
        <linearGradient id="bell3d_gold" x1="18" y1="10" x2="48" y2="48" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#FDE047" />
          <stop offset="55%" stopColor="#F59E0B" />
          <stop offset="100%" stopColor="#B45309" />
        </linearGradient>
        <radialGradient id="bell3d_dot" cx="35%" cy="30%" r="70%">
          <stop offset="0%" stopColor="#FCA5A5" />
          <stop offset="100%" stopColor="#DC2626" />
        </radialGradient>
      </defs>
      <circle cx="32" cy="51" r="6" fill="#92400E" />
      <path d="M16 42C16 25 21 15 32 15C43 15 48 25 48 42L52 47H12L16 42Z" fill="#78350F" transform="translate(0 2.5)" />
      <path d="M16 40C16 23 21 13 32 13C43 13 48 23 48 40L52 45H12L16 40Z" fill="url(#bell3d_gold)" stroke="rgba(255,255,255,0.4)" strokeWidth="1.2" />
      <circle cx="32" cy="11" r="4" fill="#FBBF24" />
      <ellipse cx="26" cy="24" rx="3.2" ry="7" transform="rotate(14 26 24)" fill="rgba(255,255,255,0.42)" />
      <circle cx="48" cy="17" r="7.5" fill="url(#bell3d_dot)" stroke="#FFFFFF" strokeWidth="2" />
    </svg>
  );
}

/** 3D Sector Basket Isometric Cubes */
export function Basket3DIcon({ className = "w-12 h-12" }: IconProps) {
  return (
    <svg viewBox="0 0 64 64" fill="none" className={className} aria-hidden="true">
      <defs>
        <linearGradient id="bk3d_top" x1="16" y1="10" x2="48" y2="28" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#C4B5FD" />
          <stop offset="100%" stopColor="#8B5CF6" />
        </linearGradient>
        <linearGradient id="bk3d_left" x1="14" y1="24" x2="32" y2="54" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#7C3AED" />
          <stop offset="100%" stopColor="#4C1D95" />
        </linearGradient>
        <linearGradient id="bk3d_right" x1="32" y1="24" x2="50" y2="54" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#5B21B6" />
          <stop offset="100%" stopColor="#2E1065" />
        </linearGradient>
      </defs>
      <path d="M32 11L50 21V43L32 53L14 43V21L32 11Z" fill="#1E1B4B" transform="translate(0 3)" />
      <path d="M32 9L50 19L32 29L14 19L32 9Z" fill="url(#bk3d_top)" />
      <path d="M14 19L32 29V51L14 41V19Z" fill="url(#bk3d_left)" />
      <path d="M50 19L32 29V51L50 41V19Z" fill="url(#bk3d_right)" />
      <path d="M23 14L41 24" stroke="rgba(255,255,255,0.45)" strokeWidth="2" strokeLinecap="round" />
      <circle cx="48" cy="18" r="6" fill="#00D084" stroke="#FFFFFF" strokeWidth="2" />
    </svg>
  );
}

/** 3D Ranks Leaderboard Trophy */
export function Trophy3DIcon({ className = "w-12 h-12" }: IconProps) {
  return (
    <svg viewBox="0 0 64 64" fill="none" className={className} aria-hidden="true">
      <defs>
        <linearGradient id="tr3d_cup" x1="18" y1="10" x2="46" y2="42" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#FEF08A" />
          <stop offset="50%" stopColor="#F59E0B" />
          <stop offset="100%" stopColor="#B45309" />
        </linearGradient>
      </defs>
      <rect x="20" y="48" width="24" height="8" rx="3" fill="#78350F" />
      <rect x="22" y="46" width="20" height="6" rx="2" fill="#FBBF24" />
      <rect x="29" y="36" width="6" height="12" fill="#D97706" />
      <path d="M18 14H12C12 24 16 28 21 29" stroke="#F59E0B" strokeWidth="4" strokeLinecap="round" />
      <path d="M46 14H52C52 24 48 28 43 29" stroke="#D97706" strokeWidth="4" strokeLinecap="round" />
      <path d="M18 10H46V24C46 32.5 39.7 38 32 38C24.3 38 18 32.5 18 24V10Z" fill="url(#tr3d_cup)" stroke="rgba(255,255,255,0.4)" strokeWidth="1.2" />
      <ellipse cx="26" cy="20" rx="3" ry="6.5" fill="rgba(255,255,255,0.42)" />
    </svg>
  );
}

/** 3D Android APK Download Badge */
export function Android3DIcon({ className = "w-6 h-6" }: IconProps) {
  return (
    <svg viewBox="0 0 32 32" fill="none" className={className} aria-hidden="true">
      <defs>
        <linearGradient id="and3d" x1="6" y1="8" x2="26" y2="26" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#6EE7B7" />
          <stop offset="60%" stopColor="#00D084" />
          <stop offset="100%" stopColor="#047857" />
        </linearGradient>
      </defs>
      <path d="M10.5 9L8 5.5" stroke="#6EE7B7" strokeWidth="2.2" strokeLinecap="round" />
      <path d="M21.5 9L24 5.5" stroke="#6EE7B7" strokeWidth="2.2" strokeLinecap="round" />
      <path d="M6 19C6 12.9 10.5 8.5 16 8.5C21.5 8.5 26 12.9 26 19V22.5C26 23.9 24.9 25 23.5 25H8.5C7.1 25 6 23.9 6 22.5V19Z" fill="url(#and3d)" />
      <circle cx="12" cy="16.5" r="1.7" fill="#064E3B" />
      <circle cx="20" cy="16.5" r="1.7" fill="#064E3B" />
      <ellipse cx="16" cy="11.5" rx="5.5" ry="1.8" fill="rgba(255,255,255,0.35)" />
    </svg>
  );
}
