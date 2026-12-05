<div align="center">
  <img src="docs/pocketdex_logo.png" alt="PocketDEX Transparent Cyber-Lynx Mascot Logo" width="160" />

  <h1>PocketDEX</h1>
  <p><strong>The Native Solana Mobile Handheld Trading Terminal &amp; Tactile Execution Engine</strong></p>
  <p>
    Built natively in Kotlin + Jetpack Compose for <strong>Solana Mobile Seeker</strong> and powered end-to-end by
    <strong>CoinGecko</strong>, <strong>GeckoTerminal</strong>, <strong>Jupiter v6</strong>, and <strong>Mobile Wallet Adapter (MWA 2.1.1)</strong>.
  </p>

  <p>
    <a href="https://www.coingecko.com/en/api"><strong>Powered by CoinGecko API</strong></a> &bull;
    <a href="https://www.geckoterminal.com"><strong>GeckoTerminal On-Chain Pools</strong></a> &bull;
    <a href="https://docs.solanamobile.com"><strong>Solana Mobile MWA &amp; Seeker</strong></a>
  </p>
</div>

---

## Quick Submission Links (Superteam Earn — Solana Mobile × CoinGecko Track)

| Artifact | Status / Link |
| :--- | :--- |
| **Installable Android APK** | [`app/build/outputs/apk/debug/app-debug.apk`](app/build/outputs/apk/debug/app-debug.apk) &bull; `[GitHub Release APK Link — Add Tag URL Before Final Submit]` |
| **3-Minute Demo Video (Phone Capture)** | `[3-Minute Demo Video URL (YouTube / Loom / Drive) — Record on Android/Seeker Device]` |
| **Source Repository** | `[Public GitHub Repository URL — Main Branch]` |
| **Package / Application ID** | `com.aistudio.pocketdex.kzvqmr` (`minSdk 24` / `targetSdk 36`) |
| **Build Window Declaration** | **Greenfield Hackathon Build (Dec 1 – Dec 15)** — Engineered from scratch for this track. |

---

## 1. Investor Thesis: Why PocketDEX Wins Mobile DeFi

Desktop DEX aggregators cram 40 charts, floating sidebars, and copy-pasted browser iframes onto a 6.5-inch screen. When a Solana token moves 25% in three minutes while you are away from your desk, mobile web wrappers fail on latency, touch precision, and signing ergonomics.

**PocketDEX** reimagines the phone itself as a purpose-built **pocket trading console**:

- **The Problem:** Mobile traders suffer a **4-step friction tax** (open mobile browser -> connect clunky wallet extension -> lose screen space to chrome -> approve blind swaps without Stop-Loss/Take-Profit targets or tick-level feedback).
- **The Solution:** A **one-handed, zero-wrapper native Android terminal** where **70%+ of the viewport** is dedicated to a high-contrast TradingView-style candlestick viewport driven by live CoinGecko + GeckoTerminal feeds, paired with tactile rotary dials, haptic detents, risk-management guardrails (`SL / TP`), and single-tap hardware wallet signing via **Seeker Seed Vault / MWA**.
- **Target User:** Active Solana mobile traders, memecoin/DePIN momentum scalpers, and Solana Seeker hardware owners who check markets 30+ times a day and execute real on-chain swaps on the move.
- **Business Model & Unit Economics:**
  1. **Jupiter Integrator Fee Routing (Sustainable Take Rate):** Zero-markup transparent routing or configurable 5–15 bps protocol integrator fee on Mainnet swaps settled atomically inside the user-signed Jupiter v6 transaction.
  2. **Seeker & SKR Hardware Loyalty Tier:** On-chain verification of the **Seeker Genesis Token (SGT)** and **SKR** balance unlocks zero-platform-fee execution, faster sub-minute refresh cadences via proxy tiers, and priority RPC routing.
  3. **Pro Telemetry Subscription:** Power-user tier for hosted CoinGecko Analyst/Pro proxy endpoints, multi-pair alerts, and hardware-signed on-chain performance attestations.

---

## 2. Dedicated Pitch to Solana Mobile (Ground-Up Technical Breakdown)

> **Our Core Promise to Solana Mobile:** PocketDEX is *not* a React Native / WebView port of a desktop web app. It was architected strictly through the **phone-only lens** — taking full advantage of Android edge-to-edge rendering, hardware haptic motors, Media3/AudioTrack synthesis, and native Mobile Wallet Adapter signing.

