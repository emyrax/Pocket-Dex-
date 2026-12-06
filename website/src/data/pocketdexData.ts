export const APK_LOCAL_URL = "/downloads/PocketDEX-app-debug.apk";
export const APK_GITHUB_RAW_URL =
  "https://github.com/emyrax/Pocket-Dex-/raw/refs/heads/main/releases/app-debug.apk";
export const GITHUB_REPO_URL = "https://github.com/emyrax/Pocket-Dex-";
export const APK_FILENAME = "PocketDEX-app-debug.apk";
export const APK_SIZE_LABEL = "22 MB • Android 7.0+ (API 24–36)";

export interface AppModuleItem {
  id: string;
  tabName: string;
  codeName: string;
  tagline: string;
  whatItDoes: string;
  whyItExists: string;
  highlights: string[];
  screenshot?: string;
}

export interface CategoryBasketPreset {
  id: string;
  name: string;
  subtitle: string;
  color: string;
  barHeightPct: number;
  change24h: string;
  constituents: {
    symbol: string;
    name: string;
    weightPct: number;
    priceLabel: string;
  }[];
}

export interface TestimonialItem {
  id: string;
  name: string;
  role: string;
  persona: "Seeker Trader" | "Beginner" | "Builder";
  quote: string;
  metricBadge: string;
  initials: string;
  accentBg: string;
}

export interface RevenueLeverItem {
  id: string;
  title: string;
  metric: string;
  mechanism: string;
  moat: string;
}

export interface CoinGeckoEndpointItem {
  endpoint: string;
  role: string;
  surface: string;
}

export interface ScreenShowcaseItem {
  id: string;
  src: string;
  badge: string;
  title: string;
  subtitle: string;
  writeUp: string;
  accent: "yellow" | "green" | "red" | "black";
}

export const LIVE_CONSOLE_SCREENS: ScreenShowcaseItem[] = [
  {
    id: "trading-deck",
    src: "/images/screen_trading_deck.jpg",
    badge: "01 • Trading Deck",
    title: "Trading Deck (Mainnet 15s)",
    subtitle: "BLEP/USDC +527.40% • 3D Joystick",
    writeUp:
      "Edge-to-edge CoinGecko OHLCV candles, chart-anchored SL -50% / TP +100% risk lines, 15s–1d tactile joystick, and 1-tap Buy Up / Sell Down MWA execution.",
    accent: "yellow",
  },
  {
    id: "markets",
    src: "/images/screen_markets.jpg",
    badge: "02 • Markets",
    title: "Markets & 3D Liquidity",
    subtitle: "Categories + 3D Liquidity Gauges",
    writeUp:
      "Streams 29+ live Solana pairs across Memes, DePIN, Solana AI, and DeFi with real-time GeckoTerminal TVL gauges grading pairs HIGH, MEDIUM, or LOW.",
    accent: "green",
  },
  {
    id: "portfolio",
    src: "/images/screen_portfolio.jpg",
    badge: "03 • Portfolio",
    title: "On-Chain Portfolio",
    subtitle: "SPL USDC, SOL, SGT/SKR & History",
    writeUp:
      "Displays live Mainnet SPL USDC, native SOL, wallet equity, Seeker Genesis Token (SGT) & SKR status badges, and verified on-chain RPC history.",
    accent: "black",
  },
  {
    id: "ranks",
    src: "/images/screen_ranks.jpg",
    badge: "04 • Ranks & Tape",
    title: "On-Chain Tape & Badges",
    subtitle: "Live DEX Ranks & SPL Memo Quests",
    writeUp:
      "Ranks real GeckoTerminal DEX traders on the active pool ($4.1K+ flow leader) alongside claimable immutable on-chain SPL Memo Milestone Badges.",
    accent: "yellow",
  },
  {
    id: "lockscreen-alerts",
    src: "/images/screen_lockscreen_alerts.jpg",
    badge: "05 • Alert Triggers",
    title: "LockscreenAlert Widget Triggers",
    subtitle: "HKR SPIKE +4494.06% • ARMED",
    writeUp:
      "High-priority VISIBILITY_PUBLIC spike banner with Fast Trade (MWA) & Alert Deck actions, configurable 10%–40% thresholds, Auto-Launch Seeker MWA toggle, and 1-tap Pin Widget.",
    accent: "red",
  },
  {
    id: "category-baskets",
    src: "/images/screen_category_baskets.jpg",
    badge: "06 • Sector Baskets",
    title: "CategoryBasket Sector Indexes",
    subtitle: "Memes +6.09% • DePIN • Solana AI",
    writeUp:
      "Buy weighted Solana sector baskets (Memes, DePIN, Solana AI, DeFi, Liquid Staking, Gaming) sourced from CoinGecko /coins/categories with $50–$500 quick chips.",
    accent: "green",
  },
  {
    id: "basket-constituents",
    src: "/images/screen_basket_constituents.jpg",
    badge: "07 • Constituents",
    title: "Memes Constituents & 1-Tap Swap",
    subtitle: "PENGU 35% • BONK 31% • WIF 24%",
    writeUp:
      "Transparent market-cap allocation breakdown (+131.14% 24h basket gain across PENGU, BONK, WIF, and MEMESTONK), custom USDC amount box, and single-click Buy Memes Basket.",
    accent: "yellow",
  },
  {
    id: "homescreen-widget",
    src: "/images/screen_homescreen_widget.jpg",
    badge: "08 • 4×2 Widget",
    title: "4×2 Android Homescreen Widget",
    subtitle: "HKR/USDC +4494.06% • Eq $410.93",
    writeUp:
      "Pinned directly on Android home and lock screens—streaming live CoinGecko spike triggers and equity with an instant red FAST TRADE HKR (MWA) launch button.",
    accent: "red",
  },
];

