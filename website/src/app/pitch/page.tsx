import React from "react";
import Link from "next/link";
import { ArrowRight, CheckCircle2, Flame, ShieldAlert, TrendingUp } from "lucide-react";
import { Navbar } from "@/components/Navbar";
import { Footer } from "@/components/Footer";
import { InstallAppButton } from "@/components/InstallAppContext";
import { REVENUE_LEVERS } from "@/data/pocketdexData";
import {
  AlertBell3DIcon,
  Joystick3DIcon,
  Shield3DIcon,
  Trophy3DIcon,
} from "@/components/Icons3D";

export default function PitchPage() {
  return (
    <main className="overflow-hidden">
      <Navbar />

      {/* Investor Pitch Hero */}
      <section className="radar-rings border-b border-slate-100 px-6 pt-12 pb-14 sm:px-10 lg:px-14">
        <div className="mx-auto max-w-4xl">
          <span className="inline-flex items-center gap-2 rounded-full bg-violet-100 px-3.5 py-1 text-xs font-bold text-violet-800">
            <TrendingUp className="h-3.5 w-3.5" />
            Investor Thesis &amp; Solana Mobile Hackathon Pitch
          </span>
          <h1 className="mt-4 font-display text-4xl font-extrabold tracking-tight text-ink sm:text-6xl leading-[1.06]">
            Curing Mobile DEX Burnout with a{" "}
            <span className="bg-gradient-to-r from-[#6D28D9] to-[#7C3AED] bg-clip-text text-transparent">
              Gamified Handheld Console
            </span>
          </h1>
          <p className="mt-5 text-base leading-relaxed text-slate-600 sm:text-lg">
            Decentralized exchanges solved on-chain liquidity—but failed mobile ergonomics. PocketDEX removes browser DEX complexity by turning any Android or Solana Seeker phone into a dopamine-calibrated trading console engineered for fast execution, daily retention, and zero burnout.
          </p>

          <div className="mt-8 grid grid-cols-2 gap-4 sm:grid-cols-4">
            {[
              { label: "Execution Target", value: "< 5 sec" },
              { label: "CoinGecko Feeds", value: "8 Endpoints" },
              { label: "Bundled API Keys", value: "0 Secrets" },
              { label: "Native Kotlin UI", value: "100% Pure" },
            ].map((stat) => (
              <div
                key={stat.label}
                className="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm"
              >
                <p className="font-display text-2xl font-black text-violet-700">
                  {stat.value}
                </p>
                <p className="mt-1 text-xs font-semibold text-slate-500">
                  {stat.label}
                </p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Problem vs Solution */}
      <section className="border-b border-slate-100 px-6 py-16 sm:px-10 lg:px-14">
        <div className="mx-auto max-w-5xl grid grid-cols-1 gap-6 md:grid-cols-2">
          {/* Problem Card */}
          <div className="rounded-[24px] border border-rose-200/80 bg-rose-50/50 p-7">
            <div className="flex items-center gap-2.5 text-rose-700">
              <ShieldAlert className="h-5 w-5" />
              <span className="font-mono text-xs font-bold uppercase tracking-wider">
                The Problem
              </span>
            </div>
            <h2 className="mt-3 font-display text-2xl font-extrabold text-ink">
              Why Traditional DEXs Burn Traders Out
            </h2>
            <ul className="mt-4 space-y-3 text-sm leading-relaxed text-slate-700">
              <li>
                <strong className="text-ink">Desktop UI Crammed on Glass:</strong> 40+ microscopic controls, Base58 mint strings, manual slippage math, and zero visual SL/TP guardrails intimidate beginners.
              </li>
              <li>
                <strong className="text-ink">The 4-Step Mobile Tax:</strong> Open wallet &rarr; launch browser &rarr; reload swap page &rarr; confirm blind transaction while a 20% candle escapes.
              </li>
              <li>
                <strong className="text-ink">Screen-Staring Exhaustion:</strong> Without native Android keyguard triggers, traders compulsively refresh charts 30 times a day until they churn.
              </li>
            </ul>
          </div>

          {/* Solution Card */}
          <div className="rounded-[24px] border border-emerald-200/80 bg-emerald-50/50 p-7">
            <div className="flex items-center gap-2.5 text-emerald-700">
              <Flame className="h-5 w-5" />
              <span className="font-mono text-xs font-bold uppercase tracking-wider">
                The PocketDEX Moat
              </span>
            </div>
            <h2 className="mt-3 font-display text-2xl font-extrabold text-ink">
              Why Gamified Console UX Wins Retention
            </h2>
            <ul className="mt-4 space-y-3 text-sm leading-relaxed text-slate-700">
              <li>
                <strong className="text-ink">Playful Muscle Memory:</strong> Tilting a 3D joystick (15s–1d) with AudioTrack PCM clicks &amp; haptics makes trading tactile, fast, and calm.
              </li>
              <li>
                <strong className="text-ink">Zero-Burnout Widget Loop:</strong> Lockscreen spike alerts (10%–40%) &amp; 4×2 widgets sleep until volatility strikes, then launch 1-tap MWA Fast Trade.
              </li>
              <li>
                <strong className="text-ink">Quest Guard + Habit Loops:</strong> Blocks over-sized orders with 1-tap SOL &rarr; USDC swaps, while Leaderboards &amp; SPL Memo Milestones reward discipline.
              </li>
            </ul>
          </div>
        </div>
      </section>

      {/* 4-Lever Business Model */}
      <section className="border-b border-slate-100 px-6 py-16 sm:px-10 lg:px-14">
        <div className="mx-auto max-w-5xl">
          <div className="flex flex-col justify-between gap-4 md:flex-row md:items-end">
            <div>
              <h2 className="font-display text-3xl font-extrabold tracking-tight text-ink sm:text-4xl">
                Unit Economics &amp; Defensible Moat
              </h2>
              <p className="mt-2 text-sm text-slate-600">
                Four compounding revenue and hardware-lock levers built directly onto Solana Mobile rails.
              </p>
            </div>
            <div className="flex items-center gap-2">
              <Joystick3DIcon className="h-9 w-9" />
              <Trophy3DIcon className="h-9 w-9" />
              <AlertBell3DIcon className="h-9 w-9" />
              <Shield3DIcon className="h-9 w-9" />
            </div>
          </div>

          <div className="mt-8 grid grid-cols-1 gap-5 md:grid-cols-2">
            {REVENUE_LEVERS.map((lever) => (
              <div
                key={lever.id}
                className="rounded-[24px] border border-slate-200 bg-slate-50/70 p-6"
              >
                <div className="flex items-center justify-between">
                  <h3 className="font-display text-lg font-extrabold text-ink">
                    {lever.title}
                  </h3>
                  <span className="rounded-full bg-violet-600 px-3 py-1 font-mono text-xs font-bold text-white">
                    {lever.metric}
                  </span>
                </div>
                <p className="mt-3 text-sm leading-relaxed text-slate-600">
                  {lever.mechanism}
                </p>
                <p className="mt-3 border-t border-slate-200/70 pt-3 text-xs font-semibold text-emerald-700">
                  Moat: {lever.moat}
                </p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Judge Rubric Compliance & Devnet/Mainnet Matrix */}
      <section className="px-6 py-16 sm:px-10 lg:px-14">
        <div className="mx-auto max-w-5xl">
          <h2 className="font-display text-3xl font-extrabold tracking-tight text-ink sm:text-4xl">
            Hackathon Execution &amp; Dual-Cluster Verification
          </h2>

          <div className="mt-6 overflow-x-auto rounded-2xl border border-slate-200">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-50 text-xs font-bold uppercase tracking-wider text-slate-500">
                <tr>
                  <th className="px-5 py-3.5">Capability</th>
                  <th className="px-5 py-3.5">Solana Devnet</th>
                  <th className="px-5 py-3.5">Solana Mainnet-Beta</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 bg-white text-slate-700">
                <tr>
                  <td className="px-5 py-3.5 font-semibold text-ink">Wallet Signing (MWA 2.1.1)</td>
                  <td className="px-5 py-3.5">Full Seeker / Phantom signing</td>
                  <td className="px-5 py-3.5">Full Seeker / Phantom signing</td>
                </tr>
                <tr>
                  <td className="px-5 py-3.5 font-semibold text-ink">SOL Funding</td>
                  <td className="px-5 py-3.5">Built-in 1 SOL Devnet Airdrop</td>
                  <td className="px-5 py-3.5">Real mobile wallet SOL balance</td>
                </tr>
                <tr>
                  <td className="px-5 py-3.5 font-semibold text-ink">Single &amp; Bulk Baskets</td>
                  <td className="px-5 py-3.5">SPL Memo + ComputeBudget receipts</td>
                  <td className="px-5 py-3.5">Jupiter v6 atomic single &amp; multi-leg swaps</td>
                </tr>
                <tr>
                  <td className="px-5 py-3.5 font-semibold text-ink">SOL &rarr; USDC Liquidity</td>
                  <td className="px-5 py-3.5">Circle Devnet USDC Faucet helper</td>
                  <td className="px-5 py-3.5">In-app Convert SOL &rarr; USDC swap sheet</td>
                </tr>
              </tbody>
            </table>
          </div>

          <div className="mt-8 grid grid-cols-1 gap-4 sm:grid-cols-3">
            {[
              "Zero WebViews / Zero Bubblewrap PWAs",
              "Zero CoinGecko API Keys Inside APK",
              "Installable APK Ready in 1 Click",
            ].map((badge) => (
              <div
                key={badge}
                className="flex items-center gap-2.5 rounded-2xl border border-emerald-200 bg-emerald-50/70 px-4 py-3 text-xs font-bold text-emerald-900"
              >
                <CheckCircle2 className="h-4 w-4 shrink-0 text-emerald-600" />
                <span>{badge}</span>
              </div>
            ))}
          </div>

          <div className="mt-10 flex flex-wrap items-center gap-4">
            <InstallAppButton label="Install App Now" source="pitch-bottom" variant="dark" />
            <Link
              href="/contacts"
              className="inline-flex items-center gap-1.5 rounded-full border border-slate-200 px-6 py-3 text-sm font-semibold text-ink transition hover:border-violet-300"
            >
              Contact Founders / Judges
              <ArrowRight className="h-4 w-4 text-violet-600" />
            </Link>
          </div>
        </div>
      </section>

      <Footer />
    </main>
  );
}
