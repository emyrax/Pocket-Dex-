"use client";

import React, { useState } from "react";
import Link from "next/link";
import { ChevronLeft, ChevronRight, Quote } from "lucide-react";
import { TESTIMONIALS } from "@/data/pocketdexData";

export function TestimonialsCarousel() {
  const [startIdx, setStartIdx] = useState(0);
  const total = TESTIMONIALS.length;

  const visibleCards = [0, 1, 2].map(
    (offset) => TESTIMONIALS[(startIdx + offset) % total]
  );

  const handlePrev = () => {
    setStartIdx((prev) => (prev - 1 + total) % total);
  };

  const handleNext = () => {
    setStartIdx((prev) => (prev + 1) % total);
  };

  const currentDisplay = String(startIdx + 1).padStart(2, "0");
  const totalDisplay = String(total).padStart(2, "0");
  const progressPct = ((startIdx + 1) / total) * 100;

  return (
    <section className="px-6 py-16 sm:px-10 lg:px-14">
      <div className="flex items-center justify-between gap-4">
        <div>
          <h2 className="font-display text-3xl font-extrabold tracking-tight text-ink sm:text-4xl">
            Testimonials
          </h2>
          <p className="mt-1.5 text-sm text-slate-500">
            Real feedback from Seeker traders, first-time DeFi users, and mobile builders
          </p>
        </div>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={handlePrev}
            aria-label="Previous testimonial"
            className="flex h-11 w-11 items-center justify-center rounded-full border border-slate-200 bg-white text-ink transition hover:border-violet-400 hover:bg-violet-50"
          >
            <ChevronLeft className="h-5 w-5" />
          </button>
          <button
            type="button"
            onClick={handleNext}
            aria-label="Next testimonial"
            className="flex h-11 w-11 items-center justify-center rounded-full border border-slate-200 bg-white text-ink transition hover:border-violet-400 hover:bg-violet-50"
          >
            <ChevronRight className="h-5 w-5" />
          </button>
        </div>
      </div>

      {/* 3-Card Grid (matches video 00:18–00:19) */}
      <div className="mt-8 grid grid-cols-1 gap-5 md:grid-cols-3">
        {visibleCards.map((item) => (
          <article
            key={item.id}
            className="flex flex-col justify-between rounded-[24px] border border-slate-200/80 bg-slate-50/60 p-6 transition hover:border-violet-200 hover:bg-white hover:shadow-bento"
          >
            <div>
              <div className="flex items-center justify-between gap-2">
                <span className="flex h-9 w-9 items-center justify-center rounded-full bg-slate-200/70 text-slate-500">
                  <Quote className="h-4 w-4" />
                </span>
                <span className="rounded-full bg-violet-50 px-3 py-1 font-mono text-[11px] font-bold text-violet-700">
                  {item.metricBadge}
                </span>
              </div>
              <p className="mt-5 text-sm leading-relaxed text-slate-600">
                &ldquo;{item.quote}&rdquo;
              </p>
            </div>

            <div className="mt-7 flex items-center gap-3 border-t border-slate-200/60 pt-4">
              <div
                className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full text-xs font-extrabold text-white shadow-sm"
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

      {/* Bottom Progress Bar & Counter (01/06 style from video) */}
      <div className="mt-7 flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-4">
          <span className="font-mono text-xs font-bold text-ink">
            {currentDisplay}/{totalDisplay}
          </span>
          <div className="h-1.5 w-36 overflow-hidden rounded-full bg-slate-200">
            <div
              className="h-full rounded-full bg-violet-600 transition-all duration-300"
              style={{ width: `${progressPct}%` }}
            />
          </div>
        </div>

        <Link
          href="/testimonials"
          className="text-xs font-bold text-violet-700 transition hover:text-violet-900"
        >
          View all trader reviews &rarr;
        </Link>
      </div>
    </section>
  );
}
