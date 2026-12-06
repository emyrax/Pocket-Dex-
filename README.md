<div align="center">
  <img src="docs/pocketdex_logo.png" alt="PocketDEX Transparent Cyber-Lynx Mascot Logo" width="160" />

  <h1>PocketDEX</h1>
  <p><strong>The Native Solana Mobile Handheld Trading Terminal &amp; Tactile Execution Engine</strong></p>
  <p>
    Built natively in Kotlin + Jetpack Compose for <strong>Solana Mobile Seeker</strong> and powered end-to-end by
    <strong>CoinGecko</strong>, <strong>GeckoTerminal</strong>, <strong>Jupiter v6</strong>, and <strong>Mobile Wallet Adapter (MWA 2.1.1)</strong>.
  </p>

  <p>
    <a href="https://github.com/emyrax/Pocket-Dex-/raw/refs/heads/main/releases/app-debug.apk"><strong> click to Install APP</strong></a> &bull;
    <a href="https://www.coingecko.com/en/api"><strong>Powered by CoinGecko API</strong></a> &bull;
    <a href="https://www.geckoterminal.com"><strong>GeckoTerminal On-Chain Pools</strong></a> &bull;
    <a href="https://docs.solanamobile.com"><strong>Solana Mobile MWA &amp; Seeker</strong></a>
  </p>
</div>

---

## Quick Submission Links (Superteam Earn — Solana Mobile × CoinGecko Track)