export const APP_MODULES: AppModuleItem[] = [
  {
    id: "trade",
    tabName: "Trade",
    codeName: "TradingDeckScreen",
    tagline: "Sub-5-second one-handed arcade execution",
    whatItDoes:
      "70%+ edge-to-edge OHLCV candlestick chart, touch-drag crosshairs, chart-anchored ▲ BUY / ▼ SELL markers with SL/TP lines, 3D joystick (15s–1d), 2×2 action pad, lot steppers ($5–$5,000 + custom $ / Sell %), collapsible nav (HIDE NAV), and 1-tap CONNECT WALLET.",
    whyItExists:
      "Replaces slow 40-tab browser DEX workflows with muscle-memory thumb execution the exact second a chart setup triggers.",
    highlights: [
      "3D tactile joystick with haptic ticks",
      "Quest Guard shortfall protection + 1-tap SOL → USDC",
      "Chart-anchored Risk Brackets (SL -50% / TP +100%)",
    ],
    screenshot: "/images/screen_trading_deck.jpg",
  },
  {
    id: "markets",
    tabName: "Markets",
    codeName: "MarketsScreen",
    tagline: "Live CoinGecko discovery with 3D safety gauges",
    whatItDoes:
      "Streams live Solana pairs from CoinGecko filtered by categories (Memes, DePIN, Solana AI, DeFi, Liquid Staking, Gaming), instant symbol/mint search, 24h momentum deltas, and 3D Liquidity Tier gauges (HIGH / MEDIUM / LOW) from GeckoTerminal pools.",
    whyItExists:
      "Eliminates hunting Base58 contract addresses on external explorers and shields newcomers from illiquid, high-slippage traps before signing.",
    highlights: [
      "6 live CoinGecko category filters",
      "GeckoTerminal pool TVL safety grading",
      "Instant symbol & SPL mint resolution",
    ],
    screenshot: "/images/screen_markets.jpg",
  },
  {
    id: "portfolio",
    tabName: "Portfolio",
    codeName: "PortfolioScreen",
    tagline: "Instant P&L truth & 1-tap SOL → USDC exit",
    whatItDoes:
      "Displays live on-chain SPL USDC, native SOL, total equity, Seeker Genesis Token (SGT) & SKR hardware badges, CoinGecko-priced SPL/Token-2022 holdings, 1-tap Convert SOL → USDC via Jupiter v6, 1-tap Sell Holding (MWA), cross-cluster balance hints, and Solana Explorer links.",
    whyItExists:
      "Gives mobile traders immediate portfolio clarity and zero-friction USDC conversions when their mobile wallet holds SOL.",
    highlights: [
      "Mainnet & Devnet cross-cluster balance awareness",
      "1-tap Jupiter v6 SOL → USDC conversion sheet",
      "Token-2022 SGT & SKR hardware verification",
    ],
    screenshot: "/images/screen_portfolio.jpg",
  },
  {
    id: "ranks",
    tabName: "Ranks",
    codeName: "RanksScreen",
    tagline: "Pool competition + immutable SPL Memo badges",
    whatItDoes:
      "Dual-view progression hub: (1) On-Chain Flow Leaderboard (Top Volume & Live Swaps) ranking real GeckoTerminal DEX traders on the active pool with clickable Explorer transactions; (2) 4 progressive Quests claimable as immutable on-chain SPL Memo attestations.",
    whyItExists:
      "Solo trading leads to burnout; live pool competition and verifiable on-chain achievement badges turn disciplined execution into an addictive RPG loop.",
    highlights: [
      "Live GeckoTerminal whale & trader volume tape",
      "User-wallet row highlighting on active pool",
      "Claimable on-chain SPL Memo Milestone Badges",
    ],
    screenshot: "/images/screen_ranks.jpg",
  },
  {
    id: "audio",
    tabName: "Audio",
    codeName: "AudioScreen",
    tagline: "Raw PCM AudioTrack waveform feedback",
    whatItDoes:
      "Configures the custom Android AudioTrack synthesizer (Retro 8-Bit vs. Modern Chime), independent gain sliders (Trade SFX, Dial Ticks, Spike Alerts), haptic motor synchronization, and interactive sound-test pads.",
    whyItExists:
      "Tactile audio-haptic confirmation builds arcade muscle memory and reduces compulsive screen-staring strain.",
    highlights: [
      "Zero external audio files — synthesized in Kotlin PCM",
      "Synced to 3D joystick & trade button presses",
      "Retro 8-Bit & Modern Chime sound packs",
    ],
  },
  {
    id: "widgets",
    tabName: "LockscreenAlert",
    codeName: "PocketDexAlertWidgetProvider",
    tagline: "4×2 Home & Lockscreen volatility triggers + CategoryBaskets",
    whatItDoes:
      "Polls CoinGecko top gainers/losers and arms high-priority VISIBILITY_PUBLIC lockscreen notifications, a native 4×2 keyguard/home widget showing the top mover (HKR/USDC +4494.06%) with a 1-tap FAST TRADE (MWA) deep-link, and 1-tap CategoryBasket Sector Indexes.",
    whyItExists:
      "Ends screen-staring exhaustion—the phone sleeps until a 10%–40% breakout hits, then jumps straight to Seeker MWA signing or diversified sector basket swaps in one tap.",
    highlights: [
      "1-tap in-app AppWidget pinning & 4×2 Homescreen Widget",
      "Configurable 10%, 15%, 25%, and 40% spike rules",
      "CategoryBasket 1-tap weighted swaps (Memes, DePIN, AI, DeFi)",
    ],
    screenshot: "/images/screen_lockscreen_alerts.jpg",
  },
  {
    id: "wallet",
    tabName: "Wallet",
    codeName: "WalletScreen",
    tagline: "1-tap Seeker MWA 2.1.1 & .sol Watch Mode",
    whatItDoes:
      "Authorizes Seeker Seed Vault, Phantom, Solflare, or Backpack via MWA 2.1.1 + SeekerConnect, switches cleanly between Mainnet-Beta and Devnet, triggers 1 SOL Devnet Airdrops, resolves Bonfida .sol domains (e.g., toly.sol) in Watch Mode, and configures optional CoinGecko Analyst/Pro proxy URLs.",
    whyItExists:
      "Eliminates onboarding friction for Solana Mobile users while letting hackathon judges inspect live mainnet portfolios safely in 3 seconds.",
    highlights: [
      "Native solana-wallet:// intent discovery",
      "Built-in Devnet 1 SOL Faucet & Cluster Switch",
      "Zero API keys bundled in the APK",
    ],
  },
];

