"use client";

import React, { useState } from "react";
import { CATEGORY_BASKETS } from "@/data/pocketdexData";
import { Basket3DIcon } from "./Icons3D";
import { CheckCircle2, Layers } from "lucide-react";

const STAKE_OPTIONS = [10, 50, 100, 500, 1000];

export function CategoryBasketSimulator() {
  const [selectedBasketId, setSelectedBasketId] = useState(CATEGORY_BASKETS[0].id);
  const [usdcAmount, setUsdcAmount] = useState(100);
  const [networkMode, setNetworkMode] = useState<"mainnet" | "devnet">("mainnet");

  const basket =
    CATEGORY_BASKETS.find((b) => b.id === selectedBasketId) ?? CATEGORY_BASKETS[0];

  return (
    <div className="rounded-[28px] border border-slate-200 bg-slate-50/75 p-6 sm:p-9">
      <div className="flex flex-col justify-between gap-4 border-b border-slate-200 pb-6 md:flex-row md:items-center">
        <div className="flex items-center gap-3.5">
          <Basket3DIcon className="h-12 w-12 shrink-0" />
          <div>
            <span className="inline-flex items-center gap-1 rounded-full bg-violet-100 px-2.5 py-0.5 text-[11px] font-bold text-violet-800">
              <Layers className="h-3 w-3" />
              Bulk Trading Simulator
            </span>
            <h3 className="mt-1 font-display text-2xl font-extrabold text-ink">
              CategoryBasket — 1-Tap Sector Index Swaps
            </h3>
          </div>
        </div>

        {/* Network Toggle */}
        <div className="inline-flex rounded-full border border-slate-200 bg-white p-1">
          <button
            type="button"
            onClick={() => setNetworkMode("mainnet")}
            className={`rounded-full px-4 py-1.5 text-xs font-bold transition ${
              networkMode === "mainnet"
                ? "bg-violet-600 text-white shadow-sm"
                : "text-slate-600 hover:text-ink"
            }`}
          >
            Mainnet-Beta (Jupiter v6)
          </button>
          <button
            type="button"
            onClick={() => setNetworkMode("devnet")}
            className={`rounded-full px-4 py-1.5 text-xs font-bold transition ${
              networkMode === "devnet"
                ? "bg-amber-500 text-slate-950 shadow-sm"
                : "text-slate-600 hover:text-ink"
            }`}
          >
            Devnet (SPL Memo)
          </button>
        </div>
      </div>

      {/* Interactive Sector Selector + Stake Amount */}
      <div className="mt-7 grid grid-cols-1 gap-6 lg:grid-cols-12">
        <div className="space-y-5 lg:col-span-5">
          <div>
            <p className="text-xs font-bold uppercase tracking-wider text-slate-400">
              1. Pick Solana Ecosystem Sector
            </p>
            <div className="mt-2.5 flex flex-wrap gap-2">
              {CATEGORY_BASKETS.map((item) => {
                const active = item.id === basket.id;
                return (
                  <button
                    key={item.id}
                    type="button"
                    onClick={() => setSelectedBasketId(item.id)}
                    className={`rounded-xl px-3.5 py-2 text-xs font-bold transition ${
                      active
                        ? "bg-ink text-white shadow-sm"
                        : "border border-slate-200 bg-white text-slate-700 hover:border-violet-300"
                    }`}
                  >
                    {item.name} ({item.change24h})
                  </button>
                );
              })}
            </div>
          </div>

          <div>
            <p className="text-xs font-bold uppercase tracking-wider text-slate-400">
              2. Choose Total USDC Stake
            </p>
            <div className="mt-2.5 flex flex-wrap gap-2">
              {STAKE_OPTIONS.map((amt) => {
                const active = amt === usdcAmount;
                return (
                  <button
                    key={amt}
                    type="button"
                    onClick={() => setUsdcAmount(amt)}
                    className={`rounded-xl px-4 py-2 font-mono text-xs font-bold transition ${
                      active
                        ? "bg-violet-600 text-white shadow-sm"
                        : "border border-slate-200 bg-white text-slate-700 hover:border-violet-300"
                    }`}
                  >
                    ${amt} USDC
                  </button>
                );
              })}
            </div>
          </div>

          <div className="rounded-2xl border border-emerald-200 bg-emerald-50/70 p-4 text-xs leading-relaxed text-emerald-950">
            <p className="font-bold flex items-center gap-1.5">
              <CheckCircle2 className="h-4 w-4 text-emerald-600" />
              Single MWA Prompt Execution
            </p>
            <p className="mt-1.5 text-emerald-900/90">
              {networkMode === "mainnet"
                ? `Batches ${basket.constituents.length} live Jupiter v6 swap transactions into MobileWalletAdapter.signAndSendTransactions() so you approve once in Seeker Seed Vault.`
                : `Compiles all ${basket.constituents.length} sector weights into a single PocketDEX:BASKET:${basket.id} SPL Memo + ComputeBudget order verified on Solana Devnet Explorer.`}
            </p>
          </div>
        </div>

        {/* Live Calculated Multi-Leg Breakdown */}
        <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm lg:col-span-7">
          <div className="flex items-center justify-between border-b border-slate-100 pb-3.5">
            <div>
              <h4 className="font-display text-lg font-extrabold text-ink">
                {basket.name} Split Preview
              </h4>
              <p className="text-xs text-slate-500">{basket.subtitle}</p>
            </div>
            <span className="rounded-full bg-emerald-100 px-3 py-1 font-mono text-xs font-bold text-emerald-800">
              ${usdcAmount.toLocaleString()} Total
            </span>
          </div>

          <div className="mt-4 space-y-3">
            {basket.constituents.map((token) => {
              const allocatedUsd = ((usdcAmount * token.weightPct) / 100).toFixed(2);
              return (
                <div
                  key={token.symbol}
                  className="rounded-xl border border-slate-100 bg-slate-50/70 p-3.5"
                >
                  <div className="flex items-center justify-between text-sm">
                    <div className="flex items-center gap-2.5">
                      <span
                        className="h-2.5 w-2.5 rounded-full"
                        style={{ backgroundColor: basket.color }}
                      />
                      <span className="font-mono font-bold text-ink">
                        {token.symbol}
                      </span>
                      <span className="text-xs text-slate-500">{token.name}</span>
                    </div>
                    <div className="text-right font-mono">
                      <span className="text-sm font-bold text-ink">
                        ${allocatedUsd}
                      </span>
                      <span className="ml-2 text-xs font-semibold text-violet-700">
                        ({token.weightPct}%)
                      </span>
                    </div>
                  </div>
                  <div className="mt-2 h-1.5 w-full overflow-hidden rounded-full bg-slate-200">
                    <div
                      className="h-full rounded-full transition-all duration-300"
                      style={{
                        width: `${token.weightPct}%`,
                        backgroundColor: basket.color,
                      }}
                    />
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </div>
    </div>
  );
}
