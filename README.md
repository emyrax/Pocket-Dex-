<div align="center">
  <img src="docs/pocketdex_logo.png" alt="PocketDEX Cyber-Lynx Mascot Logo" width="150" />

  <h1>PocketDEX</h1>
  <p><strong>The Gamified Handheld Trading Console for Solana Mobile</strong></p>
  <p>
    Built 100% natively in Kotlin &amp; Jetpack Compose for <strong>Solana Seeker</strong> &bull; Powered by
    <strong>CoinGecko</strong>, <strong>GeckoTerminal</strong>, <strong>Jupiter v6</strong>, and <strong>Mobile Wallet Adapter (MWA 2.1.1)</strong>
  </p>

  <p>
    <a href="#one-click-apk-install"><strong>One-Click APK Install</strong></a> &bull;
    <a href="#live-app-showcase"><strong>Screenshots</strong></a> &bull;
    <a href="#investor-pitch--why-pocketdex-wins"><strong>Investor Pitch</strong></a> &bull;
    <a href="#android-widgets--lockscreen-implementation"><strong>Widgets Architecture</strong></a> &bull;
    <a href="#bulk-trading-categorybasket-1-tap-sector-swaps"><strong>Bulk Trading</strong></a> &bull;
    <a href="#hackathon-rules--judge-rubric-compliance"><strong>Judge Q&amp;A</strong></a>
  </p>
</div>

---

## One-Click APK Install

> **Instant Android Download:** Click the button below on your Android phone (or Solana Seeker) to start downloading **`PocketDEX` (`app-debug.apk`)** immediately, then open the downloaded APK to install.

<div align="center">
  <a href="https://github.com/emyrax/Pocket-Dex-/raw/refs/heads/main/releases/app-debug.apk" download="PocketDEX-app-debug.apk">
    <img src="https://img.shields.io/badge/INSTALL%20POCKETDEX%20APK-DIRECT%20DOWNLOAD-00FFA3?style=for-the-badge&logo=android&logoColor=0A0A0D" alt="Install PocketDEX APK — Direct Download" height="48" />
  </a>
  <br />
  <sub>Direct raw APK stream &bull; Android 7.0+ (<code>minSdk 24</code> / <code>targetSdk 36</code>) &bull; Zero bundled API keys</sub>
</div>

---

## Live App Showcase

> Real screenshots captured from the PocketDEX Android build running live CoinGecko &amp; GeckoTerminal feeds, tactile console hardware controls, and Android Home/Lockscreen Volatility Alert widgets.

<div align="center">
  <table>
    <tr>
      <td align="center" width="33%">
        <img src="docs/screenshots/01_trading_deck.jpg" alt="PocketDEX Handheld Trading Deck" width="240" />
        <br />
        <strong>1. Arcade Trading Deck</strong>
        <br />
        <sub>70%+ edge-to-edge candlestick viewport, bold <code>USDC | SL | TP | LOT</code> HUD, 3D joystick (<code>15s–1d</code>), 2&times;2 game action pad, and 1-tap MWA connect.</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/02_lockscreen_alert_widget_pin.jpg" alt="PocketDEX Lockscreen Alert and Widget Pin" width="240" />
        <br />
        <strong>2. LockscreenAlert &amp; Baskets</strong>
        <br />
        <sub>Configurable 24h volatility spike thresholds (<code>10%–40%</code>), auto-MWA launch toggle, Sector Baskets, and 1-tap 4&times;2 home/lockscreen widget pinning.</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/03_homescreen_widget.jpg" alt="PocketDEX Home Screen Volatility Widget" width="240" />
        <br />
        <strong>3. Live Fast-Trade Widget</strong>
        <br />
        <sub>Always-on home/lockscreen mover card (<code>FEPE / USDC +742.06%</code>) with a 1-tap <code>FAST TRADE (MWA)</code> trigger that jumps straight to signing.</sub>
      </td>
    </tr>
  </table>
</div>

---

## Quick Submission &amp; Judge Run Links

