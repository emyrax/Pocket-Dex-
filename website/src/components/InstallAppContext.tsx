"use client";

import React, { createContext, useContext, useState } from "react";
import { CheckCircle2, Download, ExternalLink, X } from "lucide-react";
import {
  APK_FILENAME,
  APK_GITHUB_RAW_URL,
  APK_LOCAL_URL,
  APK_SIZE_LABEL,
} from "@/data/pocketdexData";
import { Android3DIcon } from "./Icons3D";

interface InstallContextValue {
  triggerInstall: (source?: string) => void;
}

const InstallAppContext = createContext<InstallContextValue>({
  triggerInstall: () => {},
});

export function useInstallApp() {
  return useContext(InstallAppContext);
}

export function InstallAppProvider({ children }: { children: React.ReactNode }) {
  const [toastOpen, setToastOpen] = useState(false);
  const [installSource, setInstallSource] = useState("direct");

  const triggerInstall = (source = "direct") => {
    setInstallSource(source);
    setToastOpen(true);

    // Trigger immediate native browser download of the bundled APK
    const link = document.createElement("a");
    link.href = APK_LOCAL_URL;
    link.setAttribute("download", APK_FILENAME);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  };

  return (
    <InstallAppContext.Provider value={{ triggerInstall }}>
      {children}

      {toastOpen && (
        <div
          role="status"
          aria-live="polite"
          className="fixed bottom-5 right-5 z-50 w-[calc(100%-2.5rem)] max-w-md rounded-2xl border border-violet-300/40 bg-slate-950/95 p-4 text-white shadow-2xl backdrop-blur-xl"
        >
          <div className="flex items-start gap-3">
            <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-emerald-500/15 ring-1 ring-emerald-400/30">
              <Android3DIcon className="h-6 w-6" />
            </div>

            <div className="min-w-0 flex-1">
              <div className="flex items-center justify-between gap-2">
                <p className="flex items-center gap-1.5 text-sm font-semibold text-white">
                  <CheckCircle2 className="h-4 w-4 text-emerald-400" />
                  Downloading PocketDEX APK
                </p>
                <button
                  type="button"
                  onClick={() => setToastOpen(false)}
                  className="rounded-lg p-1 text-slate-400 transition hover:bg-white/10 hover:text-white"
                  aria-label="Close download notice"
                >
                  <X className="h-4 w-4" />
                </button>
              </div>
              <p className="mt-1 text-xs leading-relaxed text-slate-300">
                <span className="font-mono text-emerald-300">{APK_FILENAME}</span>{" "}
                ({APK_SIZE_LABEL}) started via {installSource}. Open the downloaded
                notification on your Android or Solana Seeker device to install.
              </p>

              <div className="mt-3 flex flex-wrap items-center gap-2">
                <a
                  href={APK_LOCAL_URL}
                  download={APK_FILENAME}
                  className="inline-flex items-center gap-1.5 rounded-lg bg-violet-600 px-3 py-1.5 text-xs font-semibold text-white transition hover:bg-violet-500"
                >
                  <Download className="h-3.5 w-3.5" />
                  Retry Download
                </a>
                <a
                  href={APK_GITHUB_RAW_URL}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="inline-flex items-center gap-1.5 rounded-lg border border-white/15 bg-white/5 px-3 py-1.5 text-xs font-medium text-slate-200 transition hover:bg-white/10"
                >
                  GitHub Mirror
                  <ExternalLink className="h-3 w-3" />
                </a>
              </div>
            </div>
          </div>
        </div>
      )}
    </InstallAppContext.Provider>
  );
}

interface InstallButtonProps {
  label?: string;
  source?: string;
  variant?: "dark" | "violet" | "outline";
  className?: string;
}

export function InstallAppButton({
  label = "Install App Now",
  source = "cta",
  variant = "dark",
  className = "",
}: InstallButtonProps) {
  const { triggerInstall } = useInstallApp();

  const variantClasses = {
    dark: "bg-[#0F1225] text-white hover:bg-[#1A1F3D] shadow-lg shadow-slate-900/20",
    violet:
      "bg-gradient-to-r from-[#6D28D9] to-[#7C3AED] text-white hover:from-[#5B21B6] hover:to-[#6D28D9] shadow-lg shadow-violet-600/30",
    outline:
      "border border-slate-300 bg-white text-[#0A0B14] hover:border-violet-400 hover:bg-violet-50/40",
  }[variant];

  return (
    <a
      href={APK_LOCAL_URL}
      download={APK_FILENAME}
      onClick={(e) => {
        e.preventDefault();
        triggerInstall(source);
      }}
      className={`inline-flex items-center justify-center gap-2.5 rounded-full px-6 py-3 text-sm font-semibold tracking-tight transition-all duration-200 active:scale-[0.98] ${variantClasses} ${className}`}
    >
      <Android3DIcon className="h-5 w-5 shrink-0" />
      <span>{label}</span>
    </a>
  );
}
