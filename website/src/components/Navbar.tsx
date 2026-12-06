"use client";

import React, { useState } from "react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { Menu, X } from "lucide-react";
import { Logo3DIcon } from "./Icons3D";
import { InstallAppButton } from "./InstallAppContext";

const NAV_LINKS = [
  { href: "/features", label: "Features" },
  { href: "/pitch", label: "Investor Pitch" },
  { href: "/testimonials", label: "Testimonials" },
  { href: "/about", label: "About" },
  { href: "/contacts", label: "Contacts" },
];

export function Navbar() {
  const pathname = usePathname();
  const [mobileOpen, setMobileOpen] = useState(false);

  return (
    <header className="relative z-30 w-full border-b border-slate-100 px-5 py-4 sm:px-8 lg:px-12">
      <div className="flex items-center justify-between gap-4">
        {/* Left Brand Mark */}
        <Link
          href="/"
          className="group inline-flex items-center gap-2.5 rounded-full py-1 pr-2 transition hover:opacity-90"
        >
          <Logo3DIcon className="h-9 w-9 transition-transform duration-200 group-hover:scale-105" />
          <div className="flex flex-col">
            <span className="font-display text-lg font-extrabold tracking-tight text-ink leading-none">
              PocketDEX
            </span>
            <span className="text-[10px] font-semibold uppercase tracking-widest text-violet-600 mt-0.5">
              Solana Mobile
            </span>
          </div>
        </Link>

        {/* Center Navigation Links (mirrors video top bar) */}
        <nav className="hidden items-center gap-1 md:flex" aria-label="Primary Navigation">
          {NAV_LINKS.map((item) => {
            const active = pathname === item.href;
            return (
              <Link
                key={item.href}
                href={item.href}
                className={`rounded-full px-4 py-2 text-sm font-medium transition ${
                  active
                    ? "bg-violet-50 font-semibold text-violet-700"
                    : "text-slate-600 hover:bg-slate-50 hover:text-ink"
                }`}
              >
                {item.label}
              </Link>
            );
          })}
        </nav>

        {/* Right Install App CTA */}
        <div className="hidden items-center gap-3 md:flex">
          <InstallAppButton
            label="Install App Now"
            source="navbar"
            variant="outline"
            className="!px-5 !py-2.5 !text-xs border-slate-200 shadow-sm"
          />
        </div>

        {/* Mobile Hamburger */}
        <button
          type="button"
          onClick={() => setMobileOpen((prev) => !prev)}
          className="inline-flex h-10 w-10 items-center justify-center rounded-xl border border-slate-200 text-ink transition hover:bg-slate-50 md:hidden"
          aria-label="Toggle navigation menu"
          aria-expanded={mobileOpen}
        >
          {mobileOpen ? <X className="h-5 w-5" /> : <Menu className="h-5 w-5" />}
        </button>
      </div>

      {/* Mobile Drawer */}
      {mobileOpen && (
        <div className="mt-4 rounded-2xl border border-slate-100 bg-slate-50/90 p-4 md:hidden">
          <nav className="flex flex-col gap-1.5">
            <Link
              href="/"
              onClick={() => setMobileOpen(false)}
              className={`rounded-xl px-3.5 py-2.5 text-sm font-medium ${
                pathname === "/"
                  ? "bg-violet-100 font-semibold text-violet-800"
                  : "text-slate-700 hover:bg-white"
              }`}
            >
              Home
            </Link>
            {NAV_LINKS.map((item) => (
              <Link
                key={item.href}
                href={item.href}
                onClick={() => setMobileOpen(false)}
                className={`rounded-xl px-3.5 py-2.5 text-sm font-medium ${
                  pathname === item.href
                    ? "bg-violet-100 font-semibold text-violet-800"
                    : "text-slate-700 hover:bg-white"
                }`}
              >
                {item.label}
              </Link>
            ))}
          </nav>
          <div className="mt-3 pt-3 border-t border-slate-200/70">
            <InstallAppButton
              label="Install App Now"
              source="mobile-menu"
              variant="violet"
              className="w-full"
            />
          </div>
        </div>
      )}
    </header>
  );
}