export const CATEGORY_BASKETS: CategoryBasketPreset[] = [
  {
    id: "memes",
    name: "Solana Memes",
    subtitle: "High-velocity culture & community liquidity",
    color: "#EAB308",
    barHeightPct: 86,
    change24h: "+18.4%",
    constituents: [
      { symbol: "WIF", name: "dogwifhat", weightPct: 35, priceLabel: "$2.41" },
      { symbol: "BONK", name: "Bonk", weightPct: 30, priceLabel: "$0.000031" },
      { symbol: "POPCAT", name: "Popcat", weightPct: 20, priceLabel: "$1.18" },
      { symbol: "PUMP", name: "Pump Ecosystem", weightPct: 15, priceLabel: "$0.00222" },
    ],
  },
  {
    id: "ai",
    name: "Solana AI",
    subtitle: "Decentralized inference & agent tokens",
    color: "#0A0B14",
    barHeightPct: 78,
    change24h: "+14.2%",
    constituents: [
      { symbol: "RENDER", name: "Render", weightPct: 40, priceLabel: "$7.84" },
      { symbol: "GRASS", name: "Grass", weightPct: 30, priceLabel: "$2.65" },
      { symbol: "AI16Z", name: "ai16z", weightPct: 20, priceLabel: "$0.89" },
      { symbol: "ARC", name: "AI Rig Complex", weightPct: 10, priceLabel: "$0.34" },
    ],
  },
  {
    id: "depin",
    name: "Solana DePIN",
    subtitle: "Physical wireless, mapping & compute",
    color: "#16A34A",
    barHeightPct: 68,
    change24h: "+9.7%",
    constituents: [
      { symbol: "HNT", name: "Helium", weightPct: 40, priceLabel: "$6.12" },
      { symbol: "IO", name: "io.net", weightPct: 30, priceLabel: "$2.48" },
      { symbol: "MOBILE", name: "Helium Mobile", weightPct: 20, priceLabel: "$0.0014" },
      { symbol: "HONEY", name: "Hivemapper", weightPct: 10, priceLabel: "$0.082" },
    ],
  },
  {
    id: "defi",
    name: "Solana DeFi",
    subtitle: "Core DEX, aggregator & perpetual rails",
    color: "#DC2626",
    barHeightPct: 62,
    change24h: "+7.5%",
    constituents: [
      { symbol: "JUP", name: "Jupiter", weightPct: 35, priceLabel: "$1.06" },
      { symbol: "RAY", name: "Raydium", weightPct: 30, priceLabel: "$4.92" },
      { symbol: "ORCA", name: "Orca", weightPct: 20, priceLabel: "$3.74" },
      { symbol: "DRIFT", name: "Drift", weightPct: 15, priceLabel: "$1.28" },
    ],
  },
  {
    id: "lst",
    name: "Liquid Staking",
    subtitle: "Yield-bearing SOL validator baskets",
    color: "#15803D",
    barHeightPct: 54,
    change24h: "+5.1%",
    constituents: [
      { symbol: "JitoSOL", name: "Jito Staked SOL", weightPct: 45, priceLabel: "$218.40" },
      { symbol: "mSOL", name: "Marinade SOL", weightPct: 30, priceLabel: "$226.10" },
      { symbol: "bSOL", name: "BlazeStake SOL", weightPct: 25, priceLabel: "$211.80" },
    ],
  },
];

