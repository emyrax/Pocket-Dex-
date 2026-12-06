# PocketDEX Startup Website (Vercel Ready)

Standalone Next.js App Router marketing & investor pitch website for **PocketDEX** inside `/website`, modeled after the showcase video and bundled with a one-click Android APK installer (`public/downloads/PocketDEX-app-debug.apk`).

## Deploy on Vercel

1. Import the repository on [Vercel](https://vercel.com/new).
2. Set **Root Directory** to `website`.
3. Leave **Build Command** (`npm run build`) and **Output Directory** defaults as-is.
4. Deploy — `vercel.json` automatically sets `Content-Type: application/vnd.android.package-archive` and `Content-Disposition: attachment` headers on `/downloads/PocketDEX-app-debug.apk` so clicking **Install App Now** starts downloading immediately.

## Local Development

```bash
cd website
npm install
npm run dev
```