| Artifact | Details |
| :--- | :--- |
| **Direct APK Download** | [`releases/app-debug.apk`](https://github.com/emyrax/Pocket-Dex-/raw/refs/heads/main/releases/app-debug.apk) |
| **Package / Application ID** | `com.aistudio.pocketdex.kzvqmr` (`minSdk 24` / `targetSdk 36`) |
| **Native Stack** | 100% Pure Kotlin + Jetpack Compose M3 (Zero WebViews / Zero Bubblewrap / Zero PWAs) |
| **Solana Mobile SDKs** | `mobile-wallet-adapter-clientlib-ktx:2.1.1` &bull; `seeker-connect:0.2.0` |
| **Source Repository** | [`https://github.com/emyrax/Pocket-Dex-`](https://github.com/emyrax/Pocket-Dex-) (`main`) |

---

## Investor Pitch &amp; Why PocketDEX Wins

### 1. The Problem: Why Normal DEXs Cause Trader Burnout
Traditional decentralized exchanges (Jupiter web, Raydium, Orca, Birdeye) were designed for **27-inch desktop monitors**, then squeezed into cramped mobile webviews:
- **Cognitive Overload:** Beginners and active scalpers alike face 40+ tiny buttons, floating browser bars, raw Base58 contract addresses, manual slippage sliders, and zero built-in Stop-Loss/Take-Profit visual discipline.
- **The 4-Step Mobile Friction Tax:** Open wallet app &rarr; open in-app browser &rarr; wait for web UI to load &rarr; approve blind swaps while a 20% candle moves away from you.
- **Screen-Staring Burnout:** Without proactive lockscreen volatility triggers or instant visual risk brackets, traders constantly refresh charts—causing exhaustion, emotional mistakes, and churn.

### 2. The PocketDEX Solution: Gamified Console UX That Eliminates Burnout &amp; Drives Daily Habit
**PocketDEX removes the complexity of decentralized exchanges by turning the smartphone into a dopamine-calibrated handheld trading console.**

- **Playful Muscle Memory &gt; Form Fatigue:** Switching timeframes with a **3D tactile joystick** (`HapticFeedbackType.TextHandleMove` + synthesized 8-bit clicks), pressing **3D green `BUY` / red `SELL` arcade buttons**, and glancing at bold color-coded risk guardrails (`USDC | SL -50% | TP +100% | LOT $10`) makes execution intuitive, fast, and genuinely enjoyable.
- **Zero-Burnout Alert Loop:** Instead of forcing users to stare at candles all day, **Android Home/Lockscreen Widgets** and **Lockscreen Notifications** watch CoinGecko's 24h top gainers &amp; losers in the background—waking the trader only when a configured spike occurs (`10%–40%`) for a **1-tap Fast Trade**.
- **Beginner-Safe Quest Guard:** Prevents over-sizing trades past your wallet balance, shows exact shortfalls in a retro pixel-game modal, and offers instant 1-tap fixes (**Convert SOL &rarr; USDC**, **Set Max Lot**, or **Switch Network**).
- **Addictive Positive Reinforcement:** Synthesized audio cues, live **On-Chain Flow Leaderboard** rankings, immutable **SPL Memo Milestone Badges**, and **Seeker Genesis Token (SGT)** hardware verification reward disciplined trading every session.

### 3. Business Model &amp; Investor Economics
| Revenue / Moat Lever | Mechanism |
| :--- | :--- |
| **1. Atomic Aggregator Routing Fee** | Configurable 5–15 bps protocol integrator fee settled atomically on Mainnet Jupiter v6 swap routes. |
| **2. Seeker / SKR Hardware VIP Tier** | On-chain Token-2022 **SGT (`GT22s89n...`)** &amp; **SKR** holders unlock zero-fee swaps and priority RPC / faster alert cadences. |
| **3. Pro Telemetry &amp; Index Subscription** | Hosted CoinGecko Analyst/Pro proxy tier unlocking multi-token lockscreen spike rules and automated **CategoryBasket** bulk allocations. |
| **4. Phone-Only Hardware Moat** | Web browsers cannot match raw PCM `AudioTrack` waveform synthesis paired to hardware haptics, Android `keyguard` widgets, or native **Seeker Seed Vault** MWA intents. |

---

## Complete App Tour: Every Tab, Feature &amp; Why It Exists

| Screen / Module | What It Does | Why It Exists (Product &amp; Retention Purpose) |
| :--- | :--- | :--- |
| **Trade (`TradingDeckScreen`)** | 70%+ edge-to-edge OHLCV candlestick chart, touch-drag crosshairs, live spot spotlight, chart-anchored `▲ BUY` / `▼ SELL` pointers with `SL`/`TP` lines, 3D Joystick (`15s–1d`), 2&times;2 arcade pad, lot steppers (`$5–$5,000` + custom `$` / `Sell %`), collapsible nav (`HIDE NAV`), and 1-tap `CONNECT WALLET`. | Replaces slow multi-tab desktop DEX workflows with **sub-5-second, one-handed thumb execution** right at the moment a chart setup triggers. |
| **Markets (`MarketsScreen`)** | Streams live Solana pairs from CoinGecko filtered by categories (*Memes*, *DePIN*, *Solana AI*, *DeFi*, *Liquid Staking*, *Gaming*), instant symbol/mint search, 24h deltas, and **3D Liquidity Tier gauges** (`HIGH`/`MEDIUM`/`LOW`) from GeckoTerminal pools. | Eliminates hunting contract addresses on third-party sites and warns newcomers away from illiquid, high-slippage pools before they trade. |
| **Portfolio (`PortfolioScreen`)** | Displays real on-chain **SPL USDC**, native **SOL**, total wallet equity, **SGT Verified** &amp; **SKR** badges, CoinGecko-priced SPL/Token-2022 holdings, **1-tap `Convert SOL &rarr; USDC`**, **1-tap `Sell Holding (MWA)`**, cross-cluster SOL hints, and Explorer links. | Gives traders instant P&amp;L truth and stress-free single-tap exits into USDC—the #1 reason users reopen the app daily. |
| **Ranks (`RanksScreen`)** | Dual-view competitive &amp; progression hub:<br>1. **On-Chain Flow Leaderboard (`Top Volume` &amp; `Live Swaps`):** Ranks real GeckoTerminal DEX traders on the active pool by USD volume, buy/sell counts, and net flow with clickable Explorer txs and user-wallet highlighting.<br>2. **Milestones &amp; Badges:** Tracks 4 progressive quests (*Smart Wallet Linked*, *SPL USDC Liquidity*, *Live Program Execution*, *On-Chain Tape Veteran*) claimable as immutable on-chain **SPL Memo** attestations. | Solo trading causes fatigue; live pool competition and verifiable on-chain achievement badges create social proof and RPG-like progression loops. |
| **Audio (`AudioScreen`)** | Configures the custom `AudioTrack` waveform synthesizer (`Retro 8-Bit` vs. `Modern Chime`), independent volume sliders (*Trade SFX*, *Dial Ticks*, *Alerts*), haptic motor sync, and live sound-test pads. | Tactile audio-haptic feedback builds muscle memory and arcade engagement while lowering visual screen-staring strain. |
| **LockscreenAlert &amp; CategoryBaskets (`LockscreenAlertScreen`)** | Configures 24h volatility alert thresholds (`10%–40%`), notification triggers, 1-tap widget pinning, live top gainers/losers feed, and **Bulk Sector Basket trading**. | Stops chart-staring burnout with automated spike notifications while letting beginners diversify across entire Solana sectors in one tap. |
| **Smart Wallet &amp; Network Hub (`WalletScreen`)** | 1-tap **Seeker Seed Vault / Phantom / Solflare (MWA 2.1.1)** authorization, **Mainnet / Devnet** cluster switcher, **1 SOL Devnet Airdrop**, **Bonfida `.sol` SNS Watch Mode** (e.g., `toly.sol`), Token-2022 SGT/SKR inspection, active Solana program registry, and custom RPC / CoinGecko Proxy settings. | Provides zero-friction wallet onboarding, instant judge verification via `.sol` Watch Mode, and transparent hardware/network control. |

---

## Android Widgets &amp; Lockscreen Implementation

PocketDEX implements a native Android **Home Screen &amp; Lockscreen (`keyguard`) AppWidget** plus **High-Priority Public Lockscreen Notifications** so traders never miss a breakout:

### How the Widget System Works Under the Hood
1. **Live Mover Detection (`MarketRepository.kt` &rarr; `PocketDexViewModel.kt`):**
   - Polls CoinGecko `/api/v3/coins/top_gainers_losers` (and falls back cleanly to live Solana market movers), identifying the highest-momentum 24h token (`MarketMoverItem`).
   - Persists the latest top mover, 24h percentage move, configured threshold, and connected wallet equity into `WidgetSnapshotStore` (`SharedPreferences`).
2. **4&times;2 Native AppWidget (`PocketDexAlertWidgetProvider.kt` + `res/xml/pocketdex_alert_widget_info.xml`):**
   - Registered in `AndroidManifest.xml` with `android.appwidget.action.APPWIDGET_UPDATE` and `android:widgetCategory="home_screen|keyguard"`, allowing placement on both the Android Home Screen and supported Lockscreens.
   - Displays `POCKETDEX &bull; DEVNET`, live wallet equity (or `Seeker Ready`), the mover pair (e.g., `FEPE / USDC +742.06%`), spot price, CoinGecko attribution, and a high-contrast **`FAST TRADE <SYMBOL> (MWA)`** button.
   - **Dual `PendingIntent` Deep-Links into `MainActivity.kt`:**
     - **Tapping the Widget Card:** Launches `MainActivity` with `EXTRA_OPEN_LOCKSCREEN_SCREEN = true` &rarr; opens `LockscreenAlertScreen` to inspect movers and baskets.
     - **Tapping `FAST TRADE (MWA)`:** Launches `MainActivity` with `EXTRA_ALERT_TOKEN_ID` and `EXTRA_AUTO_MWA = true` &rarr; `PocketDexViewModel.handleWidgetDeepLink()` selects the spiking token directly on the **Trading Deck** and automatically triggers **Seeker Seed Vault / MWA** authorization if not already connected.
   - **In-App 1-Tap Widget Pinning:** `LockscreenAlertNotifier.requestPinWidget(context)` invokes Android's `AppWidgetManager.requestPinAppWidget()` directly from `LockscreenAlertScreen` (as seen in Screenshot #2 above).
3. **Lockscreen Volatility Notifications (`LockscreenAlertNotifier.kt`):**
   - Registers notification channel `pocketdex_volatility_alerts` with `IMPORTANCE_HIGH` and `NotificationCompat.VISIBILITY_PUBLIC` so alerts appear visibly on the lockscreen.
   - When a token exceeds the user's selected threshold (`10%`, `15%`, `25%`, or `40%`), posts an alarm-priority alert with **`Fast Trade (MWA)`** and **`Alert Deck`** lockscreen action buttons.

---

## Bulk Trading (`CategoryBasket` — 1-Tap Sector Index Swaps)

Normal DEXs force a beginner who wants exposure to an ecosystem narrative (like *Solana AI* or *DePIN*) to research 4 tokens, compute portfolio weights, look up mint addresses, and sign 4 separate swaps. **PocketDEX's Bulk Trading (`CategoryBasket`) turns sector diversification into a single tap:**

1. **Dynamic CoinGecko Category Curation (`MarketRepository.buildCategoryBaskets`):**
   - Pulls live sector performance from CoinGecko `/api/v3/coins/categories` and constructs weighted **CategoryBasketPresets** across *Memes*, *DePIN*, *Solana AI*, *DeFi*, *Liquid Staking*, and *Gaming*, showing each constituent's allocation weight (`weightPct`), live spot price, and weighted 24h basket performance.
2. **Single-Approval Multi-Leg Execution (`PocketDexViewModel.executeCategoryBasket` + `SolanaDevnetManager`):**
   - User picks a basket (or adjusts a custom USDC stake from `$5` to `$25,000`) and taps **`Execute Basket`**:
   - **On Mainnet-Beta:** PocketDEX fetches live **Jupiter v6** swap quotes for every weighted constituent leg, builds serialized transactions via `/swap/v1/swap` (`wrapAndUnwrapSol = true`), and batches them into **`executeMultiJupiterSwapsViaMwa`** &rarr; `MobileWalletAdapter.signAndSendTransactions(serializedTxs.toTypedArray())` for **one-prompt multi-token signing** in Seeker / Phantom / Solflare.
   - **On Devnet:** PocketDEX compiles all basket legs, weights, and SL/TP tags into a single `PocketDEX:BASKET:<Category>:usdc=<Amt>|<Legs>` **SPL Memo + ComputeBudget** transaction (`signAndSendCategoryBasketOrder`) signed via MWA and verified on Solana Explorer.
   - **Accountability:** Records itemized constituent `TradeRecord` entries inside the user's history and refreshes live SPL balances automatically.

---

## Hackathon Rules &amp; Judge Rubric Compliance

### Mandatory Track Rules Verification
| Track Rule | How PocketDEX Complies 100% |
| :--- | :--- |
| **Native Android (No Wrapped Web App / Bubblewrap / Webshell)** | Built ground-up in **Kotlin + Jetpack Compose** with custom `Canvas` candlesticks, raw PCM `AudioTrack` synthesis, and native `AppWidgetProvider`. Zero `WebView`, zero PWA, zero cross-platform JS wrapper. |
| **Working Wallet Flow (MWA / Seeker Connect)** | Integrates `mobile-wallet-adapter-clientlib-ktx:2.1.1` + `seeker-connect:0.2.0` (`MwaSeekerLink`) + `<queries>` `solana-wallet://` intent discovery. Connects and signs real transactions in Seeker Seed Vault, Phantom, Solflare, or Backpack—plus Bonfida `.sol` Watch Mode for instant auditing. |
| **CoinGecko API at the Core + Attribution** | **8 CoinGecko v3 &amp; GeckoTerminal v2 endpoints** drive categories, SPL mint resolution, pool liquidity safety tiers, candlesticks, live spot ticks, portfolio USD valuation, widget top movers, and whale trade tape—with clickable `"Powered by CoinGecko"` attribution (`>= 10sp`) on every surface. |
| **Keep Your API Key Out of the APK** | **Zero API keys or secrets ship in the APK or repository** (`dependenciesInfo { includeInApk = false }`). Optional CoinGecko Analyst/Pro keys stay server-side inside [`proxy/server.mjs`](proxy/server.mjs). |
| **Deployed (Works Against Devnet or Mainnet)** | Ships an installable release-ready debug APK ([`releases/app-debug.apk`](https://github.com/emyrax/Pocket-Dex-/raw/refs/heads/main/releases/app-debug.apk)) supporting both **Solana Devnet** and **Mainnet-Beta** end-to-end. |

### Complete Answers to "What Judges Look For"

1. **Usefulness — *"A real problem for a specific user. Would someone use it next week?"***
   - **Specific User:** Active Solana mobile traders, memecoin/sector scalpers, and Solana Seeker hardware owners who check prices 20–40 times a day away from a desktop.
   - **Real Problem Solved:** Mobile browser DEXs are cramped, slow, and prone to wallet disconnects, while Telegram bots require trusting custodial servers with private keys and strip away visual chart context.
   - **Why Users Come Back Next Week:**
     1. **4&times;2 Home/Lockscreen Widgets &amp; Spike Alerts** pull traders back organically when CoinGecko detects >=10%–40% moves—zero chart-staring burnout.
     2. **Live CoinGecko-Valued Portfolio &amp; 1-Tap Exit** tracks every SPL/Token-2022 holding, SOL, and SKR balance in one OLED dashboard with instant USDC conversion.
     3. **Chart-Anchored Trade Memory (`▲ BUY` / `▼ SELL` + `SL/TP` Lines)** keeps open risk brackets visible right on the candles.
     4. **Ranks Leaderboard + On-Chain Milestone Badges** plus **CategoryBasket** 1-tap sector trades create a rewarding weekly habit loop.

2. **CoinGecko Data at Work — *"The data drives the product, and it's used well."***
   - CoinGecko `/coins/markets`, `/coins/categories`, `/coins/list?include_platform=true`, `/coins/top_gainers_losers`, `/simple/token_price/solana`, plus GeckoTerminal `/trending_pools`, `/pools/{pool}/ohlcv/{tf}`, and `/pools/{pool}/trades` power every chart, widget, slippage safety tier, sector basket, leaderboard row, and portfolio dollar total.

3. **Execution — *"It works end to end, and a judge can run it from the README."***
   - Judges can click [**Install PocketDEX APK**](https://github.com/emyrax/Pocket-Dex-/raw/refs/heads/main/releases/app-debug.apk) above (or run `gradle :app:assembleDebug` locally), connect any MWA wallet (or inspect `toly.sol` in Watch Mode), pin the Volatility Widget, execute single or bulk CategoryBasket orders, claim an on-chain Milestone Memo, and inspect every confirmed signature directly on Solana Explorer.

4. **Solana Integration — *"Meaningful use of Solana: onchain data, wallets, payments, programs, Actions or Blinks."***
   - Native MWA `2.1.1` + `SeekerConnect` `0.2.0` session signing, **Jupiter v6** single &amp; multi-transaction swaps, **Token-2022 Seeker Genesis Token (`GT22s89n...`)** hardware verification, **SKR (`SKRbvo6G...`)** balance tracking, **Bonfida `.sol` SNS** resolution, **SPL Memo** order/basket/milestone attestations, **ComputeBudget** instructions, and built-in **Devnet 1 SOL Airdrop**.

5. **Design &amp; Demo + Beginner Lens — *"Clear UX, clear 3-minute story, and accessible to someone new to DeFi."***
   - **Beginner Accessibility:** Traditional DEX jargon is replaced by a familiar game controller (3D joystick, `BUY` / `SELL` / `ALERT` / `SL-50/+100`), Quest Guard balance safety dialogs, preset USD lot sizes (`$5`–`$5,000`), and 1-tap CategoryBasket diversification.
   - **3-Minute Judge Demo Script:**
     - **0:00–0:40:** Open **Trading Deck** &rarr; tilt 3D joystick (`15s`–`15m`) to hear synced synth + haptics &rarr; tap `HIDE NAV` &rarr; scrub candlestick crosshair &amp; inspect `SL/TP` lines.
     - **0:40–1:25:** Open **Markets** (CoinGecko categories &amp; liquidity gauges) &rarr; return and tap `CONNECT WALLET` (1-tap MWA / Seeker Seed Vault) or Watch `toly.sol` &rarr; execute a trade and view the chart marker + Solana Explorer tx.
     - **1:25–2:15:** Tap `ALERT` &rarr; pin the **4&times;2 Volatility Widget** to the home screen &rarr; execute a **Bulk `CategoryBasket` Trade** (*Memes* or *Solana AI*) in one wallet approval.
     - **2:15–3:00:** Open **Portfolio** (real SPL + **SGT / SKR** hardware badges), **Ranks** (live GeckoTerminal pool Leaderboard + claim an on-chain Milestone Memo), and **Audio** synth lab.

---

## Devnet &amp; Mainnet Architecture

| Capability | Solana Devnet (`solana:devnet`) | Solana Mainnet-Beta (`solana:mainnet`) |
| :--- | :--- | :--- |
| **Wallet Connection (MWA / Seeker)** | Full MWA 2.1.1 signing (`Solana.Devnet`) | Full MWA 2.1.1 signing (`Solana.Mainnet`) |
| **SOL Balance &amp; Faucet** | Built-in **1 SOL Devnet Airdrop** (`requestAirdrop`) | Real mobile wallet SOL balance |
| **SPL USDC Mint** | Devnet Circle USDC (`4zMMC9srt5Ri5X14GAgXhaHii3GnPAEERYPJgZJDncDU`) via [faucet.circle.com](https://faucet.circle.com/) | Mainnet Circle USDC (`EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v`) |
| **Single &amp; Bulk Execution** | MWA-signed **SPL Memo + ComputeBudget** single &amp; `CategoryBasket` transactions | MWA-signed **Jupiter v6 (`lite-api.jup.ag/swap/v1`)** single &amp; multi-leg swaps (`wrapAndUnwrapSol = true`) |
| **SOL &rarr; USDC Converter** | Free Devnet USDC via [Circle Testnet Faucet](https://faucet.circle.com/) (Jupiter public API routes Mainnet pools) | Instant in-app **Convert SOL &rarr; USDC** sheet via Jupiter v6 + MWA |

---

## CoinGecko Proxy Setup (Zero-Key APK Hygiene)

PocketDEX runs out of the box against public CoinGecko v3 &amp; GeckoTerminal v2 endpoints. For **CoinGecko Analyst / Pro API** keys without embedding secrets in the APK:

```bash
cd proxy
cp .env.example .env   # Paste COINGECKO_API_KEY=... and COINGECKO_TIER=analyst
npm start
```

Paste your hosted proxy URL inside **Wallet &amp; Settings &rarr; CoinGecko Proxy URL** and tap **Save &amp; Sync Live Data**.

---

## Build &amp; Verify From Source

```bash
git clone https://github.com/emyrax/Pocket-Dex-.git
cd Pocket-Dex-

# Run JVM &amp; Robolectric Compose UI smoke tests
gradle :app:testDebugUnitTest

# Build installable APK (also mirrored to releases/app-debug.apk)
gradle :app:assembleDebug
```

<div align="center">
  <sub>Built natively for Solana Mobile Seeker &bull; Powered by CoinGecko, GeckoTerminal &amp; Jupiter v6 &bull; Zero Bundled Secrets</sub>
</div>