### Why It Only Makes Sense on a Phone
1. **Thumb-Arc Ergonomics & Console Split (`70%+` Graph Viewport):** The upper LCD bezel occupies 70–73% of the screen while the compact lower hardware deck puts **Buy**, **Sell**, **SL/TP**, **Rotary Timeframe Dial (`15s` -> `1d`)**, **Order Stepper (`↑ / ↓`)**, and **Connect Wallet** strictly in the lower thumb zone. A collapsible yellow-and-black pill navigation bar (`HIDE / SHOW NAV`) expands the trading surface on demand.
2. **Haptic + Acoustic Muscle Memory:** Every tick of `RotaryTimeframeDial` fires `HapticFeedbackType.TextHandleMove` synchronized with synthesized retro 8-bit / modern chime pulses (`SoundCueManager.kt`), letting traders switch timeframes or confirm order steps by feel without taking their eyes off the candles.
3. **Hardware Keystore Custody via Seed Vault:** Native Android intents launch MWA 2.1.1 / Seeker Connect directly into Seed Vault or Phantom/Solflare—no clipboard seed pasting, no browser extension popups.

### How Solana Mobile & On-Chain Programs Are Integrated (`SolanaDevnetManager.kt`)
PocketDEX interacts directly with real Solana RPC nodes (`Mainnet-Beta` & `Devnet`), zero mock state:

| Layer / Program | On-Chain Address / SDK | Exact Usage in PocketDEX |
| :--- | :--- | :--- |
| **Mobile Wallet Adapter** | `com.solanamobile:mobile-wallet-adapter-clientlib-ktx:2.1.1` | Native `transact(ActivityResultSender)` session authorization, auth token reuse, and Base58 pubkey capture (`WalletActionOutcome`). |
| **Seeker Connect Link** | `com.solanamobile:seeker-connect:0.2.0` | Detects certified Seeker Seed Vault availability via `MwaSeekerLink.walletAvailability(SeekerConnectConfig)` before connection. |
| **Seeker Genesis Token (SGT)** | `GT22s89nU4iWFkNXj1Bw6uYhJJWDRPpShHt4Bk8f99Te` | Real-time Token-2022 inspection (`getTokenAccountsByOwner` + `getAccountInfo` `jsonParsed`) checking zero-decimal mints for SGT `mintAuthority`, `tokenGroupMember.group`, `groupMemberPointer`, and `tokenMetadata.updateAuthority`. Verified live on Portfolio & Wallet screens! |
| **SKR Ecosystem Token** | `SKRbvo6Gf7GondiT3BbTfuRDPqLWei4j2Qy2NPGZhW3` | Reads live SPL balance for SKR alongside SGT status inside Portfolio & Wallet cards. |
| **Jupiter Aggregator v6** | `JUP6LkbZbjS1jKKwapdHNy74zcZ3tLUZoi5QNyVTaV4` | Live quotes (`lite-api.jup.ag/swap/v1/quote`) + swap transaction serialization (`swap/v1/swap`), signed atomically via MWA/Seed Vault and broadcast via `sendTransaction` + signature polling. |
| **SPL Token & Token-2022** | `TokenkegQfeZyiNwAJbNbGKPFXCWuBvf9Ss623VQ5DA` / `TokenzQdBNbLqP5VEhdkAS6EPFLC1PHnBqCXEpPxuEb` | Queries both legacy SPL and Token-2022 accounts to surface USDC liquidity, SOL equity, and every non-zero wallet holding. |
| **Bonfida `.sol` SNS** | `getProgramAccounts` + SHA-256 domain hashing | Allows any judge or user to type `toly.sol` (or any Base58 key) in **Watch Mode** to audit real SPL holdings and recent signatures immediately. |
| **SPL Memo & ComputeBudget** | `MemoSq4gqABAXKb96qnH8TysNcWxMyWCqXgDLGmfcHr` | Writes real on-chain trade attestations & unlocked milestone claims on Devnet/Mainnet verifiable on Solana Explorer. |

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
| **`/api/v3/coins/categories`** | Markets Screen Category Chips | Dynamically syncs category health (`solana-ecosystem`, `solana-meme-coins`, `depin`, `artificial-intelligence`, `decentralized-finance-defi`, `liquid-staking-tokens`, `gaming`). |
| **`/api/v3/coins/list?include_platform=true`** | Background SPL Mint Resolver | Resolves canonical Solana SPL mint addresses for every CoinGecko token ID so Jupiter v6 quotes always target authentic on-chain mints (never unverified lookalikes). |
| **`/api/v3/coins/markets?category=solana-ecosystem`** | Markets Feed & Pair Selector | Populates live USD price, 24h delta %, market cap, 24h volume, and official token icons (`AsyncImage`). |
| **`/api/v2/networks/solana/trending_pools` & `/pools`** | Markets + Liquidity Safety Engine | Pulls real DEX pool reserves (`reserve_in_usd`) and 24h pool volume to classify **HIGH / MEDIUM / LOW** liquidity tiers and drive `SlippageCalculator`. |
| **`/api/v2/networks/solana/pools/{pool}/ohlcv/{tf}`** & **`/api/v3/coins/{id}/ohlc`** | Trading Deck Chart Viewport | Renders real multi-timeframe candlesticks (`15s` live tick merge, `1m`, `5m`, `15m`, `1h`, `4h`, `1d`) with interactive OHLC crosshair & SL/TP overlays. |
| **`/api/v3/simple/price`** & **`/api/v3/simple/token_price/solana`** | Live Spot Loop & Portfolio Screen | Streams 8–10s live spot ticks for the active chart and prices every SPL token account held in the user's connected wallet (`usdcValue = uiAmount * cgUsdPrice`). |
| **`/api/v2/networks/solana/pools/{pool}/trades`** | Ranks / On-Chain Flow Tape | Streams real trader addresses, buy/sell flow, USD size, and clickable Solana Explorer transaction links. |

