"use client";

import React, { useState } from "react";
import { Quote } from "lucide-react";
import { Navbar } from "@/components/Navbar";
import { Footer } from "@/components/Footer";
import { InstallAppButton } from "@/components/InstallAppContext";
import { TESTIMONIALS } from "@/data/pocketdexData";

const FILTERS = ["All", "Seeker Trader", "Beginner", "Builder"] as const;

export default function TestimonialsPage() {
  const [filter, setFilter] = useState<(typeof FILTERS)[number]>("All");

  const items =
    filter === "All"
      ? TESTIMONIALS
      : TESTIMONIALS.filter((item) => item.persona === filter);

  return (
    <main className="overflow-hidden">
      <Navbar />

      <section className="radar-rings border-b border-slate-100 px-6 pt-12 pb-12 text-center sm:px-10 lg:px-14">
        <div className="mx-auto max-w-3xl">
          <h1 className="font-display text-4xl font-extrabold tracking-tight text-ink sm:text-6xl leading-[1.06]">
            Loved by Mobile Traders &amp;{" "}
            <span className="inline-block rounded-2xl bg-yellow-400 px-3 py-0.5 text-black">
              DeFi Newcomers
            </span>
          </h1>
          <p className="mt-4 text-base text-neutral-600">
            See why Solana Seeker early adopters and first-time traders replace desktop browser tabs with PocketDEX.
          </p>

          {/* Persona Filter Pills */}
          <div className="mt-7 flex flex-wrap items-center justify-center gap-2">
            {FILTERS.map((cat) => (
              <button
                key={cat}
                type="button"
                onClick={() => setFilter(cat)}
                className={`rounded-full px-4 py-2 text-xs font-bold transition ${
                  filter === cat
                    ? "bg-ink text-white shadow-sm"
                    : "border border-neutral-200 bg-white text-neutral-600 hover:border-yellow-400"
                }`}
              >
                {cat}
              </button>
            ))}
          </div>
        </div>
      </section>

      <section className="mx-auto max-w-7xl px-6 py-14 sm:px-10 lg:px-12">
        <div className="grid grid-cols-1 gap-5 md:grid-cols-2 lg:grid-cols-3">
          {items.map((item) => (
            <article
              key={item.id}
              className="flex flex-col justify-between rounded-[24px] border border-neutral-200 bg-neutral-50/70 p-6 transition hover:border-yellow-400 hover:bg-white hover:shadow-bento"
            >
              <div>
                <div className="flex items-center justify-between gap-2">
                  <span className="flex h-9 w-9 items-center justify-center rounded-full bg-neutral-200/70 text-neutral-600">
                    <Quote className="h-4 w-4" />
                  </span>
                  <span className="rounded-full bg-yellow-400 px-3 py-1 font-mono text-[11px] font-bold text-black">
                    {item.metricBadge}
                  </span>
                </div>
                <p className="mt-5 text-sm leading-relaxed text-slate-700">
                  &ldquo;{item.quote}&rdquo;
                </p>
              </div>

              <div className="mt-6 flex items-center gap-3 border-t border-slate-200/70 pt-4">
                <div
                  className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full text-xs font-extrabold text-white"
                  style={{ backgroundColor: item.accentBg }}
                >
                  {item.initials}
                </div>
                <div>
                  <p className="font-display text-sm font-bold text-ink">{item.name}</p>
                  <p className="text-xs text-slate-500">{item.role}</p>
                </div>
              </div>
            </article>
          ))}
        </div>

        <div className="mt-12 text-center">
          <InstallAppButton label="Install App Now" source="testimonials" variant="yellow" />
        </div>
      </section>

      <Footer />
    </main>
  );
}
