import React from "react";
import Link from "next/link";
import { ArrowRight, CheckCircle2, Layers, Sparkles, Zap } from "lucide-react";
import { Navbar } from "@/components/Navbar";
import { Footer } from "@/components/Footer";
import { InstallAppButton } from "@/components/InstallAppContext";
import { BentoChartCard } from "@/components/BentoChartCard";
import { TestimonialsCarousel } from "@/components/TestimonialsCarousel";
import { LIVE_CONSOLE_SCREENS } from "@/data/pocketdexData";
import {
  AlertBell3DIcon,
  Basket3DIcon,
  Joystick3DIcon,
  Shield3DIcon,
  Trophy3DIcon,
} from "@/components/Icons3D";

export default function HomePage() {
  return (
    <main className="overflow-hidden">
      <Navbar />

      {/* =================================================================== */}
      {/* 1. HERO SECTION (Custom Arcade Hero Visual + Expanded Copy)         */}
      {/* =================================================================== */}
      <section className="radar-rings relative border-b border-slate-100 px-6 pt-10 pb-14 sm:px-10 sm:pt-14 lg:px-14">
        <div className="mx-auto max-w-5xl text-center">
          <div className="mb-5 inline-flex items-center gap-2 rounded-full border border-yellow-400 bg-yellow-100/90 px-3.5 py-1 text-xs font-bold text-black">
            <Sparkles className="h-3.5 w-3.5 text-amber-600" />
            <span>100% Native Kotlin • Built for Solana Seeker &amp; CoinGecko Track</span>
          </div>

          {/* Staggered Two-Line Display Headline */}
          <h1 className="font-display text-4xl font-extrabold tracking-tight text-ink sm:text-6xl lg:text-[4.5rem] lg:leading-[1.03]">
            <span className="block sm:-translate-x-10">Trade Solana</span>
            <span className="block sm:translate-x-12 text-ink">
              Like a{" "}
              <span className="inline-block rounded-2xl bg-yellow-400 px-3.5 py-0.5 text-black shadow-sm">
                Console
              </span>
            </span>
          </h1>

          {/* Hero Lead Copy & Value Proposition */}
          <p className="mx-auto mt-5 max-w-2xl text-base font-medium leading-relaxed text-neutral-600 sm:text-lg">
            Your personal arcade for mastering the Solana long-tail token market—trade smarter, not harder. PocketDEX replaces 40 cramped browser tabs with tactile 3D joystick controls, 4×2 lockscreen volatility alerts, 1-tap CategoryBaskets, and instant Seeker Seed Vault signing.
          </p>

          <div className="mt-7 flex flex-wrap items-center justify-center gap-3.5">
            <InstallAppButton
              label="Install App Now"
              source="hero"
              variant="yellow"
            />
            <Link
              href="/pitch"
              className="inline-flex items-center gap-1.5 rounded-full border border-neutral-300 bg-white px-6 py-3 text-sm font-semibold text-ink transition hover:border-black hover:bg-neutral-50"
            >
              <span>Investor Pitch</span>
              <ArrowRight className="h-4 w-4 text-green-600" />
            </Link>
          </div>
        </div>

        {/* Hero Centerpiece Image + Left/Right Highlights */}
        <div className="relative mx-auto mt-10 max-w-5xl">
          <div className="relative overflow-hidden rounded-[28px] border-[4px] border-slate-950 bg-[#151828] shadow-[0_32px_80px_-18px_rgba(16,13,59,0.5)]">
            <img
              src="/images/hero-arcade.jpg"
              alt="PocketDEX Gamified Handheld Trading Console Hero Showcase"
              className="h-auto w-full object-cover"
            />

            {/* Floating Left 3D Joystick Badge */}
            <div className="absolute top-4 left-4 hidden items-center gap-2.5 rounded-2xl border border-white/15 bg-slate-950/80 px-3.5 py-2 text-white backdrop-blur-md md:flex">
              <Joystick3DIcon className="h-9 w-9" />
              <div className="text-left">
                <p className="font-mono text-[10px] font-bold uppercase text-amber-400">
                  3D Tactile Control
                </p>
                <p className="text-xs font-semibold text-slate-100">
                  15s–1d Haptic Joystick
                </p>
              </div>
            </div>

            {/* Floating Right MWA Ready Badge */}
            <div className="absolute top-4 right-4 hidden items-center gap-2 rounded-2xl border border-green-400/40 bg-[#0A0B14]/90 px-3.5 py-2 text-white backdrop-blur-md md:flex">
              <span className="h-2.5 w-2.5 rounded-full bg-green-400" />
              <div className="text-left">
                <p className="font-mono text-[10px] font-bold uppercase text-green-400">
                  Zero-Key Security
                </p>
                <p className="text-xs font-semibold text-slate-100">
                  Seeker MWA 2.1.1 + Jupiter v6
                </p>
              </div>
            </div>
          </div>

          {/* Bottom Hero Feature Strip under the Artwork */}
          <div className="mt-6 grid grid-cols-1 gap-4 sm:grid-cols-3">
            <div className="rounded-2xl border border-neutral-200 bg-neutral-50 p-4 text-left">
              <p className="font-mono text-[11px] font-bold uppercase text-green-600">
                01 • Sub-5s Execution
              </p>
              <p className="mt-1 font-display text-sm font-bold text-ink">
                Arcade Console Ergonomics
              </p>
              <p className="mt-1 text-xs leading-relaxed text-neutral-600">
                Edge-to-edge candlesticks, live SL -50% / TP +100% risk brackets, and custom PCM AudioTrack haptics.
              </p>
            </div>
            <div className="rounded-2xl border border-neutral-200 bg-neutral-50 p-4 text-left">
              <p className="font-mono text-[11px] font-bold uppercase text-red-600">
                02 • Zero Burnout Loop
              </p>
              <p className="mt-1 font-display text-sm font-bold text-ink">
                4×2 Lockscreen Spike Widgets
              </p>
              <p className="mt-1 text-xs leading-relaxed text-neutral-600">
                Sleep until CoinGecko detects 10%–40% momentum, then tap FAST TRADE (MWA) straight from lockscreen.
              </p>
            </div>
            <div className="rounded-2xl border border-neutral-200 bg-neutral-50 p-4 text-left">
              <p className="font-mono text-[11px] font-bold uppercase text-amber-600">
                03 • 1-Tap Diversification
              </p>
              <p className="mt-1 font-display text-sm font-bold text-ink">
                CategoryBasket Bulk Swaps
              </p>
              <p className="mt-1 text-xs leading-relaxed text-neutral-600">
                Deploy into Memes, DePIN, Solana AI, or DeFi sector indexes in a single MWA wallet approval.
              </p>
            </div>
          </div>
        </div>
      </section>

      {/* =================================================================== */}
      {/* 2. KINETIC DIVIDER ("How it [works]", mirrors video 00:04–00:05)    */}
      {/* =================================================================== */}
      <section className="relative flex flex-wrap items-center justify-center gap-4 border-b border-slate-100 px-6 py-20 sm:gap-6 sm:py-24">
        <div className="-rotate-12 rounded-full border border-slate-200/80 bg-white p-2 shadow-bento">
          <img
            src="/images/pocketdex-logo.jpg"
            alt="PocketDEX Logo"
            className="h-14 w-14 rounded-full object-cover sm:h-16 sm:w-16"
          />
        </div>
        <h2 className="font-display text-4xl font-extrabold tracking-tight text-ink sm:text-6xl">
          How it
        </h2>
        <span className="yellow-pill-glow inline-flex -rotate-3 items-center rounded-full px-7 py-2.5 font-display text-3xl font-extrabold tracking-tight text-black sm:px-9 sm:py-3 sm:text-5xl">
          works
        </span>
      </section>

      {/* =================================================================== */}
      {/* 3. BENTO BENEFITS GRID                                              */}
      {/* =================================================================== */}
      <section className="border-b border-slate-100 px-6 py-16 sm:px-10 sm:py-20 lg:px-12">
        <div className="mx-auto max-w-7xl">
        <div className="mx-auto max-w-3xl text-center">
          <h2 className="font-display text-3xl font-extrabold tracking-tight text-ink sm:text-5xl leading-[1.1]">
            One simple console.
            <br />
            Many unfair advantages.
          </h2>
          <p className="mx-auto mt-4 max-w-2xl text-sm leading-relaxed text-neutral-600 sm:text-base">
            Traditional DEXs squeeze 27-inch web dashboards onto phones, causing slow fills and trader burnout. PocketDEX unifies CoinGecko telemetry, lockscreen widgets, and 1-tap Seeker MWA into an effortless handheld habit loop.
          </p>
        </div>

        {/* 3-Column Asymmetric Bento Layout */}
        <div className="mt-12 grid grid-cols-1 gap-5 lg:grid-cols-3">
          {/* CARD 1: Big Stat Card ("8+ Live Feeds") */}
          <div className="flex flex-col justify-between rounded-[24px] border border-neutral-200 bg-neutral-50 p-7">
            <div className="flex items-start justify-between">
              <p className="font-display text-lg font-bold text-neutral-700">
                Powered by
              </p>
              <Joystick3DIcon className="h-11 w-11" />
            </div>

            <div className="my-6">
              <p className="font-display text-6xl font-black tracking-tighter text-ink sm:text-7xl">
                <span className="rounded-2xl bg-yellow-400 px-3 py-0.5 text-black">8+</span>
              </p>
              <p className="mt-3 font-display text-lg font-bold text-ink">
                CoinGecko &amp; GeckoTerminal Feeds
              </p>
              <p className="mt-1.5 text-sm leading-relaxed text-neutral-500">
                Live OHLCV candles, pool liquidity tiers, top gainers, and whale trade tapes—driving sub-5-second fills.
              </p>
            </div>

            <div className="flex flex-wrap gap-1.5">
              <span className="rounded-full bg-white px-3 py-1 font-mono text-[11px] font-bold text-ink ring-1 ring-neutral-200">
                15s–1d Joystick
              </span>
              <span className="rounded-full bg-green-100 px-3 py-1 font-mono text-[11px] font-bold text-green-800 ring-1 ring-green-200">
                Jupiter v6
              </span>
            </div>
          </div>

          {/* CARD 2 (Wide 2-col): "Trade anywhere. Track on-chain." */}
          <div className="relative overflow-hidden rounded-[24px] border border-neutral-200 bg-neutral-50 p-7 lg:col-span-2">
            <div className="grid grid-cols-1 gap-6 md:grid-cols-12 items-center">
              <div className="md:col-span-7">
                <span className="inline-flex items-center gap-1.5 rounded-full bg-yellow-400 px-3 py-1 text-[11px] font-bold text-black">
                  <Zap className="h-3.5 w-3.5 text-black" />
                  Zero Browser Friction
                </span>
                <h3 className="mt-3 font-display text-2xl font-extrabold tracking-tight text-ink sm:text-3xl leading-[1.15]">
                  Trade anywhere.
                  <br />
                  Track on-chain.
                </h3>
                <p className="mt-3 text-sm leading-relaxed text-slate-600">
                  Skip copying Base58 mints across 4 browser tabs. Scrub candlestick crosshairs, inspect 3D Liquidity Tiers (<span className="font-semibold text-green-700">HIGH</span> / <span className="font-semibold text-yellow-600">MED</span> / <span className="font-semibold text-red-600">LOW</span>), convert <span className="font-semibold text-ink">SOL → USDC</span> in one sheet, and sign natively via Seeker Seed Vault.
                </p>
                <div className="mt-5 flex flex-wrap gap-2">
                  <span className="rounded-xl bg-white px-3 py-1.5 font-mono text-xs font-bold text-ink ring-1 ring-slate-200">
                    ▲ BUY / ▼ SELL Anchors
                  </span>
                  <span className="rounded-xl bg-white px-3 py-1.5 font-mono text-xs font-bold text-ink ring-1 ring-slate-200">
                    Quest Guard Balance Check
                  </span>
                </div>
              </div>

              <div className="relative flex justify-center md:col-span-5">
                <div className="w-48 rotate-2 overflow-hidden rounded-[26px] border-[5px] border-slate-950 bg-slate-950 shadow-xl transition-transform duration-300 hover:rotate-0">
                  <img
                    src="/images/screen_trading_deck.jpg"
                    alt="PocketDEX Mainnet 15s Candlestick Trading Deck"
                    className="h-72 w-full object-cover object-top"
                  />
                </div>
              </div>
            </div>
          </div>

          {/* LEFT COLUMN STACK: Card 3 (Rewards/Ranks) + Card 5 (Non-Custodial) */}
          <div className="flex flex-col gap-5 lg:col-span-1">
            {/* CARD 3: Rewards & Ranks */}
            <div className="flex flex-1 flex-col justify-between rounded-[24px] border border-slate-200/90 bg-slate-50/75 p-7">
              <div>
                <div className="flex items-start justify-between">
                  <Trophy3DIcon className="h-12 w-12" />
                  <span className="rounded-full bg-amber-100 px-3 py-1 font-mono text-[11px] font-bold text-amber-800">
                    SGT VIP 0 bps
                  </span>
                </div>
                <h3 className="mt-4 font-display text-2xl font-extrabold tracking-tight text-ink leading-[1.15]">
                  Rewards that drive habit, not spam.
                </h3>
                <p className="mt-2.5 text-sm leading-relaxed text-slate-600">
                  Climb live GeckoTerminal pool flow leaderboards, claim immutable{" "}
                  <span className="font-semibold text-ink">SPL Memo Milestones</span>, and unlock zero-fee VIP perks with Seeker Genesis Tokens.
                </p>
              </div>

              {/* Mini Gamified Quest Card */}
              <div className="mt-6 rounded-2xl border border-neutral-200 bg-white p-4 shadow-sm">
                <div className="flex items-center justify-between">
                  <span className="text-xs font-bold text-neutral-500">
                    Milestone Quests
                  </span>
                  <span className="rounded-full bg-yellow-400 px-2.5 py-0.5 font-mono text-[11px] font-bold text-black">
                    4 On-Chain Badges
                  </span>
                </div>
                <div className="mt-3 space-y-2 text-xs font-medium text-neutral-700">
                  <div className="flex items-center gap-2">
                    <CheckCircle2 className="h-4 w-4 text-green-600" />
                    <span>Smart Wallet Linked (MWA 2.1.1)</span>
                  </div>
                  <div className="flex items-center gap-2">
                    <CheckCircle2 className="h-4 w-4 text-green-600" />
                    <span>On-Chain Flow Tape Veteran</span>
                  </div>
                </div>
              </div>
            </div>

            {/* CARD 5: Non-Custodial Zero-Key Security */}
            <div className="rounded-[24px] border border-neutral-200 bg-neutral-50 p-7">
              <Shield3DIcon className="h-12 w-12" />
              <h3 className="mt-4 font-display text-2xl font-extrabold tracking-tight text-ink leading-[1.15]">
                Your keys stay yours.
                <br />
                Never shared.
              </h3>
              <p className="mt-2.5 text-sm leading-relaxed text-neutral-600">
                Unlike custodial Telegram trading bots, PocketDEX never touches private keys and ships zero CoinGecko API keys in the APK. Every swap signs locally inside Seeker Seed Vault.
              </p>
            </div>
          </div>

          {/* RIGHT 2-COLUMN STACK: Card 4 (Widgets / Zero Burnout) + Card 6 (Portfolio & Bulk Chart) */}
          <div className="flex flex-col gap-5 lg:col-span-2">
            <div className="grid grid-cols-1 gap-5 md:grid-cols-2">
              {/* CARD 4A: Anti-Burnout / Alert Counter */}
              <div className="flex flex-col justify-between rounded-[24px] border border-neutral-200 bg-neutral-50 p-7">
                <AlertBell3DIcon className="h-12 w-12" />
                <div className="mt-5">
                  <p className="font-display text-3xl font-extrabold tracking-tight text-ink">
                    40+ open tabs.
                  </p>
                  <p className="font-display text-2xl font-bold text-red-600">
                    No more.
                  </p>
                  <p className="mt-3 text-sm leading-relaxed text-neutral-600">
                    Set 24h spike rules (<span className="font-mono font-semibold text-ink">10%–40%</span>) and let Android Lockscreen Notifications &amp; 4×2 Widgets wake you only when momentum strikes.
                  </p>
                </div>
              </div>

              {/* CARD 4B: Real Markets + Liquidity Tier Preview */}
              <div className="flex flex-col justify-between rounded-[24px] border border-slate-200/90 bg-slate-950 p-6 text-white">
                <div className="flex items-center justify-between">
                  <span className="font-mono text-[11px] font-bold uppercase tracking-wider text-amber-400">
                    3D Liquidity Tiers
                  </span>
                  <span className="rounded-full bg-green-500/20 px-2.5 py-0.5 font-mono text-[10px] font-bold text-green-400">
                    CoinGecko Live
                  </span>
                </div>
                <div className="my-4 overflow-hidden rounded-2xl border border-white/10">
                  <img
                    src="/images/screen_markets.jpg"
                    alt="PocketDEX Markets Discovery with 3D Liquidity Tiers"
                    className="h-44 w-full object-cover object-top"
                  />
                </div>
                <p className="text-xs leading-relaxed text-slate-300">
                  Instant sector filters (<span className="font-mono font-bold text-white">Memes • DePIN • AI • DeFi</span>) paired with 3D safety speedometers keep you out of low-liquidity traps.
                </p>
              </div>
            </div>

            {/* CARD 6: Interactive Portfolio & CategoryBasket Chart */}
            <BentoChartCard />
          </div>
        </div>

        {/* 8-SCREEN LIVE CONSOLE & WIDGET SCREENSHOT SHOWCASE WITH WRITE-UPS */}
        <div className="mt-14 rounded-[28px] border border-neutral-200 bg-neutral-50 p-6 sm:p-8">
          <div className="flex flex-col justify-between gap-3 sm:flex-row sm:items-end">
            <div>
              <span className="font-mono text-xs font-bold uppercase tracking-wider text-green-600">
                8 Real Device Captures
              </span>
              <h3 className="mt-1 font-display text-2xl font-extrabold text-ink sm:text-3xl">
                Built &amp; Running Natively on Android
              </h3>
              <p className="mt-1.5 max-w-2xl text-xs leading-relaxed text-neutral-600 sm:text-sm">
                Every core tab, 1-tap CategoryBasket view, LockscreenAlert trigger screen, and pinned 4×2 homescreen widget captured directly on hardware.
              </p>
            </div>
            <Link
              href="/features"
              className="shrink-0 text-xs font-bold text-ink transition hover:text-red-600"
            >
              Inspect all 7 console modules &rarr;
            </Link>
          </div>

          <div className="mt-7 grid grid-cols-1 gap-5 sm:grid-cols-2 lg:grid-cols-4">
            {LIVE_CONSOLE_SCREENS.map((item) => {
              const badgeStyles =
                item.accent === "green"
                  ? "bg-green-100 text-green-800 border-green-300"
                  : item.accent === "red"
                    ? "bg-red-100 text-red-700 border-red-300"
                    : item.accent === "black"
                      ? "bg-[#0A0B14] text-yellow-400 border-black"
                      : "bg-yellow-300 text-black border-yellow-400";

              return (
                <article
                  key={item.id}
                  className="flex flex-col rounded-2xl border border-neutral-200 bg-white p-3.5 text-left shadow-sm transition hover:border-black"
                >
                  <div className="overflow-hidden rounded-xl border-[3px] border-[#0A0B14] bg-black">
                    <img
                      src={item.src}
                      alt={item.title}
                      className="h-auto w-full object-cover"
                    />
                  </div>
                  <div className="mt-3 flex items-center justify-between gap-2">
                    <span
                      className={`inline-flex rounded-full border px-2.5 py-0.5 font-mono text-[10px] font-bold ${badgeStyles}`}
                    >
                      {item.badge}
                    </span>
                  </div>
                  <h4 className="mt-2 font-display text-base font-extrabold text-ink">
                    {item.title}
                  </h4>
                  <p className="font-mono text-[11px] font-bold text-green-700">
                    {item.subtitle}
                  </p>
                  <p className="mt-1.5 text-xs leading-relaxed text-neutral-600">
                    {item.writeUp}
                  </p>
                </article>
              );
            })}
          </div>
        </div>
        </div>
      </section>

      {/* =================================================================== */}
      {/* 4. PERSONAL TRADING GUIDE                                           */}
      {/* =================================================================== */}
      <section className="radar-rings relative border-b border-slate-100 px-6 py-20 text-center sm:px-10 sm:py-24 lg:px-12">
        <div className="mx-auto max-w-4xl">
          {/* Staggered Kinetic Display Heading with Floating 3D Badges */}
          <div className="relative mx-auto flex max-w-2xl flex-col items-center">
            <span className="font-display text-4xl font-extrabold tracking-tight text-ink sm:text-6xl">
              Your
            </span>

            <div className="my-2 flex flex-wrap items-center justify-center gap-4">
              <div className="hidden -rotate-6 rounded-2xl border border-neutral-200 bg-white p-2.5 shadow-bento sm:flex items-center gap-2">
                <Basket3DIcon className="h-10 w-10" />
                <span className="pr-1 font-mono text-xs font-bold text-ink">
                  Bulk Baskets
                </span>
              </div>

              <div className="relative inline-flex items-center">
                <img
                  src="/images/pocketdex-logo.jpg"
                  alt="PocketDEX Mascot Logo"
                  className="relative z-20 -mr-4 h-16 w-16 rounded-full border-2 border-white object-cover shadow-xl sm:h-20 sm:w-20"
                />
                <span className="yellow-pill-glow relative z-10 inline-flex -rotate-2 items-center rounded-full px-8 py-2.5 font-display text-3xl font-extrabold tracking-tight text-black sm:px-10 sm:py-3.5 sm:text-5xl">
                  Personal
                </span>
              </div>
            </div>

            <span className="font-display text-4xl font-extrabold tracking-tight text-ink sm:text-6xl">
              Trading Guide
            </span>
          </div>

          <p className="mx-auto mt-8 max-w-2xl text-sm leading-relaxed text-neutral-600 sm:text-base">
            PocketDEX combines <span className="font-semibold text-ink">CategoryBasket 1-tap sector swaps</span>, custom <span className="font-semibold text-ink">AudioTrack PCM feedback</span>, and <span className="font-semibold text-ink">Lockscreen spike alerts</span> so both DeFi beginners and active Solana Seeker traders stay sharp without burning out.
          </p>

          <p className="mt-5 font-display text-xl font-bold text-ink sm:text-2xl">
            Bye-bye screen fatigue. Hello 1-tap Seeker execution.
          </p>

          <div className="mt-8 flex flex-wrap items-center justify-center gap-3.5">
            <InstallAppButton
              label="Install App Now"
              source="personal-guide"
              variant="yellow"
            />
            <Link
              href="/features"
              className="inline-flex items-center gap-2 rounded-full border border-neutral-300 bg-white px-6 py-3 text-sm font-semibold text-ink transition hover:border-black hover:bg-neutral-50"
            >
              <Layers className="h-4 w-4 text-green-600" />
              <span>Explore All 7 Modules</span>
            </Link>
          </div>
        </div>
      </section>

      {/* =================================================================== */}
      {/* 5. TESTIMONIALS CAROUSEL (mirrors video 00:17–00:19)                */}
      {/* =================================================================== */}
      <TestimonialsCarousel />

      {/* =================================================================== */}
      {/* 6. FOOTER & DOWNLOAD MOCKUP (mirrors video 00:20–00:21)             */}
      {/* =================================================================== */}
      <Footer />
    </main>
  );
}