| Artifact | Status / Link |
| :--- | :--- |
| **Installable Android APK** | [`app/build/outputs/apk/debug/app-debug.apk`](app/build/outputs/apk/debug/app-debug.apk) &bull; [`releases/app-debug.apk`](releases/app-debug.apk) &bull; [Direct GitHub APK](https://github.com/emyrax/Pocket-Dex-/blob/main/app/build/outputs/apk/debug/app-debug.apk) |
| **3-Minute Demo Video (Phone Capture)** | `[3-Minute Demo Video URL (YouTube / Loom / Drive) — Record on Android/Seeker Device]` |
| **Source Repository** | [https://github.com/emyrax/Pocket-Dex-](https://github.com/emyrax/Pocket-Dex-) (`main` branch) |
| **Package / Application ID** | `com.aistudio.pocketdex.kzvqmr` (`minSdk 24` / `targetSdk 36`) |
| **Build Window Declaration** | **Greenfield Hackathon Build (Dec 1 – Dec 15)** — Engineered from scratch for this track. |

---

## Why PocketDEX Wins Mobile DeFi

Desktop DEX aggregators cram 40 charts, floating sidebars, and copy-pasted browser iframes onto a 6.5-inch screen. When a Solana token moves 25% in three minutes while you are away from your desk, mobile web wrappers fail on latency, touch precision, and signing ergonomics.

**PocketDEX** reimagines the phone itself as a purpose-built **pocket trading console**:

- **The Problem:** Mobile traders suffer a **4-step friction tax** (open mobile browser -> connect clunky wallet extension -> lose screen space to chrome -> approve blind swaps without Stop-Loss/Take-Profit targets or tick-level feedback).
- **The Solution:** A **one-handed, zero-wrapper native Android terminal** where **70%+ of the viewport** is dedicated to a high-contrast TradingView-style candlestick viewport driven by live CoinGecko + GeckoTerminal feeds, paired with a **3D arcade joystick**, **3D directional Buy/Sell switches**, haptic detents, risk-management guardrails (`SL / TP`), **LockscreenAlert Widget Triggers**, **CategoryBasket** 1-tap sector index swaps, and hardware wallet signing locked cleanly on **Solana Devnet** via **Seeker Seed Vault / MWA**.
- **Target User:** Active Solana mobile traders, memecoin/DePIN momentum scalpers, newcomers intimidated by desktop multi-tab DEXs, and Solana Seeker hardware owners who check markets 30+ times a day.
- **Business Model & Unit Economics:**
  1. **Aggregator Fee Routing (Sustainable Take Rate):** Zero-markup transparent routing or configurable 5–15 bps protocol integrator fee on production swaps settled atomically inside the user-signed transaction.
  2. **Seeker & SKR Hardware Loyalty Tier:** On-chain verification of the **Seeker Genesis Token (SGT)** and **SKR** balance unlocks zero-platform-fee execution, faster sub-minute refresh cadences via proxy tiers, and priority RPC routing.
  3. **Pro Telemetry Subscription:** Power-user tier for hosted CoinGecko Analyst/Pro proxy endpoints, multi-pair lockscreen alerts, thematic CategoryBasket rebalancing, and hardware-signed on-chain performance attestations.

### Gamified, Robinhood-Style Handheld DEX (Core MVP Philosophy)
> **"PocketDEX brings a gamified, Robinhood-style handheld trading experience to Solana DeFi—turning intimidating multi-tab DEX charts, slippage tables, and swap dialogs into an intuitive, arcade-clean MVP that any newcomer can master in seconds."**

Conventional DEXs bury beginners under nested orderbooks, 12 competing browser tabs, raw token mint hashes, and cryptic gas sliders. **As a core MVP feature, PocketDEX makes on-chain trading playful, tactile, and accessible:**
- **Zero-Tab Console Ergonomics:** Everything needed to trade lives on one handheld screen—a **70%+ LCD chart**, a **3D Arcade Joystick (`15s`–`1d`)**, **3D Green Up (`BUY`) / Red Down (`SELL`)** hardware buttons, a prominent red **`LOCKSCREEN ALERT`** button, instant `$` size & Sell `%` presets, and visual **Stop-Loss / Take-Profit** brackets.
- **Gamified Progression & Sensory Feedback:** Unlocked milestones (volume tiers, win streaks, SGT hardware verification), synthesized 8-bit/modern chime audio cues, and real haptic joystick detents reward disciplined trading rather than overwhelming newbies with spreadsheets.
- **One-Tap Diversification via CategoryBasket:** Instead of forcing beginners to research 20 micro-caps individually, **CategoryBasket** lets users tap a sector (*Memes*, *DePIN*, *Solana AI*, *DeFi*, *Liquid Staking*, *Gaming*) powered by CoinGecko `/coins/categories` and execute a weighted basket in one Devnet MWA signature.

### Why PocketDEX Is Deeply Useful (Real Problem → Daily Edge)
Every active Solana trader checks token prices on their phone 20–40 times per day, yet executing a disciplined swap away from a desktop currently means either:
- **Pinch-zooming cluttered browser DEX pages** inside an in-app wallet browser (burning 45–90 seconds per trade while slippage shifts against them), or
- **Handing custody of private keys to opaque Telegram bots**, losing visual candlestick context and Stop-Loss / Take-Profit discipline.

PocketDEX fixes the real daily pain for mobile-first Solana traders:
- **Sub-5-Second Execution Loop:** Launch straight into a 70%+ candlestick viewport, step your USD trade size (`$25` → `$2,500`), inspect live pool liquidity tiers (`HIGH` / `MEDIUM` / `LOW` powered by GeckoTerminal reserves), arm **SL / TP risk brackets**, and tap **Buy** or **Sell** for direct hardware-keyed **MWA / Seed Vault** signing.
- **Visual Trade Accountability:** Unlike blind swap forms, PocketDEX anchors every executed trade directly onto the live candlestick chart with green `▲ BUY` and red `▼ SELL` pointers plus projected Stop-Loss and Take-Profit price lines—eliminating "where did I enter?" guesswork on mobile.
- **Instant Portfolio Audit & Exit:** On the Portfolio tab, traders see real Token-2022/SPL holdings priced live by CoinGecko and can unwind any position back into USDC in one tap via Jupiter v6.

### Will Users Come Back Next Week? (Day-7 & Weekly Retention Loops)
Yes—PocketDEX is engineered for **habitual weekly and daily return**, not one-time hackathon curiosity:
1. **Live Portfolio & Holding Valuation Check-Ins:** Because **Portfolio** tracks real on-chain SPL/Token-2022 balances, SOL equity, **SKR** rewards, and CoinGecko 24h changes in one clean OLED view, users return daily to monitor unrealized moves and one-tap exit into USDC.
2. **Chart-Anchored Open Risk Brackets & Entry Memory:** Traders who enter positions via PocketDEX keep coming back to watch their plotted green/red entry pointers and SL/TP horizontal lines against live `15s`–`1d` CoinGecko/GeckoTerminal candles.
3. **Muscle-Memory Tactile Speed:** Once a trader experiences zero-look timeframe switching via the haptic `RotaryTimeframeDial` (`15s`–`1d`) paired with `HIDE / SHOW NAV` full-viewport charting, going back to sluggish mobile web tabs feels broken.
4. **On-Chain Flow Tape & Verifiable Memo Milestones:** Watching real-time GeckoTerminal pool whales in **On-Chain Flow** and unlocking verifiable SPL Memo milestone badges creates continuous discovery and progression across trading sessions.
5. **Seeker & SKR Native Utility:** Verified **Seeker Genesis Token (SGT)** holders get recognized on-chain directly inside their wallet & portfolio cards, anchoring PocketDEX as the flagship daily trading console on Solana Seeker devices.

### Why This Cannot Be Replicated Anywhere Else (Hardware & Phone-Only Moat)
A web app, Chrome extension, or cross-platform WebView wrapper **fundamentally cannot replicate PocketDEX**:
- **Synchronized Hardware Haptics + Synthesized Console Audio:** Web browsers restrict low-latency raw PCM audio synthesis and do not expose crisp detent-synced hardware vibration motors matched degree-for-degree to a physical-feel rotary dial (`HapticFeedbackType.TextHandleMove` + `AudioTrack` waveform synthesis).
- **Direct OS Intent Handshake with Seeker Seed Vault (MWA 2.1.1):** PocketDEX binds natively to `MobileWalletAdapter` + `MwaSeekerLink` (`seeker-connect:0.2.0`), triggering hardware-backed secure enclave signing on Android/Seeker with zero clipboard exposure or browser bridge overhead.
- **Edge-to-Edge Container Geometry Built for Human Thumbs:** Rather than shrinking a 16:9 desktop chart above scattered form fields, Jetpack Compose splits the OLED screen deterministically—dedicating **70%–73% to candlestick telemetry** and locking all controls (**Buy**, **Sell**, **SL/TP**, **Rotary Dial**, **Steppers**, **Connect Wallet**) inside the ergonomic lower thumb zone, with a collapsible bottom bar (`HIDE / SHOW NAV`).
- **Real On-Chain Token-2022 Hardware Identity Check:** Native RPC inspection verifies `GT22s89n...` Seeker Genesis Group membership and `SKR` balances right alongside Jupiter v6 execution—bridging Solana Mobile hardware identity directly with live CoinGecko intelligence.

### Why PocketDEX Is the Best Mobile Trading Solution
| Dimension | Mobile Browser DEXs | Custodial Telegram Bots | Generic Portfolio Trackers | **PocketDEX (Native Android / Seeker)** |
| :--- | :--- | :--- | :--- | :--- |
| **Chart Viewport Allocation** | Cramped (`~30–40%` behind URL bars & menus) | None (text-only blind execution) | Basic line sparkline only | **70%+ Edge-to-Edge TradingView-style OHLCV + SL/TP brackets** |
| **Custody & Security** | Frequent wallet-browser disconnects | Centralized server holds private keys | Read-only (no trading) | **100% Non-Custodial Hardware Seed Vault / MWA 2.1.1** |
| **Real-Time Market Intelligence** | Fragmented quotes | Minimal token stats | Delayed snapshots | **7 CoinGecko + GeckoTerminal endpoints + Jupiter v6 + liquidity tiers** |
| **Mobile Ergonomics** | Desktop UI shrunk onto phone | Typing `/buy` slash commands | Passive scrolling | **One-handed thumb deck, haptic rotary dial, audio cues, Watch `.sol`** |
| **Seeker Hardware Native** | No | No | No | **Yes — Verified Token-2022 SGT + SKR balance + dApp Store ready** |

---

## 2. Dedicated Pitch to Solana Mobile (Ground-Up Technical Breakdown)

> **Our Core Promise to Solana Mobile:** PocketDEX is *not* a React Native / WebView port of a desktop web app. It was architected strictly through the **phone-only lens** — taking full advantage of Android edge-to-edge rendering, hardware haptic motors, Media3/AudioTrack synthesis, and native Mobile Wallet Adapter signing.

### Why It Only Makes Sense on a Phone
1. **Thumb-Arc Ergonomics & Console Split (`70%+` Graph Viewport):** The upper LCD bezel occupies 70–73% of the screen while the compact lower hardware deck puts **3D Green/Red Buy & Sell (`▲/▼`)**, the **Large Red `LOCKSCREEN ALERT` Button**, **SL/TP**, the **3D Arcade Joystick (`15s` -> `1d`)**, **Order Stepper (`↑ / ↓`)**, and **Connect Devnet Wallet** strictly in the lower thumb zone. A collapsible yellow-and-black pill navigation bar (`HIDE / SHOW NAV`) expands the trading surface on demand.
2. **Android Lockscreen & Homescreen Widget Triggers (`LockscreenAlert`):** `PocketDexAlertWidgetProvider` (`android:widgetCategory="home_screen|keyguard"`) + `VISIBILITY_PUBLIC` lockscreen notifications watch CoinGecko `/coins/top_gainers_losers` spikes and deep-link straight from the lockscreen into **Seeker Connect / MWA** fast-trade execution on Devnet.
3. **Haptic + Acoustic Muscle Memory:** Every directional tilt of the Joystick fires `HapticFeedbackType.TextHandleMove` synchronized with synthesized retro 8-bit / modern chime pulses (`SoundCueManager.kt`), letting traders switch timeframes or confirm order steps by feel without taking their eyes off the candles.
4. **Hardware Keystore Custody via Seed Vault:** Native Android intents launch MWA 2.1.1 / Seeker Connect directly into Seed Vault or Phantom/Solflare—no clipboard seed pasting, no browser extension popups.

### How Solana Mobile & On-Chain Programs Are Integrated (`SolanaDevnetManager.kt`)
PocketDEX locks all wallet sessions and transaction execution strictly to **Solana Devnet** (`https://api.devnet.solana.com`), zero mock state:

| Layer / Program | On-Chain Address / SDK | Exact Usage in PocketDEX |
| :--- | :--- | :--- |
| **Mobile Wallet Adapter** | `com.solanamobile:mobile-wallet-adapter-clientlib-ktx:2.1.1` | Native `transact(ActivityResultSender)` session authorization locked to `Solana.Devnet`, auth token reuse, and Base58 pubkey capture (`WalletActionOutcome`). |
| **Seeker Connect Link** | `com.solanamobile:seeker-connect:0.2.0` | Detects certified Seeker Seed Vault availability via `MwaSeekerLink.walletAvailability(SeekerConnectConfig)` before connection and widget fast-trade launches. |
| **Seeker Genesis Token (SGT)** | `GT22s89nU4iWFkNXj1Bw6uYhJJWDRPpShHt4Bk8f99Te` | Real-time Token-2022 inspection (`getTokenAccountsByOwner` + `getAccountInfo` `jsonParsed`) checking zero-decimal mints for SGT verification. |
| **SKR Ecosystem Token** | `SKRbvo6Gf7GondiT3BbTfuRDPqLWei4j2Qy2NPGZhW3` | Reads live SPL balance for SKR alongside SGT status inside Portfolio & Wallet cards. |
| **CategoryBasket & Order Attestations** | `MemoSq4gqABAXKb96qnH8TysNcWxMyWCqXgDLGmfcHr` + `ComputeBudget111111111111111111111111111111` | Signs & confirms real Solana Devnet single-order, **CategoryBasket** multi-constituent sector index orders (`PocketDEX:BASKET:...`), and milestone attestations verifiable on Solana Devnet Explorer. |
| **Jupiter Quote Impact Telemetry** | `JUP6LkbZbjS1jKKwapdHNy74zcZ3tLUZoi5QNyVTaV4` | Live liquidity/price-impact preview alongside CoinGecko pool reserves prior to Devnet signing. |
| **SPL Token & Token-2022** | `TokenkegQfeZyiNwAJbNbGKPFXCWuBvf9Ss623VQ5DA` / `TokenzQdBNbLqP5VEhdkAS6EPFLC1PHnBqCXEpPxuEb` | Queries Devnet SPL & Token-2022 balances, 1 SOL Devnet Faucet airdrops, and recent confirmed signatures. |
| **Bonfida `.sol` SNS** | `getProgramAccounts` + SHA-256 domain hashing | Allows any judge or user to type `toly.sol` (or any Base58 key) in **Watch Mode** to audit real SPL holdings and recent signatures immediately. |

### Solana dApp Store Readiness Checklist
- **Adaptive Monochrome & Full-Color Brand Identity:** Custom cyber-lynx foreground emblem matched to `#0E1420` adaptive background (`mipmap-anydpi-v26/ic_launcher.xml`, all 5 DPI densities + round icons).
- **Minimal Permissions:** Requests only `INTERNET`, `ACCESS_NETWORK_STATE`, and `VIBRATE` — zero invasive storage, location, or camera permissions.
- **Zero-Key APK Hygiene:** `dependenciesInfo { includeInApk = false; includeInBundle = true }`, no hardcoded API secrets, and no mock wallet bypasses.

---

## 3. Dedicated Pitch to CoinGecko (Ground-Up Data Architecture)

> **Our Core Promise to CoinGecko:** CoinGecko is not a cosmetic ticker sticker on PocketDEX—it is the **structural backbone** of market discovery, pool routing, chart construction, portfolio accounting, and slippage protection.

### How CoinGecko & GeckoTerminal APIs Drive Every Screen (`MarketRepository.kt`)

| CoinGecko / GeckoTerminal Endpoint | Where It Runs in PocketDEX | Product Decision Driven by This Data |
| :--- | :--- | :--- |
| **`/api/v3/coins/top_gainers_losers`** | LockscreenAlert Engine & Widget | Evaluates 24h top gainers & losers to trigger `VISIBILITY_PUBLIC` lockscreen alerts and populate the 1-tap `PocketDexAlertWidgetProvider` fast-trade widget. |
| **`/api/v3/coins/categories`** | Markets Chips + **CategoryBasket** Screen | Dynamically syncs category health & powers 1-tap weighted sector baskets (*Memes*, *DePIN*, *Solana AI*, *DeFi*, *Liquid Staking*, *Gaming*). |
| **`/api/v3/coins/list?include_platform=true`** | Background SPL Mint Resolver | Resolves canonical Solana SPL mint addresses for every CoinGecko token ID so quotes & orders always target authentic on-chain mints. |
| **`/api/v3/coins/markets?category=solana-ecosystem`** | Markets Feed & Pair Selector | Populates live USD price, 24h delta %, market cap, 24h volume, and official token icons (`AsyncImage`). |
| **`/api/v2/networks/solana/trending_pools` & `/pools`** | Markets + Liquidity Safety Engine | Pulls real DEX pool reserves (`reserve_in_usd`) and 24h pool volume to classify **HIGH / MEDIUM / LOW** liquidity tiers and drive `SlippageCalculator`. |
| **`/api/v2/networks/solana/pools/{pool}/ohlcv/{tf}`** & **`/api/v3/coins/{id}/ohlc`** | Trading Deck Chart Viewport | Renders real multi-timeframe candlesticks (`15s` live tick merge, `1m`, `5m`, `15m`, `1h`, `4h`, `1d`) with interactive OHLC crosshair & SL/TP overlays. |
| **`/api/v3/simple/price`** & **`/api/v3/simple/token_price/solana`** | Live Spot Loop & Portfolio Screen | Streams 8–10s live spot ticks for the active chart and prices every SPL token account held in the user's connected wallet (`usdcValue = uiAmount * cgUsdPrice`). |
| **`/api/v2/networks/solana/pools/{pool}/trades`** | Ranks / On-Chain Flow Tape | Streams real trader addresses, buy/sell flow, USD size, and clickable Solana Explorer transaction links. |

Built cleanly using official CoinGecko AI engineering documentation: [CoinGecko Agent Skill](https://docs.coingecko.com/ai-integration/agent-skill) and [CoinGecko Docs MCP](https://docs.coingecko.com/ai-integration/docs-mcp).

### CoinGecko Attribution Compliance Matrix
All price, pool, widget, basket, and valuation surfaces strictly display visible, legible (`>= 10sp`) attribution linked directly to **`https://www.coingecko.com/en/api`**:
- **Trading Deck (`UsdcChartViewport`):** Clickable `Powered by CoinGecko ↗` overlay inside the chart LCD + Pair Selector sheet header badge.
- **LockscreenAlert & CategoryBasket (`LockscreenAlertScreen`):** Prominent `Powered by CoinGecko ↗` attribution on both the Widget Triggers & Sector Basket cards.
- **Markets (`MarketsScreen`):** Prominent `Powered by CoinGecko • GeckoTerminal ↗` badge directly above the live token list.
- **Portfolio (`PortfolioScreen`):** `Powered by CoinGecko ↗` badge directly beneath wallet equity / SGT / SKR valuation cards.
- **On-Chain Tape (`RanksScreen`):** `Powered by CoinGecko • GeckoTerminal ↗` badge directly above the live DEX pool trade tape.
- **Settings (`WalletScreen`):** Attribution badge paired with custom proxy endpoint configuration.

### Zero-Key Security Pattern (Included `/proxy/` Server for CoinGecko Analyst / Pro Keys)
Mobile APKs can be decompiled (`apktool` / `jadx`). **PocketDEX never embeds a CoinGecko API key in the APK**—strictly obeying the hackathon's *"Keep your API key out of the APK"* security requirement.

Out of the box, PocketDEX runs against public CoinGecko v3 + GeckoTerminal v2 endpoints. When deploying with your **CoinGecko Analyst / Pro API key** (`x-cg-pro-api-key`) for higher rate limits, `/coins/top_gainers_losers`, and long-tail Solana Onchain pools (`/api/v3/onchain/networks/solana/...`), deploy the included zero-dependency Node server in [`proxy/`](proxy/server.mjs):

```bash
cd proxy
cp .env.example .env   # Paste COINGECKO_API_KEY=... and COINGECKO_TIER=analyst
npm start              # Serves /api/categories, /api/markets, /api/gainers-losers, /api/prices, /api/pools/:addr, /api/trades/:addr
```

Then paste your hosted proxy URL (e.g. `https://your-proxy.onrender.com`) inside **Wallet & Settings -> Solana RPC & CoinGecko Proxy** and tap **Save & Sync Live Data**. Your Analyst key stays 100% server-side.

---

## 4. Complete Answers to Every Superteam Earn Judge Question

### Direct Q&A Rubric Breakdown

1. **Usefulness — *"A real problem for a specific user. Would someone use it next week?"***
   - **Who & What:** Built specifically for active mobile Solana traders and Seeker owners who need fast, disciplined execution away from a desk.
   - **Why It Works Next Week:** Instead of abandoning desktop-grade charts or trusting custodial Telegram bots, users open PocketDEX for instant CoinGecko/GeckoTerminal price discovery, **SL / TP** risk planning, live **Portfolio** SPL valuation, 1-tap `Swap All to USDC`, and permanent chart-anchored trade markers.
2. **CoinGecko Data at Work — *"The data drives the product, and it's used well."***
   - CoinGecko v3 + GeckoTerminal v2 power **every workflow**: live category filtering (`/coins/categories`), canonical SPL mint resolution (`/coins/list?include_platform=true`), market discovery & token icons (`/coins/markets`), liquidity-tier slippage guardrails (`/trending_pools` & `/pools`), multi-timeframe OHLCV charts (`/ohlcv/{tf}` + `/ohlc`), 8–10s live spot ticks (`/simple/price`), wallet SPL valuations (`/simple/token_price/solana`), and whale trade tape (`/trades`)—all backed by clickable `"Powered by CoinGecko"` attribution and a zero-key server proxy contract.
3. **Execution — *"It works end to end. Judges install the APK and run the connect and sign flow themselves."***
   - Zero mock data or dead buttons. Judges can install [`app-debug.apk`](app/build/outputs/apk/debug/app-debug.apk), connect Phantom / Solflare / Seeker Seed Vault via **MWA** (or enter `toly.sol` in Watch Mode), inspect live SPL balances and verified **SGT / SKR** hardware status, switch `Mainnet` / `Devnet`, fetch live **Jupiter v6** swap quotes, and execute MWA-signed transactions verifiable on Solana Explorer.
4. **Solana Integration — *"Meaningful use of Solana through Mobile Wallet Adapter or Seeker Connect: wallets, payments, programs or onchain data."***
   - Combines `mobile-wallet-adapter-clientlib-ktx:2.1.1` + `seeker-connect:0.2.0` + **Jupiter Aggregator v6** swaps + **Token-2022 Seeker Genesis Token (`GT22s89n...`)** group verification + **SKR (`SKRbvo6G...`)** balance checks + **Bonfida `.sol` SNS** resolution + **SPL Memo** attestations + **ComputeBudget** instructions.
5. **Design & Demo — *"Clear mobile UX and a clear 3-minute story."***
   - Combines a high-contrast dark OLED analytics theme with an unmistakable yellow-and-black handheld trading console, 3D vector icons, adaptive transparent cyber-lynx launcher identity, and a structured 3-minute phone-capture walkthrough below.
6. **Track Lens — *"Does it only make sense on a phone?"***
   - **Yes.** Everything from the 70%/30% thumb-arc hardware deck split, gesture-driven `RotaryTimeframeDial` (`15s`–`1d`) with haptic detents and 8-bit synth clicks, to native **Seed Vault / MWA** intent handoff is native-mobile-exclusive and cannot be reproduced in a desktop tab or browser wrapper.

---

## 5. App Screens & Visual Tour

> *Note: Replace the four image placeholders below with phone-captured screenshots or GIFs prior to final Superteam Earn submission.*

| Screen | What Judges See | Screenshot Placeholder |
| :--- | :--- | :--- |
| **1. Trading Deck (Console Shell)** | 70%+ LCD candlestick graph, OHLCV HUD, interactive crosshair grid, live spot spotlight, `SL/TP` preview lines, green `▲ BUY` / red `▼ SELL` pointers, Rotary Dial (`15s`–`1d`), & `HIDE/SHOW NAV`. | `![Trading Deck Screenshot](docs/screenshots/01_trading_deck.png)` |
| **2. Live Markets & Liquidity** | CoinGecko categories, instant mint/symbol search, live 24h % changes, 3D Liquidity Tier gauges, & `Powered by CoinGecko • GeckoTerminal` badge. | `![Markets Screen Screenshot](docs/screenshots/02_markets.png)` |
| **3. On-Chain Portfolio & SGT/SKR** | Real SPL USDC balance, total wallet equity, **SGT Verified** + **SKR** hardware badges, holding-by-holding CoinGecko valuations, 1-tap `Swap All to USDC`, & tx explorer links. | `![Portfolio Screen Screenshot](docs/screenshots/03_portfolio.png)` |
| **4. Smart Wallet, Contracts & Sound Lab** | MWA / Seeker Seed Vault authorization, Bonfida `.sol` resolver, Seeker SGT & SKR verification card, active program registry, custom RPC/Proxy fields, & 8-bit sound pad. | `![Wallet & Seeker Screen Screenshot](docs/screenshots/04_wallet_seeker.png)` |

---

## 6. 3-Minute Demo Storyline (Judge Walkthrough Script)

1. **0:00 – 0:30 | Hook & Phone-Only Form Factor:** Open PocketDEX directly into the full-bleed handheld **Trading Deck**. Rotate the tactile timeframe dial (`15s` -> `15m`) to demonstrate synchronized haptic detents and retro audio ticks, then tap `HIDE` to expand the bottomless console canvas.
2. **0:30 – 1:15 | CoinGecko Discovery & Chart Risk Tools:** Open **Markets**, filter by CoinGecko categories (`Memes` / `DePIN`), tap `Powered by CoinGecko` attribution, select a Solana/USDC pair, scrub candles with the interactive OHLC crosshair, and arm a **Stop-Loss (`-5%`) / Take-Profit (`+15%`)** bracket showing live projection lines on the chart.
3. **1:15 – 2:15 | Live Solana MWA / Seeker Sign Flow:** Tap `Connect Wallet` -> authorize via **Seeker Seed Vault / MWA** (or resolve `toly.sol` in Watch Mode). Show **SGT Hardware Verification**, live **SKR**, **SOL**, and **SPL USDC** balances priced via CoinGecko, then preview & sign a real Jupiter v6 swap / SPL Memo attestation and open the confirmed signature on Solana Explorer.
4. **2:15 – 3:00 | On-Chain Tape, Sound Lab & Business Vision:** Inspect real-time GeckoTerminal pool trades in **Ranks**, trigger an on-chain milestone Memo attestation, preview the 3D synth pad in **Audio**, and close with the startup roadmap for Solana dApp Store distribution.

---

## 7. Build, Test & Proxy Setup Instructions

### Prerequisites
- **Android Studio / JDK 17+** & **Android SDK 36**
- *(Optional)* A Solana MWA-compatible wallet on device/emulator (Phantom, Solflare, Backpack, Seeker Seed Vault, or Solana Mobile Fake Wallet APK for local MWA testing)

### Local Build & Verification
```bash
# 1. Clone the repository
git clone https://github.com/emyrax/Pocket-Dex-.git
cd Pocket-Dex-

# 2. Configure optional CoinGecko proxy environment (never commit .env!)
cp .env.example .env

# 3. Run Robolectric & JVM unit tests
gradle :app:testDebugUnitTest

# 4. Build the installable debug APK
gradle :app:assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk (mirrored to releases/app-debug.apk)
```

### Testing Real Wallets & Seeker Hardware Verification
1. Install `app/build/outputs/apk/debug/app-debug.apk` on an Android device (or Solana Seeker).
2. Tap **Wallet** (top-right pill) or **CONNECT WALLET** on the Trading Deck:
   - **Full Sign Mode:** Tap `Authorize MWA / Seeker Wallet` to launch Phantom, Solflare, or Seeker Seed Vault.
   - **Watch & Audit Mode (Any Device):** Enter any Base58 public key or `.sol` domain (e.g., `toly.sol`) under *Inspect Smart Wallet or .sol Domain* to immediately pull live SPL balances, Token-2022 Seeker Genesis Token verification, SKR holdings, and confirmed Solana Explorer history.
3. **Custom Proxy / Private RPC:** Paste your server proxy URL and Helius/QuickNode RPC inside *Solana RPC & CoinGecko Proxy* and tap **Save & Sync Live Data**.

---

## 8. Hackathon Timeline (Greenfield Build Log)

- **Dec 1 – Dec 2:** Designed core MVVM architecture, retro handheld canvas, rotary timeframe dial (`15s`–`1d`), tactile haptics, and 8-bit/chime `AudioTrack` synthesis engine.
- **Dec 3:** Integrated live CoinGecko v3 + GeckoTerminal v2 + Jupiter v6 quote/swap routing, Bonfida `.sol` SNS lookup, and Mobile Wallet Adapter `2.1.1` + Seeker Connect `0.2.0`.
- **Dec 4 – Dec 5:** Expanded the TradingView-style chart viewport to 70%+ screen height, added interactive OHLCV crosshair grid + Stop-Loss/Take-Profit (`SL/TP`) chart brackets + green/red entry pointers, implemented on-chain **Seeker Genesis Token (SGT)** & **SKR** Token-2022 verification, transparent cyber-lynx mascot branding, and full CoinGecko attribution compliance.

---

<div align="center">
  <sub>Built for the Solana Mobile × CoinGecko Hackathon &bull; Zero bundled secrets &bull; Powered by CoinGecko &amp; Solana</sub>
</div>
