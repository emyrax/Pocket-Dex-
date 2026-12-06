import type { Config } from "tailwindcss";

const config: Config = {
  content: [
    "./src/pages/**/*.{js,ts,jsx,tsx,mdx}",
    "./src/components/**/*.{js,ts,jsx,tsx,mdx}",
    "./src/app/**/*.{js,ts,jsx,tsx,mdx}",
  ],
  theme: {
    extend: {
      fontFamily: {
        display: ["var(--font-jakarta)", "system-ui", "sans-serif"],
        sans: ["var(--font-inter)", "system-ui", "sans-serif"],
        mono: ["var(--font-mono)", "monospace"],
      },
      colors: {
        stage: "#100D3B",
        ink: "#0A0B14",
        slateMuted: "#64748B",
        violetPulse: "#6D28D9",
        violetGlow: "#7C3AED",
        solanaMint: "#00D084",
        arcadeGold: "#F59E0B",
      },
      boxShadow: {
        stage: "0 30px 90px -20px rgba(7, 5, 32, 0.55)",
        bento: "0 14px 40px -16px rgba(15, 23, 42, 0.08)",
        violetHalo:
          "0 0 0 12px rgba(124, 58, 237, 0.14), 0 0 0 26px rgba(124, 58, 237, 0.07), 0 18px 36px -8px rgba(109, 40, 217, 0.45)",
      },
      borderRadius: {
        stage: "34px",
        bento: "24px",
      },
    },
  },
  plugins: [],
};

export default config;
