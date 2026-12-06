"use client";

import React, { useState } from "react";
import { CATEGORY_BASKETS } from "@/data/pocketdexData";
import { Sparkles } from "lucide-react";

export function BentoChartCard() {
  const [activeIdx, setActiveIdx] = useState(0);
  const selected = CATEGORY_BASKETS[activeIdx];

  return (
    <div className="relative flex flex-col justify-between rounded-[24px] border border-slate-200/90 bg-slate-50/75 p-6 sm:p-8 lg:col-span-2 overflow-hidden">
      <div className="grid grid-cols-1 gap-6 md:grid-cols-12 items-start">
        {/* Left Copy */}
        <div className="md:col-span-5">
          <span className="inline-flex items-center gap-1.5 rounded-full bg-violet-100 px-3 py-1 text-[11px] font-bold text-violet-700">
            <Sparkles className="h-3.5 w-3.5" />
            Portfolio &amp; Bulk Baskets
          </span>
          <h3 className="mt-3 font-display text-2xl font-extrabold tracking-tight text-ink sm:text-3xl leading-[1.15]">
            Keep tabs
            <br />
            on every move.
          </h3>
          <p className="mt-3 text-sm leading-relaxed text-slate-600">
            Track live SPL USDC, native SOL, SGT/SKR badges, and weighted{" "}
            <span className="font-semibold text-ink">CategoryBaskets</span> in one glance. Tap any bar to inspect a 1-click sector bundle.
          </p>

          {/* Active Sector Pill Summary */}
          <div className="mt-5 rounded-2xl border border-slate-200 bg-white p-3.5 shadow-sm">
            <div className="flex items-center justify-between">
              <span className="font-display text-sm font-bold text-ink">
                {selected.name}
              </span>
              <span className="rounded-full bg-emerald-100 px-2.5 py-0.5 font-mono text-xs font-bold text-emerald-700">
                {selected.change24h} (24h)
              </span>
            </div>
            <div className="mt-2 flex flex-wrap gap-1.5">
              {selected.constituents.map((token) => (
                <span
                  key={token.symbol}
                  className="rounded-md bg-slate-100 px-2 py-0.5 font-mono text-[11px] font-semibold text-slate-700"
                >
                  {token.symbol} {token.weightPct}%
                </span>
              ))}
            </div>
          </div>
        </div>

        {/* Right Floating Analytics Card + Colorful Vertical Bars (mirrors video 00:10–00:11) */}
        <div className="md:col-span-7 flex flex-col gap-4">
          {/* Mini Equity Card */}
          <div className="ml-auto w-full max-w-xs rounded-2xl border border-slate-200 bg-white p-4 shadow-bento">
            <div className="flex items-center justify-between border-b border-slate-100 pb-2.5">
              <span className="text-xs font-semibold text-slate-500">
                Console Equity (Live CoinGecko)
              </span>
              <span className="font-display text-xl font-extrabold text-ink">
                $2,480
              </span>
            </div>
            <div className="mt-2.5 space-y-1.5 text-xs">
              <div className="flex items-center justify-between">
                <span className="text-slate-500">SPL USDC + SOL Ready</span>
                <span className="font-mono font-bold text-emerald-600">$1,420</span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-slate-500">Sector Basket Positions</span>
                <span className="font-mono font-bold text-violet-700">$1,060</span>
              </div>
            </div>
          </div>

          {/* Interactive Colored Vertical Bar Chart */}
          <div className="rounded-2xl border border-slate-200/80 bg-white p-4 shadow-sm">
            <div className="flex h-44 items-end justify-between gap-2.5 pt-6 sm:gap-3.5">
              {CATEGORY_BASKETS.map((basket, idx) => {
                const isActive = idx === activeIdx;
                return (
                  <button
                    key={basket.id}
                    type="button"
                    onClick={() => setActiveIdx(idx)}
                    onMouseEnter={() => setActiveIdx(idx)}
                    className="group relative flex h-full flex-1 flex-col items-center justify-end focus:outline-none"
                    aria-label={`Inspect ${basket.name} basket`}
                  >
                    <span
                      className={`mb-1.5 rounded-full px-2 py-0.5 font-mono text-[10px] font-bold transition ${
                        isActive
                          ? "bg-ink text-white shadow-sm"
                          : "bg-slate-100 text-slate-600 group-hover:bg-slate-200"
                      }`}
                    >
                      {basket.change24h}
                    </span>
                    <div
                      className={`w-full rounded-t-xl transition-all duration-300 ${
                        isActive ? "ring-2 ring-offset-2 ring-violet-500" : "opacity-85 group-hover:opacity-100"
                      }`}
                      style={{
                        height: `${basket.barHeightPct}%`,
                        background: basket.color,
                      }}
                    />
                    <span
                      className={`mt-2 truncate text-[10px] font-bold tracking-tight ${
                        isActive ? "text-ink" : "text-slate-400"
                      }`}
                    >
                      {basket.name.replace("Solana ", "").replace("Liquid ", "")}
                    </span>
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
