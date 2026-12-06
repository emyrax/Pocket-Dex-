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
        ink: "#0A0B14",
        slateMuted: "#52525B",
        brandYellow: "#FACC15",
        brandGold: "#CA8A04",
        brandGreen: "#16A34A",
        brandRed: "#DC2626",
      },
      boxShadow: {
        bento: "0 14px 40px -16px rgba(10, 11, 20, 0.08)",
        yellowHalo:
          "0 0 0 12px rgba(250, 204, 21, 0.22), 0 0 0 26px rgba(250, 204, 21, 0.10), 0 18px 36px -8px rgba(202, 138, 4, 0.35)",
      },
      borderRadius: {
        bento: "24px",
      },
    },
  },
  plugins: [],
};

export default config;
