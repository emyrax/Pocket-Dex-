"use client";

import React, { useState } from "react";
import { CheckCircle2, Copy, ExternalLink, Mail, Send } from "lucide-react";
import { Navbar } from "@/components/Navbar";
import { Footer } from "@/components/Footer";
import { InstallAppButton } from "@/components/InstallAppContext";
import { APK_GITHUB_RAW_URL, GITHUB_REPO_URL } from "@/data/pocketdexData";

export default function ContactsPage() {
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [topic, setTopic] = useState("Investor Deck & Seed Inquiry");
  const [message, setMessage] = useState("");
  const [submitted, setSubmitted] = useState(false);
  const [copied, setCopied] = useState(false);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!name.trim() || !email.trim() || !message.trim()) return;
    setSubmitted(true);
  };

  const handleCopyEmail = () => {
    navigator.clipboard?.writeText("founders@pocketdex.app");
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  return (
    <main className="overflow-hidden">
      <Navbar />

      <section className="radar-rings border-b border-slate-100 px-6 pt-12 pb-14 sm:px-10 lg:px-14">
        <div className="mx-auto max-w-4xl">
          <span className="inline-flex items-center gap-2 rounded-full bg-violet-100 px-3.5 py-1 text-xs font-bold text-violet-800">
            <Mail className="h-3.5 w-3.5" />
            Investors, Hackathon Judges &amp; Partners
          </span>
          <h1 className="mt-4 font-display text-4xl font-extrabold tracking-tight text-ink sm:text-6xl leading-[1.06]">
            Let&apos;s Ship Mobile DeFi{" "}
            <span className="bg-gradient-to-r from-[#6D28D9] to-[#7C3AED] bg-clip-text text-transparent">
              Together
            </span>
          </h1>
          <p className="mt-4 text-base text-slate-600">
            Reach out for investor decks, Seeker ecosystem collaborations, or live hackathon verification support.
          </p>
        </div>
      </section>

      <section className="px-6 py-16 sm:px-10 lg:px-14">
        <div className="mx-auto grid max-w-5xl grid-cols-1 gap-10 lg:grid-cols-12">
          {/* Contact Form */}
          <div className="rounded-[24px] border border-slate-200 bg-slate-50/70 p-7 lg:col-span-7">
            {submitted ? (
              <div className="flex flex-col items-start gap-4 py-6">
                <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-emerald-100 text-emerald-700">
                  <CheckCircle2 className="h-6 w-6" />
                </div>
                <h2 className="font-display text-2xl font-extrabold text-ink">
                  Inquiry Recorded
                </h2>
                <p className="text-sm leading-relaxed text-slate-600">
                  Thanks, <span className="font-semibold text-ink">{name}</span>! Your note regarding{" "}
                  <span className="font-semibold text-violet-700">{topic}</span> is ready. For immediate investor follow-ups, email{" "}
                  <a href="mailto:founders@pocketdex.app" className="underline">
                    founders@pocketdex.app
                  </a>
                  .
                </p>
                <button
                  type="button"
                  onClick={() => {
                    setSubmitted(false);
                    setName("");
                    setEmail("");
                    setMessage("");
                  }}
                  className="rounded-full border border-slate-300 bg-white px-5 py-2.5 text-xs font-bold text-ink transition hover:border-violet-400"
                >
                  Send Another Note
                </button>
              </div>
            ) : (
              <form onSubmit={handleSubmit} className="space-y-4">
                <h2 className="font-display text-2xl font-extrabold text-ink">
                  Send a Direct Message
                </h2>
                <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                  <div>
                    <label
                      htmlFor="contact-name"
                      className="block text-xs font-bold text-slate-600"
                    >
                      Your Name
                    </label>
                    <input
                      id="contact-name"
                      type="text"
                      required
                      value={name}
                      onChange={(e) => setName(e.target.value)}
                      placeholder="Alex Mercer"
                      className="mt-1.5 w-full rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm text-ink outline-none focus:border-violet-500"
                    />
                  </div>
                  <div>
                    <label
                      htmlFor="contact-email"
                      className="block text-xs font-bold text-slate-600"
                    >
                      Email Address
                    </label>
                    <input
                      id="contact-email"
                      type="email"
                      required
                      value={email}
                      onChange={(e) => setEmail(e.target.value)}
                      placeholder="alex@fund.xyz"
                      className="mt-1.5 w-full rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm text-ink outline-none focus:border-violet-500"
                    />
                  </div>
                </div>

                <div>
                  <label
                    htmlFor="contact-topic"
                    className="block text-xs font-bold text-slate-600"
                  >
                    Inquiry Type
                  </label>
                  <select
                    id="contact-topic"
                    value={topic}
                    onChange={(e) => setTopic(e.target.value)}
                    className="mt-1.5 w-full rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm text-ink outline-none focus:border-violet-500"
                  >
                    <option>Investor Deck &amp; Seed Inquiry</option>
                    <option>Hackathon Judge Verification</option>
                    <option>Solana Seeker Partnership</option>
                    <option>Trader Feedback / Bug Report</option>
                  </select>
                </div>

                <div>
                  <label
                    htmlFor="contact-msg"
                    className="block text-xs font-bold text-slate-600"
                  >
                    Message
                  </label>
                  <textarea
                    id="contact-msg"
                    rows={4}
                    required
                    value={message}
                    onChange={(e) => setMessage(e.target.value)}
                    placeholder="Tell us what you'd like to discuss..."
                    className="mt-1.5 w-full rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm text-ink outline-none focus:border-violet-500"
                  />
                </div>

                <button
                  type="submit"
                  className="inline-flex items-center gap-2 rounded-full bg-violet-600 px-6 py-3 text-sm font-semibold text-white shadow-md transition hover:bg-violet-700"
                >
                  <Send className="h-4 w-4" />
                  <span>Send Message</span>
                </button>
              </form>
            )}
          </div>

          {/* Right Quick Links & 3-Minute Judge Script */}
          <div className="space-y-5 lg:col-span-5">
            <div className="rounded-[24px] border border-slate-200 bg-white p-6 shadow-sm">
              <h3 className="font-display text-lg font-extrabold text-ink">
                Direct Channels
              </h3>
              <div className="mt-4 space-y-3 text-sm">
                <div className="flex items-center justify-between rounded-xl bg-slate-50 px-4 py-3">
                  <span className="font-mono text-xs font-semibold text-ink">
                    founders@pocketdex.app
                  </span>
                  <button
                    type="button"
                    onClick={handleCopyEmail}
                    className="inline-flex items-center gap-1 text-xs font-bold text-violet-700 hover:text-violet-900"
                  >
                    <Copy className="h-3.5 w-3.5" />
                    {copied ? "Copied!" : "Copy"}
                  </button>
                </div>

                <a
                  href={GITHUB_REPO_URL}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="flex items-center justify-between rounded-xl border border-slate-200 px-4 py-3 font-medium text-ink transition hover:border-violet-300"
                >
                  <span>GitHub Source Repository</span>
                  <ExternalLink className="h-4 w-4 text-slate-400" />
                </a>

                <a
                  href={APK_GITHUB_RAW_URL}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="flex items-center justify-between rounded-xl border border-slate-200 px-4 py-3 font-medium text-ink transition hover:border-violet-300"
                >
                  <span>GitHub Raw APK Download</span>
                  <ExternalLink className="h-4 w-4 text-slate-400" />
                </a>
              </div>

              <div className="mt-5">
                <InstallAppButton
                  label="Install App Now"
                  source="contacts-card"
                  variant="dark"
                  className="w-full"
                />
              </div>
            </div>

            <div className="rounded-[24px] border border-violet-200 bg-violet-50/70 p-6">
              <h3 className="font-display text-base font-extrabold text-violet-950">
                3-Minute Judge Demo Checklist
              </h3>
              <ol className="mt-3 space-y-2 text-xs leading-relaxed text-violet-900">
                <li>1. Tap <strong>Install App Now</strong> to install the native Android APK.</li>
                <li>2. Tilt the <strong>3D Joystick</strong> (15s–1d) to feel PCM audio + haptics.</li>
                <li>3. Connect via <strong>MWA</strong> or test <code className="font-mono">toly.sol</code> in Watch Mode.</li>
                <li>4. Pin the <strong>4×2 Volatility Widget</strong> &amp; preview <strong>CategoryBaskets</strong>.</li>
              </ol>
            </div>
          </div>
        </div>
      </section>

      <Footer />
    </main>
  );
}
