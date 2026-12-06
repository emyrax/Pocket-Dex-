import React from "react";
import Link from "next/link";
import { ArrowRight, Bell, CheckCircle2, Cpu, Smartphone } from "lucide-react";
import { Navbar } from "@/components/Navbar";
import { Footer } from "@/components/Footer";
import { InstallAppButton } from "@/components/InstallAppContext";
import { CategoryBasketSimulator } from "@/components/CategoryBasketSimulator";
import { APP_MODULES, LIVE_CONSOLE_SCREENS } from "@/data/pocketdexData";
import {
  AlertBell3DIcon,
  Joystick3DIcon,
  Shield3DIcon,
  Trophy3DIcon,
} from "@/components/Icons3D";

export default function FeaturesPage() {
  return (
    <main className="overflow-hidden">
      <Navbar />

      {/* Header */}
      <section className="radar-rings border-b border-slate-100 px-6 pt-12 pb-14 text-center sm:px-10 lg:px-14">
        <div className="mx-auto max-w-3xl">
          <span className="inline-flex items-center gap-2 rounded-full border border-yellow-400 bg-yellow-100 px-3.5 py-1 text-xs font-bold text-black">
            <Cpu className="h-3.5 w-3.5" />
            Complete Console Architecture
          </span>
          <h1 className="mt-4 font-display text-4xl font-extrabold tracking-tight text-ink sm:text-6xl leading-[1.06]">
            Every Tab Built for{" "}
            <span className="yellow-pill-glow inline-flex -rotate-1 items-center rounded-full px-5 py-1 text-black">
              Habit &amp; Speed
            </span>
          </h1>
          <p className="mt-5 text-base leading-relaxed text-neutral-600">
            Explore all 7 native Kotlin screens, Android Home &amp; Lockscreen Volatility Widgets, and 1-tap CategoryBasket bulk trading—purpose-built to replace cramped 40-tab browser DEXs.
          </p>

          <div className="mt-7 flex flex-wrap items-center justify-center gap-3">
            <InstallAppButton label="Install App Now" source="features-hero" variant="yellow" />
            <Link
              href="/pitch"
              className="inline-flex items-center gap-1.5 rounded-full border border-neutral-300 bg-white px-5 py-3 text-sm font-semibold text-ink transition hover:border-black"
            >
              Read Investor Pitch
              <ArrowRight className="h-4 w-4 text-green-600" />
            </Link>
          </div>
        </div>
      </section>

      {/* Interactive Bulk Trading Simulator */}
      <section className="mx-auto max-w-7xl border-b border-slate-100 px-6 py-14 sm:px-10 lg:px-12">
        <CategoryBasketSimulator />
      </section>

      {/* Live 8-Screen Android Console & Widgets Deep Dive */}
      <section className="mx-auto max-w-7xl border-b border-neutral-200 px-6 py-16 sm:px-10 lg:px-12">
        <div className="grid grid-cols-1 items-start gap-10 lg:grid-cols-12">
          <div className="lg:col-span-4 lg:sticky lg:top-24">
            <div className="inline-flex items-center gap-2 rounded-full border border-yellow-400 bg-yellow-100 px-3 py-1 text-xs font-bold text-black">
              <Bell className="h-3.5 w-3.5 text-red-600" />
              8 Live App &amp; Widget Captures
            </div>
            <h2 className="mt-4 font-display text-3xl font-extrabold tracking-tight text-ink sm:text-4xl leading-[1.12]">
              No more screen-staring burnout.
            </h2>
            <p className="mt-3 text-sm leading-relaxed text-neutral-600 sm:text-base">
              Instead of leaving charts open all day, PocketDEX polls CoinGecko&apos;s top gainers &amp; losers in the background and surfaces high-priority <span className="font-mono font-semibold text-ink">VISIBILITY_PUBLIC</span> notifications plus a native <span className="font-semibold text-ink">4×2 Home &amp; Lockscreen Widget</span> alongside 1-tap <span className="font-semibold text-ink">CategoryBaskets</span>.
            </p>

            <div className="mt-6 space-y-3.5">
              {[
                {
                  title: "1. Live CoinGecko Momentum Detection",
                  desc: "MarketRepository watches 24h movers against user-selected spike thresholds (10%, 15%, 25%, or 40%) and syncs snapshots into WidgetSnapshotStore.",
                },
                {
                  title: "2. Dual PendingIntent Deep-Links",
                  desc: "Tapping the widget card opens LockscreenAlert & Baskets; tapping FAST TRADE (MWA) locks onto the spiking pair and triggers Seeker Seed Vault authorization.",
                },
                {
                  title: "3. In-App 1-Tap Pinning & Sector Baskets",
                  desc: "Uses Android AppWidgetManager.requestPinAppWidget() directly inside LockscreenAlertScreen, paired with weighted CategoryBasket 1-tap multi-token swaps.",
                },
              ].map((step) => (
                <div
                  key={step.title}
                  className="rounded-2xl border border-neutral-200 bg-neutral-50 p-4"
                >
                  <p className="font-display text-sm font-bold text-ink">
                    {step.title}
                  </p>
                  <p className="mt-1 text-xs leading-relaxed text-neutral-600">
                    {step.desc}
                  </p>
                </div>
              ))}
            </div>
          </div>

          {/* Eight Real App & Widget Screenshots Grid with Write-Ups */}
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:col-span-8">
            {LIVE_CONSOLE_SCREENS.map((shot) => {
              const badgeStyles =
                shot.accent === "green"
                  ? "bg-green-100 text-green-800 border-green-300"
                  : shot.accent === "red"
                    ? "bg-red-100 text-red-700 border-red-300"
                    : shot.accent === "black"
                      ? "bg-[#0A0B14] text-yellow-400 border-black"
                      : "bg-yellow-300 text-black border-yellow-400";

              return (
                <article
                  key={shot.id}
                  className="flex flex-col rounded-[22px] border border-neutral-200 bg-neutral-50 p-4 text-left transition hover:border-black hover:bg-white hover:shadow-bento"
                >
                  <div className="overflow-hidden rounded-[18px] border-[3px] border-[#0A0B14] bg-black shadow-lg">
                    <img
                      src={shot.src}
                      alt={shot.title}
                      className="h-auto w-full object-cover"
                    />
                  </div>
                  <div className="mt-3">
                    <span
                      className={`inline-flex rounded-full border px-2.5 py-0.5 font-mono text-[10px] font-bold ${badgeStyles}`}
                    >
                      {shot.badge}
                    </span>
                  </div>
                  <h3 className="mt-2 font-display text-base font-extrabold text-ink">
                    {shot.title}
                  </h3>
                  <p className="font-mono text-[11px] font-bold text-green-700">
                    {shot.subtitle}
                  </p>
                  <p className="mt-1.5 text-xs leading-relaxed text-neutral-600">
                    {shot.writeUp}
                  </p>
                </article>
              );
            })}
          </div>
        </div>
      </section>

      {/* Complete 7-Screen App Tour */}
      <section className="mx-auto max-w-7xl px-6 py-16 sm:px-10 lg:px-12">
        <div className="flex flex-col justify-between gap-4 md:flex-row md:items-end">
          <div>
            <h2 className="font-display text-3xl font-extrabold tracking-tight text-ink sm:text-4xl">
              All 7 Console Modules &amp; Why Each Exists
            </h2>
            <p className="mt-2 max-w-2xl text-sm text-slate-600">
              Every screen has an explicit behavioral &amp; retention purpose—removing friction for newcomers while giving Seeker pros tactile muscle memory.
            </p>
          </div>
          <div className="flex items-center gap-2">
            <Joystick3DIcon className="h-9 w-9" />
            <Trophy3DIcon className="h-9 w-9" />
            <AlertBell3DIcon className="h-9 w-9" />
            <Shield3DIcon className="h-9 w-9" />
          </div>
        </div>

        <div className="mt-10 grid grid-cols-1 gap-5 md:grid-cols-2">
          {APP_MODULES.map((mod, i) => (
            <article
              key={mod.id}
              className="flex flex-col justify-between rounded-[24px] border border-neutral-200 bg-neutral-50/70 p-6 transition hover:border-yellow-400 hover:bg-white hover:shadow-bento"
            >
              <div>
                <div className="flex items-center justify-between gap-2">
                  <span className="inline-flex items-center gap-2 rounded-full bg-ink px-3 py-1 font-mono text-[11px] font-bold text-yellow-400">
                    0{i + 1} • {mod.tabName}
                  </span>
                  <span className="font-mono text-[11px] font-semibold text-green-700">
                    {mod.codeName}
                  </span>
                </div>

                <h3 className="mt-4 font-display text-xl font-extrabold text-ink">
                  {mod.tagline}
                </h3>

                <div className="mt-3 space-y-2.5 text-sm leading-relaxed text-neutral-600">
                  <p>
                    <span className="font-bold text-ink">What it does: </span>
                    {mod.whatItDoes}
                  </p>
                  <p>
                    <span className="font-bold text-red-600">Why it exists: </span>
                    {mod.whyItExists}
                  </p>
                </div>
              </div>

              <ul className="mt-5 space-y-1.5 border-t border-neutral-200 pt-4">
                {mod.highlights.map((hl) => (
                  <li
                    key={hl}
                    className="flex items-center gap-2 text-xs font-semibold text-neutral-700"
                  >
                    <CheckCircle2 className="h-3.5 w-3.5 shrink-0 text-green-600" />
                    <span>{hl}</span>
                  </li>
                ))}
              </ul>
            </article>
          ))}
        </div>

        <div className="mt-12 flex flex-col items-center justify-between gap-5 rounded-[28px] bg-[#0A0B14] p-8 text-white sm:flex-row">
          <div className="flex items-center gap-4">
            <img
              src="/images/pocketdex-logo.jpg"
              alt="PocketDEX Logo"
              className="h-12 w-12 shrink-0 rounded-full object-cover ring-2 ring-yellow-400"
            />
            <div>
              <h3 className="font-display text-xl font-extrabold">
                Test PocketDEX on Your Android or Seeker Now
              </h3>
              <p className="mt-1 text-xs text-neutral-300 sm:text-sm">
                Supports Devnet (1 SOL Airdrop + SPL Memo) and Mainnet-Beta (Jupiter v6 + SOL → USDC).
              </p>
            </div>
          </div>
          <InstallAppButton
            label="Install App Now"
            source="features-bottom"
            variant="yellow"
            className="shrink-0"
          />
        </div>
      </section>

      <Footer />
    </main>
  );
}