export const REVENUE_LEVERS: RevenueLeverItem[] = [
  {
    id: "routing",
    title: "Atomic Aggregator Routing Fee",
    metric: "5–15 bps",
    mechanism:
      "Protocol integrator basis-point fee settled atomically inside Mainnet Jupiter v6 swap instructions with zero off-chain billing overhead.",
    moat: "Direct per-trade revenue on every single spot fill and multi-leg CategoryBasket swap.",
  },
  {
    id: "vip",
    title: "Seeker / SKR Hardware VIP Tier",
    metric: "0 bps VIP",
    mechanism:
      "On-chain Token-2022 Seeker Genesis Token (SGT) & SKR holders automatically unlock fee-free swaps, priority RPC lanes, and faster spike polling.",
    moat: "Drives massive hardware distribution flywheel across Solana Seeker pre-orders and mobile buyers.",
  },
  {
    id: "pro",
    title: "Pro Telemetry & Index Subscription",
    metric: "Monthly Tier",
    mechanism:
      "Hosted CoinGecko Analyst/Pro proxy backend unlocks multi-token lockscreen volatility rules and scheduled CategoryBasket allocations.",
    moat: "Recurring SaaS margin atop transactional DEX volume with zero API keys inside the APK.",
  },
  {
    id: "hardware",
    title: "Phone-Only Hardware Moat",
    metric: "100% Native",
    mechanism:
      "Webviews cannot synthesize sub-millisecond AudioTrack PCM waveforms paired to Android haptics, keyguard widgets, or Seeker Seed Vault intents.",
    moat: "Defensible native UX impossible to clone via Bubblewrap PWAs or browser DEX wrappers.",
  },
];

