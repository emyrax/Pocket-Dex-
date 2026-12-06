import http from "node:http";
import fs from "node:fs";
import path from "node:path";

// Lightweight .env loader for local development without external npm dependencies
const envPath = path.resolve(process.cwd(), ".env");
if (fs.existsSync(envPath)) {
  const lines = fs.readFileSync(envPath, "utf8").split(/\r?\n/);
  for (const line of lines) {
    const trimmed = line.trim();
    if (!trimmed || trimmed.startsWith("#")) continue;
    const eq = trimmed.indexOf("=");
    if (eq > 0) {
      const k = trimmed.slice(0, eq).trim();
      const v = trimmed.slice(eq + 1).trim().replace(/^["']|["']$/g, "");
      if (!process.env[k]) process.env[k] = v;
    }
  }
}

const PORT = Number(process.env.PORT || 3000);
const API_KEY = (process.env.COINGECKO_API_KEY || "").trim();
const TIER = (process.env.COINGECKO_TIER || "analyst").trim().toLowerCase();
const IS_PAID_PRO = API_KEY.length > 0 && (TIER === "analyst" || TIER === "pro");

const CG_BASE = IS_PAID_PRO
  ? "https://pro-api.coingecko.com/api/v3"
  : "https://api.coingecko.com/api/v3";

const ONCHAIN_BASE = IS_PAID_PRO
  ? "https://pro-api.coingecko.com/api/v3/onchain"
  : "https://api.geckoterminal.com/api/v2";

const cache = new Map();
let mintCatalogCache = { expiresAt: 0, byId: new Map(), bySymbol: new Map() };

function cgHeaders() {
  const headers = {
    Accept: "application/json",
    "User-Agent": "PocketDEX-Proxy/1.0"
  };
  if (API_KEY) {
    if (IS_PAID_PRO) {
      headers["x-cg-pro-api-key"] = API_KEY;
    } else {
      headers["x-cg-demo-api-key"] = API_KEY;
    }
  }
  return headers;
}

async function fetchJsonCached(url, ttlMs = 10_000) {
  const hit = cache.get(url);
  if (hit && hit.expiresAt > Date.now()) {
    return hit.data;
  }
  const resp = await fetch(url, { headers: cgHeaders() });
  if (!resp.ok) {
    const text = await resp.text().catch(() => "");
    throw new Error(`Upstream ${resp.status} for ${url}: ${text.slice(0, 180)}`);
  }
  const data = await resp.json();
  cache.set(url, { expiresAt: Date.now() + ttlMs, data });
  return data;
}

async function ensureSolanaMintCatalog() {
  if (mintCatalogCache.expiresAt > Date.now() && mintCatalogCache.byId.size > 0) {
    return mintCatalogCache;
  }
  try {
    const list = await fetchJsonCached(
      `${CG_BASE}/coins/list?include_platform=true`,
      3_600_000
    );
    const byId = new Map();
    const bySymbol = new Map();
    for (const item of list) {
      const solMint = item?.platforms?.solana?.trim();
      if (solMint) {
        byId.set(item.id, solMint);
        const sym = String(item.symbol || "").toUpperCase();
        if (sym && !bySymbol.has(sym)) {
          bySymbol.set(sym, { id: item.id, mint: solMint });
        }
      }
    }
    mintCatalogCache = {
      expiresAt: Date.now() + 3_600_000,
      byId,
      bySymbol
    };
  } catch (err) {
    console.warn("Mint catalog warm warning:", err.message);
  }
  return mintCatalogCache;
}

function inferSolanaCategory(id, symbol, name) {
  const hay = `${id} ${symbol} ${name}`.toLowerCase();
  if (/bonk|wif|popcat|samo|fart|pnut|pengu|meme|pump/.test(hay)) return "Memes";
  if (/jito|msol|bsol|staked/.test(hay)) return "Liquid Staking";
  if (/render|helium|hnt|hivemapper|io\.net/.test(hay)) return "DePIN";
  if (/nosana|ai16z|griffain|virtual|\bai\b/.test(hay)) return "Solana AI";
  if (/atlas|gmt|aurory/.test(hay)) return "Gaming";
  return "DeFi";
}

function parseOnchainPools(payload) {
  const tokenMeta = new Map();
  for (const inc of payload?.included || []) {
    const attrs = inc?.attributes || {};
    tokenMeta.set(inc.id, {
      symbol: String(attrs.symbol || "").toUpperCase(),
      image: attrs.image_url || null
    });
  }

  const out = [];
  for (const pool of payload?.data || []) {
    const attrs = pool?.attributes || {};
    const rels = pool?.relationships || {};
    const poolAddress = attrs.address;
    const poolName = attrs.name || "";
    const price = Number(attrs.base_token_price_usd || 0);
    if (!poolAddress || !Number.isFinite(price) || price <= 0) continue;

    const baseTokenId = rels?.base_token?.data?.id || "";
    const mintAddress = baseTokenId.replace(/^solana_/, "");
    if (!mintAddress) continue;

    const meta = tokenMeta.get(baseTokenId);
    const symbol = (meta?.symbol || poolName.split("/")[0]?.trim() || "").toUpperCase().slice(0, 12);
    if (!symbol || symbol === "USDC" || symbol === "USDT") continue;

    const liq = Number(attrs.reserve_in_usd || 0);
    const vol = Number(attrs.volume_usd?.h24 || 0);
    const ch24 = Number(attrs.price_change_percentage?.h24 || 0);

    out.push({
      id: `gt_${mintAddress.slice(0, 12)}`,
      symbol,
      name: poolName.split("/")[0]?.trim() || symbol,
      mintAddress,
      poolAddress,
      category: inferSolanaCategory(symbol.toLowerCase(), symbol, poolName),
      priceUsdc: price,
      change24hPct: ch24,
      poolLiquidityUsd: liq,
      volume24hUsd: vol,
      image: meta?.image || null
    });
  }
  return out;
}

function mapTimeframe(tfLabel) {
  switch (String(tfLabel || "15m").toLowerCase()) {
    case "15s":
    case "1m":
      return { endpointTf: "minute", aggregate: 1 };
    case "5m":
      return { endpointTf: "minute", aggregate: 5 };
    case "15m":
      return { endpointTf: "minute", aggregate: 15 };
    case "1h":
      return { endpointTf: "hour", aggregate: 1 };
    case "4h":
      return { endpointTf: "hour", aggregate: 4 };
    case "1d":
      return { endpointTf: "day", aggregate: 1 };
    default:
      return { endpointTf: "minute", aggregate: 15 };
  }
}

function sendJson(res, status, payload) {
  res.writeHead(status, {
    "Content-Type": "application/json; charset=utf-8",
    "Access-Control-Allow-Origin": "*"
  });
  res.end(JSON.stringify(payload));
}

const server = http.createServer(async (req, res) => {
  try {
    const reqUrl = new URL(req.url || "/", `http://${req.headers.host || "localhost"}`);
    const pathname = reqUrl.pathname;

    if (pathname === "/health") {
      return sendJson(res, 200, {
        ok: true,
        tier: TIER,
        paidKeyConfigured: IS_PAID_PRO,
        cgBase: CG_BASE,
        onchainBase: ONCHAIN_BASE
      });
    }

    if (pathname === "/api/categories") {
      const curated = [
        { id: "solana-meme-coins", name: "Memes" },
        { id: "depin", name: "DePIN" },
        { id: "artificial-intelligence", name: "Solana AI" },
        { id: "decentralized-finance-defi", name: "DeFi" },
        { id: "liquid-staking-tokens", name: "Liquid Staking" },
        { id: "gaming", name: "Gaming" }
      ];
      try {
        const liveCats = await fetchJsonCached(
          `${CG_BASE}/coins/categories?order=market_cap_desc`,
          300_000
        );
        const byId = new Map(liveCats.map((c) => [c.id, c]));
        const enriched = curated.map((c) => ({
          id: c.id,
          name: c.name,
          marketCapChange24h: Number(byId.get(c.id)?.market_cap_change_24h || 0)
        }));
        return sendJson(res, 200, enriched);
      } catch {
        return sendJson(res, 200, curated);
      }
    }

    if (pathname === "/api/markets") {
      const catalog = await ensureSolanaMintCatalog();
      const [trendingRaw, topPoolsRaw, cgMarketsRaw] = await Promise.allSettled([
        fetchJsonCached(
          `${ONCHAIN_BASE}/networks/solana/trending_pools?include=base_token,quote_token&page=1`,
          15_000
        ),
        fetchJsonCached(
          `${ONCHAIN_BASE}/networks/solana/pools?include=base_token,quote_token&page=1`,
          15_000
        ),
        fetchJsonCached(
          `${CG_BASE}/coins/markets?vs_currency=usd&category=solana-ecosystem&order=volume_desc&per_page=50&page=1&sparkline=false&price_change_percentage=24h`,
          15_000
        )
      ]);

      const poolsByMint = new Map();
      const poolsBySymbol = new Map();
      for (const result of [trendingRaw, topPoolsRaw]) {
        if (result.status !== "fulfilled") continue;
        for (const p of parseOnchainPools(result.value)) {
          const prev = poolsByMint.get(p.mintAddress);
          if (!prev || p.poolLiquidityUsd > prev.poolLiquidityUsd) {
            poolsByMint.set(p.mintAddress, p);
            poolsBySymbol.set(p.symbol, p);
          }
        }
      }

      const tokens = [];
      const seenMints = new Set();
      if (cgMarketsRaw.status === "fulfilled" && Array.isArray(cgMarketsRaw.value)) {
        for (const item of cgMarketsRaw.value) {
          const id = item.id;
          const symbol = String(item.symbol || "").toUpperCase();
          if (!id || !symbol || symbol === "USDC" || symbol === "USDT" || symbol === "USDS") continue;
          const price = Number(item.current_price || 0);
          if (!Number.isFinite(price) || price <= 0) continue;

          const mintAddress =
            catalog.byId.get(id) ||
            (catalog.bySymbol.get(symbol)?.id === id ? catalog.bySymbol.get(symbol)?.mint : "") ||
            poolsBySymbol.get(symbol)?.mintAddress ||
            (symbol === "SOL" ? "So11111111111111111111111111111111111111112" : "");
          if (!mintAddress) continue;

          const poolMatch = poolsByMint.get(mintAddress) || poolsBySymbol.get(symbol);
          const vol = Number(item.total_volume || 0);
          seenMints.add(mintAddress);

          tokens.push({
            id,
            symbol,
            name: item.name || symbol,
            mintAddress,
            poolAddress: poolMatch?.poolAddress || "",
            category: inferSolanaCategory(id, symbol, item.name || symbol),
            priceUsdc: price,
            change24hPct: Number(item.price_change_percentage_24h || 0),
            poolLiquidityUsd: poolMatch?.poolLiquidityUsd || vol * 0.25,
            volume24hUsd: poolMatch?.volume24hUsd || vol,
            image: item.image || poolMatch?.image || null
          });
        }
      }

      // Append long-tail Solana DEX pools not covered by the top CoinGecko market list
      for (const longTailPool of poolsByMint.values()) {
        if (!seenMints.has(longTailPool.mintAddress) && longTailPool.symbol !== "SOL") {
          tokens.push(longTailPool);
        }
      }

      tokens.sort((a, b) => (b.volume24hUsd || 0) - (a.volume24hUsd || 0));
      return sendJson(res, 200, tokens);
    }

    if (pathname === "/api/prices") {
      const ids = reqUrl.searchParams.get("ids") || "solana";
      const data = await fetchJsonCached(
        `${CG_BASE}/simple/price?ids=${encodeURIComponent(ids)}&vs_currencies=usd`,
        8_000
      );
      return sendJson(res, 200, data);
    }

    if (pathname.startsWith("/api/pools/")) {
      const poolAddress = decodeURIComponent(pathname.replace("/api/pools/", "").split("/")[0]);
      const tf = reqUrl.searchParams.get("tf") || "15m";
      const { endpointTf, aggregate } = mapTimeframe(tf);
      const raw = await fetchJsonCached(
        `${ONCHAIN_BASE}/networks/solana/pools/${encodeURIComponent(poolAddress)}/ohlcv/${endpointTf}?aggregate=${aggregate}&limit=42`,
        12_000
      );
      const ohlcv = (raw?.data?.attributes?.ohlcv_list || []).slice().sort((a, b) => a[0] - b[0]);
      return sendJson(res, 200, { poolAddress, tf, ohlcv });
    }

    if (pathname.startsWith("/api/trades/")) {
      const poolAddress = decodeURIComponent(pathname.replace("/api/trades/", "").split("/")[0]);
      const raw = await fetchJsonCached(
        `${ONCHAIN_BASE}/networks/solana/pools/${encodeURIComponent(poolAddress)}/trades`,
        10_000
      );
      return sendJson(res, 200, raw);
    }

    if (pathname === "/api/gainers-losers") {
      const catalog = await ensureSolanaMintCatalog();
      try {
        const gl = await fetchJsonCached(
          `${CG_BASE}/coins/top_gainers_losers?vs_currency=usd&duration=24h`,
          20_000
        );
        const combined = [...(gl?.top_gainers || []), ...(gl?.top_losers || [])];
        const formatted = combined
          .filter((item) => item?.id && Number(item?.usd || 0) > 0)
          .map((item) => {
            const sym = String(item.symbol || "").toUpperCase();
            return {
              id: item.id,
              symbol: sym,
              name: item.name || sym,
              priceUsd: Number(item.usd || 0),
              change24hPct: Number(item.usd_24h_change || 0),
              volume24hUsd: Number(item.usd_24h_vol || 0),
              mintAddress: catalog.byId.get(item.id) || catalog.bySymbol.get(sym)?.mint || "",
              image: item.image || null
            };
          });
        return sendJson(res, 200, formatted);
      } catch {
        // Fallback for non-Analyst tiers: compute 24h gainers & losers from Solana Ecosystem markets
        const mkts = await fetchJsonCached(
          `${CG_BASE}/coins/markets?vs_currency=usd&category=solana-ecosystem&order=volume_desc&per_page=50&page=1&sparkline=false&price_change_percentage=24h`,
          20_000
        );
        const formatted = (Array.isArray(mkts) ? mkts : [])
          .filter((m) => m?.id && Number(m?.current_price || 0) > 0)
          .sort((a, b) => Math.abs(Number(b.price_change_percentage_24h || 0)) - Math.abs(Number(a.price_change_percentage_24h || 0)))
          .slice(0, 14)
          .map((m) => {
            const sym = String(m.symbol || "").toUpperCase();
            return {
              id: m.id,
              symbol: sym,
              name: m.name || sym,
              priceUsd: Number(m.current_price || 0),
              change24hPct: Number(m.price_change_percentage_24h || 0),
              volume24hUsd: Number(m.total_volume || 0),
              mintAddress: catalog.byId.get(m.id) || catalog.bySymbol.get(sym)?.mint || "",
              image: m.image || null
            };
          });
        return sendJson(res, 200, formatted);
      }
    }

    return sendJson(res, 404, { error: "Not found" });
  } catch (err) {
    console.error("Proxy error:", err);
    return sendJson(res, 502, { error: err.message || "Upstream error" });
  }
});

server.listen(PORT, () => {
  console.log(
    `PocketDEX CoinGecko Proxy listening on http://localhost:${PORT} (tier=${TIER}, key=${IS_PAID_PRO ? "PRO/ANALYST" : API_KEY ? "DEMO" : "PUBLIC"})`
  );
});
