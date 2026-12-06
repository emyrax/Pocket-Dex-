import React from "react";
import { Database, Lock, Smartphone } from "lucide-react";
import { Navbar } from "@/components/Navbar";
import { Footer } from "@/components/Footer";
import { InstallAppButton } from "@/components/InstallAppContext";
import { COINGECKO_ENDPOINTS } from "@/data/pocketdexData";
import { Shield3DIcon } from "@/components/Icons3D";

export default function AboutPage() {
  return (
    <main className="overflow-hidden">
      <Navbar />

      <section className="radar-rings border-b border-slate-100 px-6 pt-12 pb-14 sm:px-10 lg:px-12">
        <div className="mx-auto max-w-4xl">
          <div className="flex items-center gap-3">
            <img
              src="/images/pocketdex-logo.jpg"
              alt="PocketDEX Logo"
              className="h-12 w-12 rounded-full object-cover ring-2 ring-yellow-400 shadow-sm"
            />
            <span className="rounded-full bg-green-100 px-3 py-1 text-xs font-bold text-green-800">
              Built 100% Natively for Android &amp; Solana Seeker
            </span>
          </div>
          <h1 className="mt-4 font-display text-4xl font-extrabold tracking-tight text-ink sm:text-6xl leading-[1.06]">
            Data Transparency Meets{" "}
            <span className="inline-block rounded-2xl bg-yellow-400 px-3 py-0.5 text-black">
              Zero-Key Security
            </span>
          </h1>
          <p className="mt-5 text-base leading-relaxed text-neutral-600 sm:text-lg">
            PocketDEX was engineered from day one as a native Jetpack Compose Material 3 hardware console—never a wrapped PWA, never storing API secrets inside the APK, and always keeping custody inside your device wallet.
          </p>
        </div>
      </section>

      {/* 8 CoinGecko & GeckoTerminal Endpoints */}
      <section className="border-b border-slate-100 px-6 py-16 sm:px-10 lg:px-14">
        <div className="mx-auto max-w-5xl">
          <div className="flex items-center gap-2.5 text-green-600">
            <Database className="h-5 w-5" />
            <span className="font-mono text-xs font-bold uppercase tracking-wider">
              Powered by CoinGecko &amp; GeckoTerminal
            </span>
          </div>
          <h2 className="mt-2 font-display text-3xl font-extrabold tracking-tight text-ink">
            8 Live Endpoints Driving Every Screen
          </h2>

          <div className="mt-6 overflow-x-auto rounded-2xl border border-neutral-200">
            <table className="w-full text-left text-sm">
              <thead className="bg-neutral-50 text-xs font-bold uppercase tracking-wider text-neutral-500">
                <tr>
                  <th className="px-5 py-3.5">Endpoint</th>
                  <th className="px-5 py-3.5">Product Role</th>
                  <th className="px-5 py-3.5">UI Surface</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-neutral-100 bg-white">
                {COINGECKO_ENDPOINTS.map((ep) => (
                  <tr key={ep.endpoint}>
                    <td className="px-5 py-3.5 font-mono text-xs font-bold text-green-700">
                      {ep.endpoint}
                    </td>
                    <td className="px-5 py-3.5 text-slate-600">{ep.role}</td>
                    <td className="px-5 py-3.5 font-semibold text-ink">{ep.surface}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </section>

      {/* Security & Native SDK Stack */}
      <section className="px-6 py-16 sm:px-10 lg:px-14">
        <div className="mx-auto grid max-w-5xl grid-cols-1 gap-6 md:grid-cols-2">
          <div className="rounded-[24px] border border-slate-200 bg-slate-50/75 p-7">
            <Shield3DIcon className="h-12 w-12" />
            <h3 className="mt-4 font-display text-2xl font-extrabold text-ink">
              Zero-Key APK Proxy Architecture
            </h3>
            <p className="mt-3 text-sm leading-relaxed text-slate-600">
              PocketDEX executes cleanly against public CoinGecko v3 &amp; GeckoTerminal endpoints out of the box with <span className="font-mono font-semibold text-ink">dependenciesInfo &#123; includeInApk = false &#125;</span>. Optional Analyst/Pro keys remain isolated inside our Node proxy (<span className="font-mono text-xs">proxy/server.mjs</span>) and never ship inside the binary.
            </p>
          </div>

          <div className="rounded-[24px] border border-neutral-200 bg-neutral-50/75 p-7">
            <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-yellow-400 text-black">
              <Smartphone className="h-6 w-6" />
            </div>
            <h3 className="mt-4 font-display text-2xl font-extrabold text-ink">
              Solana Mobile Stack
            </h3>
            <ul className="mt-3 space-y-2 text-sm text-slate-600">
              <li className="flex items-center gap-2">
                <Lock className="h-4 w-4 text-green-600" />
                <span><strong className="text-ink">MWA 2.1.1 + SeekerConnect 0.2.0:</strong> Native Seed Vault authorization</span>
              </li>
              <li className="flex items-center gap-2">
                <Lock className="h-4 w-4 text-green-600" />
                <span><strong className="text-ink">Jupiter v6 Swap API:</strong> Single &amp; multi-leg CategoryBasket execution</span>
              </li>
              <li className="flex items-center gap-2">
                <Lock className="h-4 w-4 text-green-600" />
                <span><strong className="text-ink">Token-2022 + SPL Memo + SNS:</strong> SGT VIP, badges &amp; .sol Watch Mode</span>
              </li>
            </ul>
          </div>
        </div>

        <div className="mt-10 text-center">
          <InstallAppButton label="Install App Now" source="about-bottom" variant="dark" />
        </div>
      </section>

      <Footer />
    </main>
  );
}