export const COINGECKO_ENDPOINTS: CoinGeckoEndpointItem[] = [
  {
    endpoint: "/api/v3/coins/markets",
    role: "Solana ecosystem pairs, spot prices, 24h momentum",
    surface: "MarketsScreen + TradingDeck",
  },
  {
    endpoint: "/api/v3/coins/categories",
    role: "Live sector categorization (Memes, DePIN, Solana AI, DeFi)",
    surface: "CategoryBasket + Markets",
  },
  {
    endpoint: "/api/v3/coins/list?include_platform=true",
    role: "Instant Solana SPL mint address resolution",
    surface: "Jupiter v6 Swap Routing",
  },
  {
    endpoint: "/api/v3/coins/top_gainers_losers",
    role: "24h breakout & volatility spike detection",
    surface: "LockscreenAlert + 4×2 Widget",
  },
  {
    endpoint: "/api/v3/simple/token_price/solana",
    role: "Real-time SPL & Token-2022 USD portfolio valuation",
    surface: "PortfolioScreen + Widget Equity",
  },
  {
    endpoint: "/onchain/networks/solana/trending_pools",
    role: "Live DEX pool TVL & 3D liquidity safety grading",
    surface: "MarketsScreen Liquidity Gauges",
  },
  {
    endpoint: "/onchain/networks/solana/pools/{pool}/ohlcv/{tf}",
    role: "OHLCV candlestick history for 15s–1d joystick tilts",
    surface: "TradingDeck Chart Canvas",
  },
  {
    endpoint: "/onchain/networks/solana/pools/{pool}/trades",
    role: "Live trader volume & buy/sell tape aggregation",
    surface: "RanksScreen On-Chain Leaderboard",
  },
];

export const TESTIMONIALS: TestimonialItem[] = [
  {
    id: "t1",
    name: "Marcus Vance",
    role: "Solana Seeker Early Adopter",
    persona: "Seeker Trader",
    quote:
      "The 4×2 lockscreen widget caught a +38% Solana AI breakout while I was grabbing coffee. One tap popped Seeker Seed Vault and filled my order before desktop DEX tabs even loaded.",
    metricBadge: "3.8s Lockscreen → Fill",
    initials: "MV",
    accentBg: "#0A0B14",
  },
  {
    id: "t2",
    name: "Elena Rostova",
    role: "Mobile DeFi Analyst",
    persona: "Builder",
    quote:
      "Replacing 40 tiny browser buttons with a 3D timeframe joystick and bold SL -50% / TP +100% bracket lines completely killed my late-night chart fatigue.",
    metricBadge: "Zero Tab Overload",
    initials: "ER",
    accentBg: "#16A34A",
  },
  {
    id: "t3",
    name: "Devon Takahashi",
    role: "First-Time On-Chain Trader",
    persona: "Beginner",
    quote:
      "Normal DEXs scared me off with Base58 mints and weird slippage math. PocketDEX let me buy a weighted Solana DePIN basket in one button press and blocked an oversized order automatically.",
    metricBadge: "1-Tap Sector Basket",
    initials: "DT",
    accentBg: "#CA8A04",
  },
  {
    id: "t4",
    name: "Kofi Mensah",
    role: "Solana Mobile Ecosystem Reviewer",
    persona: "Builder",
    quote:
      "Zero Bubblewrap webviews, real PCM AudioTrack waveforms synced to haptics, and zero CoinGecko API keys bundled in the APK. This is how native mobile Web3 should feel.",
    metricBadge: "100% Native Kotlin",
    initials: "KM",
    accentBg: "#DC2626",
  },
  {
    id: "t5",
    name: "Sora Lindqvist",
    role: "Active Memecoin Scalper",
    persona: "Seeker Trader",
    quote:
      "Having only SOL in my mobile wallet used to stall my trades. The built-in SOL → USDC converter and Quest Guard shortfall modal turned dead ends into instant 1-tap fixes.",
    metricBadge: "1-Tap SOL → USDC",
    initials: "SL",
    accentBg: "#15803D",
  },
  {
    id: "t6",
    name: "Noah Chen",
    role: "On-Chain Leaderboard Climber",
    persona: "Seeker Trader",
    quote:
      "Seeing real GeckoTerminal pool volume ranks alongside claimable SPL Memo milestone badges turns everyday spot trades into an actual handheld game loop.",
    metricBadge: "On-Chain Memo Badges",
    initials: "NC",
    accentBg: "#0A0B14",
  },
];
