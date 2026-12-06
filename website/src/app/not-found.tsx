import React from "react";
import Link from "next/link";
import { Navbar } from "@/components/Navbar";
import { Footer } from "@/components/Footer";
import { InstallAppButton } from "@/components/InstallAppContext";

export default function NotFound() {
  return (
    <main className="overflow-hidden">
      <Navbar />
      <section className="px-6 py-24 text-center sm:px-10">
        <p className="font-mono text-sm font-bold text-violet-700">404</p>
        <h1 className="mt-2 font-display text-4xl font-extrabold text-ink sm:text-5xl">
          Page not found
        </h1>
        <p className="mx-auto mt-3 max-w-md text-sm text-slate-600">
          Head back to the PocketDEX showcase or download the Android APK directly.
        </p>
        <div className="mt-7 flex flex-wrap items-center justify-center gap-3">
          <Link
            href="/"
            className="rounded-full border border-slate-200 px-6 py-3 text-sm font-semibold text-ink transition hover:border-violet-300"
          >
            Back to Home
          </Link>
          <InstallAppButton label="Install App Now" source="not-found" variant="dark" />
        </div>
      </section>
      <Footer />
    </main>
  );
}