### CoinGecko Attribution Compliance Matrix
All price, pool, and valuation surfaces strictly display visible, legible (`>= 10sp`) attribution linked directly to **`https://www.coingecko.com/en/api`**:
- **Trading Deck (`UsdcChartViewport`):** Clickable `Powered by CoinGecko ↗` overlay inside the chart LCD + Pair Selector sheet header badge.
- **Markets (`MarketsScreen`):** Prominent `Powered by CoinGecko • GeckoTerminal ↗` badge directly above the live token list.
- **Portfolio (`PortfolioScreen`):** `Powered by CoinGecko ↗` badge directly beneath wallet equity / SGT / SKR valuation cards.
- **On-Chain Tape (`RanksScreen`):** `Powered by CoinGecko • GeckoTerminal ↗` badge directly above the live DEX pool trade tape.
- **Settings (`WalletScreen`):** Attribution badge paired with custom proxy endpoint configuration.

### Zero-Key Security Pattern (Server-Side Proxy for CoinGecko Analyst / Pro Keys)
Mobile APKs can be decompiled (`apktool` / `jadx`). **PocketDEX never embeds a CoinGecko API key in the APK.** Out of the box, it works against public CoinGecko v3 + GeckoTerminal v2 endpoints; when scaling to high-frequency Analyst/Pro rate limits (`x-cg-pro-api-key`), configure the custom proxy field in **Wallet & Settings** pointing to a lightweight server proxy:

```javascript
// Minimal Vercel / Express Proxy (keeps COINGECKO_API_KEY strictly server-side)
import express from "express";
const app = express();
const CG_KEY = process.env.COINGECKO_API_KEY; // Set via .env / Vercel Secrets

app.get("/api/markets", async (req, res) => {
  const url = "https://pro-api.coingecko.com/api/v3/coins/markets?vs_currency=usd&category=solana-ecosystem&order=volume_desc&per_page=40&page=1";
  const r = await fetch(url, { headers: { "x-cg-pro-api-key": CG_KEY } });
  res.status(r.status).json(await r.json());
});
// Mirror /api/categories, /api/prices, and /api/pools/:poolAddress?tf=15m similarly.
```

---

## 4. How PocketDEX Answers Every Superteam Earn Judging Criterion

| Judge Criterion | Concrete Evidence in PocketDEX |
| :--- | :--- |
| **1. Usefulness** *(Would a real trader use this next week?)* | Solves mobile DEX execution lag: 1-tap `Buy`/`Sell` in USD sizing steps (`$25` -> `$2,500`), real Jupiter v6 quotes, live TradingView crosshair OHLC inspection, and armed **Stop-Loss / Take-Profit** (`SL / TP`) bands projected right onto the chart with green `▲ BUY` and red `▼ SELL` entry pointers. |
| **2. CoinGecko Data at Work** | 7 live CoinGecko + GeckoTerminal endpoints power token discovery, SPL mint verification, pool liquidity warnings, OHLCV charts, live spot streaming, wallet SPL USD valuations, and real DEX trader flow—all with compliant attribution links. |
| **3. Execution (End-to-End)** | Zero dummy data. Judges can install the APK, connect Phantom / Solflare / Seeker Seed Vault via MWA (or inspect `toly.sol` in Watch Mode), inspect real balances + SGT/SKR verification, switch `Mainnet` / `Devnet`, fetch real Jupiter v6 swap quotes, and execute MWA-signed transactions verified on Solana Explorer. |
| **4. Solana Integration** | MWA 2.1.1 + Seeker Connect 0.2.0 + Jupiter v6 + SPL Token & Token-2022 (Seeker Genesis Token SGT group check & SKR balance) + Bonfida `.sol` SNS resolution + SPL Memo attestations + ComputeBudget. |
| **5. Design & 3-Min Demo Story** | Edge-to-edge retro-cyber handheld bezel with animated status LEDs, yellow-and-black floating navigation pill (`HIDE / SHOW NAV`), 3D custom vector emblems, adaptive transparent cyber-lynx icon, and haptic/8-bit synth telemetry. |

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
git clone <your-repo-url>
cd PocketDEX

# 2. Configure optional CoinGecko proxy environment (never commit .env!)
cp .env.example .env

# 3. Run Robolectric & JVM unit tests
gradle :app:testDebugUnitTest

# 4. Build the installable debug APK
gradle :app:assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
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
