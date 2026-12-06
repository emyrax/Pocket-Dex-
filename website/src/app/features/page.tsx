import React from "react";
import Link from "next/link";
import { ArrowRight, Bell, CheckCircle2, Cpu, Smartphone } from "lucide-react";
import { Navbar } from "@/components/Navbar";
import { Footer } from "@/components/Footer";
import { InstallAppButton } from "@/components/InstallAppContext";
import { CategoryBasketSimulator } from "@/components/CategoryBasketSimulator";
import { APP_MODULES } from "@/data/pocketdexData";
import {
  AlertBell3DIcon,
  Joystick3DIcon,
  Logo3DIcon,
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
          <span className="inline-flex items-center gap-2 rounded-full border border-violet-200 bg-violet-50 px-3.5 py-1 text-xs font-bold text-violet-800">
            <Cpu className="h-3.5 w-3.5" />
            Complete Console Architecture
          </span>
          <h1 className="mt-4 font-display text-4xl font-extrabold tracking-tight text-ink sm:text-6xl leading-[1.06]">
            Every Tab Built for{" "}
            <span className="violet-pill-glow inline-flex -rotate-1 items-center rounded-full px-5 py-1 text-white">
              Habit &amp; Speed
            </span>
          </h1>
          <p className="mt-5 text-base leading-relaxed text-slate-600">
            Explore all 7 native Kotlin screens, Android Home &amp; Lockscreen Volatility Widgets, and 1-tap CategoryBasket bulk trading—purpose-built to replace cramped 40-tab browser DEXs.
          </p>

          <div className="mt-7 flex flex-wrap items-center justify-center gap-3">
            <InstallAppButton label="Install App Now" source="features-hero" variant="dark" />
            <Link
              href="/pitch"
              className="inline-flex items-center gap-1.5 rounded-full border border-slate-200 bg-white px-5 py-3 text-sm font-semibold text-ink transition hover:border-violet-300"
            >
              Read Investor Pitch
              <ArrowRight className="h-4 w-4 text-violet-600" />
            </Link>
          </div>
        </div>
      </section>

      {/* Interactive Bulk Trading Simulator */}
      <section className="border-b border-slate-100 px-6 py-14 sm:px-10 lg:px-14">
        <CategoryBasketSimulator />
      </section>

      {/* Android Widgets & Lockscreen Deep Dive */}
      <section className="border-b border-slate-100 px-6 py-16 sm:px-10 lg:px-14">
        <div className="grid grid-cols-1 items-center gap-10 lg:grid-cols-12">
          <div className="lg:col-span-6">
            <div className="inline-flex items-center gap-2 rounded-full bg-amber-100 px-3 py-1 text-xs font-bold text-amber-900">
              <Bell className="h-3.5 w-3.5" />
              Native Android AppWidgetProvider + Keyguard Alerts
            </div>
            <h2 className="mt-4 font-display text-3xl font-extrabold tracking-tight text-ink sm:text-4xl leading-[1.12]">
              No more screen-staring burnout.
            </h2>
            <p className="mt-3 text-sm leading-relaxed text-slate-600 sm:text-base">
              Instead of leaving charts open all day, PocketDEX polls CoinGecko&apos;s top gainers &amp; losers in the background and surfaces high-priority <span className="font-mono font-semibold text-ink">VISIBILITY_PUBLIC</span> notifications plus a native <span className="font-semibold text-ink">4×2 Home &amp; Lockscreen Widget</span>.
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
                  title: "3. In-App 1-Tap Widget Pinning",
                  desc: "Uses Android AppWidgetManager.requestPinAppWidget() straight from LockscreenAlertScreen so users never hunt launcher menus.",
                },
              ].map((step) => (
                <div
                  key={step.title}
                  className="rounded-2xl border border-slate-200/80 bg-slate-50/70 p-4"
                >
                  <p className="font-display text-sm font-bold text-ink">
                    {step.title}
                  </p>
                  <p className="mt-1 text-xs leading-relaxed text-slate-600">
                    {step.desc}
                  </p>
                </div>
              ))}
            </div>
          </div>

          {/* Two Real Widget Screenshots Side-by-Side */}
          <div className="grid grid-cols-1 gap-5 sm:grid-cols-2 lg:col-span-6">
            <div className="rounded-[24px] border border-slate-200 bg-slate-50 p-4 text-center">
              <div className="overflow-hidden rounded-[20px] border-4 border-slate-950 bg-black shadow-lg">
                <img
                  src="/images/02_lockscreen_alert_widget_pin.jpg"
                  alt="In-app 1-tap widget pinning dialog"
                  className="h-auto w-full object-cover"
                />
              </div>
              <p className="mt-3 font-display text-sm font-bold text-ink">
                1-Tap Widget Pinning
              </p>
              <p className="text-xs text-slate-500">
                Configurable 10%–40% thresholds &amp; auto-MWA toggle
              </p>
            </div>

            <div className="rounded-[24px] border border-slate-200 bg-slate-50 p-4 text-center">
              <div className="overflow-hidden rounded-[20px] border-4 border-slate-950 bg-black shadow-lg">
                <img
                  src="/images/03_homescreen_widget.jpg"
                  alt="Live 4x2 PocketDEX home screen volatility widget"
                  className="h-auto w-full object-cover"
                />
              </div>
              <p className="mt-3 font-display text-sm font-bold text-ink">
                Live 4×2 Mover Widget
              </p>
              <p className="text-xs text-slate-500">
                FEPE/USDC +742.06% with instant FAST TRADE (MWA)
              </p>
            </div>
          </div>
        </div>
      </section>

      {/* Complete 7-Screen App Tour */}
      <section className="px-6 py-16 sm:px-10 lg:px-14">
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
              className="flex flex-col justify-between rounded-[24px] border border-slate-200/90 bg-slate-50/60 p-6 transition hover:border-violet-200 hover:bg-white hover:shadow-bento"
            >
              <div>
                <div className="flex items-center justify-between gap-2">
                  <span className="inline-flex items-center gap-2 rounded-full bg-ink px-3 py-1 font-mono text-[11px] font-bold text-white">
                    0{i + 1} • {mod.tabName}
                  </span>
                  <span className="font-mono text-[11px] font-semibold text-violet-700">
                    {mod.codeName}
                  </span>
                </div>

                <h3 className="mt-4 font-display text-xl font-extrabold text-ink">
                  {mod.tagline}
                </h3>

                <div className="mt-3 space-y-2.5 text-sm leading-relaxed text-slate-600">
                  <p>
                    <span className="font-bold text-ink">What it does: </span>
                    {mod.whatItDoes}
                  </p>
                  <p>
                    <span className="font-bold text-violet-700">Why it exists: </span>
                    {mod.whyItExists}
                  </p>
                </div>
              </div>

              <ul className="mt-5 space-y-1.5 border-t border-slate-200/70 pt-4">
                {mod.highlights.map((hl) => (
                  <li
                    key={hl}
                    className="flex items-center gap-2 text-xs font-semibold text-slate-700"
                  >
                    <CheckCircle2 className="h-3.5 w-3.5 shrink-0 text-emerald-500" />
                    <span>{hl}</span>
                  </li>
                ))}
              </ul>
            </article>
          ))}
        </div>

        <div className="mt-12 flex flex-col items-center justify-between gap-5 rounded-[28px] bg-[#100D3B] p-8 text-white sm:flex-row">
          <div className="flex items-center gap-4">
            <Logo3DIcon className="h-12 w-12 shrink-0" />
            <div>
              <h3 className="font-display text-xl font-extrabold">
                Test PocketDEX on Your Android or Seeker Now
              </h3>
              <p className="mt-1 text-xs text-slate-300 sm:text-sm">
                Supports Devnet (1 SOL Airdrop + SPL Memo) and Mainnet-Beta (Jupiter v6 + SOL → USDC).
              </p>
            </div>
          </div>
          <InstallAppButton
            label="Install App Now"
            source="features-bottom"
            variant="violet"
            className="shrink-0"
          />
        </div>
      </section>

      <Footer />
    </main>
  );
}
