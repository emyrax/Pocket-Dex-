"use client";

import React from "react";
import Link from "next/link";
import { ArrowUpRight, Github, ShieldCheck, Smartphone } from "lucide-react";
import { APK_GITHUB_RAW_URL, GITHUB_REPO_URL } from "@/data/pocketdexData";
import { InstallAppButton } from "./InstallAppContext";

export function Footer() {
  return (
    <footer className="relative w-full overflow-hidden border-t border-slate-200 bg-slate-50/70">
      <div className="mx-auto max-w-7xl px-6 pt-12 pb-8 sm:px-10 lg:px-12">
      {/* Top Contact Strip (matches video 00:20) */}
      <div className="flex flex-col justify-between gap-4 border-b border-slate-100 pb-8 md:flex-row md:items-center">
        <div>
          <p className="font-display text-2xl font-bold tracking-tight text-ink sm:text-3xl">
            Contact Us
          </p>
          <p className="mt-1 text-sm text-slate-500">
            Investor deck inquiries, Solana Mobile partnerships &amp; hackathon verification
          </p>
        </div>
        <a
          href="mailto:founders@pocketdex.app"
          className="font-display text-xl font-bold tracking-tight text-ink transition hover:text-amber-600 sm:text-3xl"
        >
          founders@pocketdex.app
        </a>
      </div>

      {/* Middle 4-Column Grid + Phone Download Mockup (matches video 00:20–00:21) */}
      <div className="mt-10 grid grid-cols-1 gap-10 md:grid-cols-12">
        <div className="md:col-span-2">
          <h3 className="text-xs font-bold uppercase tracking-wider text-slate-400">
            Sitemap
          </h3>
          <ul className="mt-4 space-y-2.5 text-sm font-medium text-neutral-600">
            <li>
              <Link href="/" className="transition hover:text-black">
                Home
              </Link>
            </li>
            <li>
              <Link href="/features" className="transition hover:text-black">
                Features
              </Link>
            </li>
            <li>
              <Link href="/pitch" className="transition hover:text-black">
                Investor Pitch
              </Link>
            </li>
            <li>
              <Link href="/testimonials" className="transition hover:text-black">
                Testimonials
              </Link>
            </li>
            <li>
              <Link href="/about" className="transition hover:text-black">
                About
              </Link>
            </li>
            <li>
              <Link href="/contacts" className="transition hover:text-black">
                Contacts
              </Link>
            </li>
          </ul>
        </div>

        <div className="md:col-span-3 space-y-6">
          <div>
            <h3 className="text-xs font-bold uppercase tracking-wider text-neutral-400">
              For Judges &amp; Investors
            </h3>
            <ul className="mt-3 space-y-2 text-sm font-medium text-neutral-600">
              <li>
                <a
                  href={GITHUB_REPO_URL}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="inline-flex items-center gap-1 transition hover:text-black"
                >
                  Source Repository
                  <ArrowUpRight className="h-3.5 w-3.5" />
                </a>
              </li>
              <li>
                <a
                  href={APK_GITHUB_RAW_URL}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="inline-flex items-center gap-1 transition hover:text-black"
                >
                  GitHub Raw APK Mirror
                  <ArrowUpRight className="h-3.5 w-3.5" />
                </a>
              </li>
            </ul>
          </div>
          <div>
            <h3 className="text-xs font-bold uppercase tracking-wider text-neutral-400">
              Security
            </h3>
            <p className="mt-2 flex items-center gap-1.5 text-xs leading-relaxed text-neutral-500">
              <ShieldCheck className="h-4 w-4 shrink-0 text-green-600" />
              Zero API keys in APK • Non-custodial Seeker MWA 2.1.1 signing
            </p>
          </div>
        </div>

        <div className="md:col-span-2">
          <h3 className="text-xs font-bold uppercase tracking-wider text-neutral-400">
            Ecosystem
          </h3>
          <div className="mt-4 flex items-center gap-2.5">
            <a
              href={GITHUB_REPO_URL}
              target="_blank"
              rel="noopener noreferrer"
              aria-label="PocketDEX GitHub Repository"
              className="flex h-10 w-10 items-center justify-center rounded-xl border border-neutral-200 bg-white text-ink transition hover:border-yellow-400 hover:bg-yellow-50 hover:text-black"
            >
              <Github className="h-4 w-4" />
            </a>
            <Link
              href="/pitch"
              aria-label="Solana Mobile Investor Pitch"
              className="flex h-10 w-10 items-center justify-center rounded-xl border border-neutral-200 bg-white text-ink transition hover:border-yellow-400 hover:bg-yellow-50 hover:text-black"
            >
              <Smartphone className="h-4 w-4" />
            </Link>
          </div>
        </div>

        {/* Right Mini App Download Showcase Card */}
        <div className="md:col-span-5">
          <div className="flex flex-col items-start justify-between gap-5 rounded-3xl border border-slate-200/80 bg-slate-50/70 p-5 sm:flex-row sm:items-center">
            <div className="space-y-3">
              <span className="inline-flex items-center gap-1.5 rounded-full bg-green-100 px-2.5 py-0.5 text-[11px] font-bold text-green-800">
                Android &amp; Solana Seeker
              </span>
              <p className="font-display text-lg font-bold leading-snug text-ink">
                PocketDEX ready
                <br />
                for instant install:
              </p>
              <InstallAppButton
                label="Install App Now"
                source="footer-card"
                variant="dark"
                className="!px-5 !py-2.5 !text-xs"
              />
            </div>

            <div className="relative mx-auto w-28 shrink-0 overflow-hidden rounded-[20px] border-[3px] border-slate-900 bg-slate-950 shadow-xl sm:mx-0">
              <img
                src="/images/screen_trading_deck.jpg"
                alt="PocketDEX mobile console screen"
                className="h-48 w-full object-cover object-top"
              />
            </div>
          </div>
        </div>
      </div>

      {/* Giant Editorial Brand Wordmark + Legal Row */}
      <div className="mt-12 flex flex-col justify-between gap-4 border-t border-slate-200/80 pt-8 md:flex-row md:items-end">
        <div className="flex items-center gap-4">
          <img
            src="/images/pocketdex-logo.jpg"
            alt="PocketDEX Logo"
            className="h-14 w-14 rounded-full object-cover ring-2 ring-yellow-400 shadow-md sm:h-16 sm:w-16"
          />
          <div className="font-display text-5xl font-black tracking-tighter text-ink sm:text-7xl lg:text-8xl leading-none">
            PocketDEX
          </div>
        </div>
        <div className="flex flex-wrap items-center gap-5 text-xs font-medium text-slate-500">
          <Link href="/about" className="hover:text-ink">
            CoinGecko Attribution
          </Link>
          <Link href="/pitch" className="hover:text-ink">
            Hackathon Compliance
          </Link>
          <span>© 2026 PocketDEX • Built natively for Solana Seeker</span>
        </div>
      </div>
      </div>
    </footer>
  );
}
