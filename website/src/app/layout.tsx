import type { Metadata } from "next";
import { Inter, JetBrains_Mono, Plus_Jakarta_Sans } from "next/font/google";
import "./globals.css";
import { InstallAppProvider } from "@/components/InstallAppContext";

const jakarta = Plus_Jakarta_Sans({
  subsets: ["latin"],
  variable: "--font-jakarta",
  weight: ["600", "700", "800"],
});

const inter = Inter({
  subsets: ["latin"],
  variable: "--font-inter",
  weight: ["400", "500", "600", "700"],
});

const mono = JetBrains_Mono({
  subsets: ["latin"],
  variable: "--font-mono",
  weight: ["500", "700"],
});

export const metadata: Metadata = {
  title: "PocketDEX — Gamified Handheld Trading Console for Solana Mobile",
  description:
    "Trade Solana like a handheld console. Built 100% natively in Kotlin for Solana Seeker with CoinGecko live feeds, 4×2 lockscreen volatility widgets, CategoryBasket bulk swaps, and 1-tap MWA signing.",
  icons: {
    icon: "/images/pocketdex_logo.png",
  },
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html
      lang="en"
      className={`${jakarta.variable} ${inter.variable} ${mono.variable}`}
    >
      <body className="min-h-screen bg-[#100D3B] font-sans text-[#0A0B14] selection:bg-violet-200 selection:text-violet-950">
        <InstallAppProvider>
          <div className="mx-auto max-w-[1380px] px-3 py-4 sm:px-6 sm:py-7 lg:px-8">
            <div className="rounded-[34px] bg-white shadow-stage ring-1 ring-white/20">
              {children}
            </div>
          </div>
        </InstallAppProvider>
      </body>
    </html>
  );
}
