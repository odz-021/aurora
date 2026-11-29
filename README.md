# AURORA Trading Analyzer

Android app for public Deriv market data with technical-analysis tools.

## Android features
- Deriv public market WebSocket connection.
- Searchable instrument catalogue returned by Deriv.
- M1, M5, M15 and H1 candle analysis.
- EMA 20/50, RSI 14, ATR 14 and a conservative BUY/SELL/WAIT rule set.
- Local signal history and position-risk estimate calculator.
- Settings tab with GitHub Releases update checker.
- Signal-only: no trade execution.

## Build APK
Every push to `main` builds a debug APK:
1. Open **Actions** → **Build AURORA Android APK**.
2. Wait for the workflow to finish successfully.
3. Download the `aurora-debug-apk` artifact and extract `app-debug.apk`.

## Signed updates
Android only permits an in-place update when the APK has the same signing certificate as the installed app. Never publish a release-signed APK without a persistent private keystore.

To enable signed GitHub Releases, add these repository Actions secrets:
- `AURORA_KEYSTORE_BASE64`: base64-encoded persistent JKS/keystore file.
- `AURORA_KEYSTORE_PASSWORD`
- `AURORA_KEY_ALIAS`
- `AURORA_KEY_PASSWORD`

Then push a version tag such as `v1.2.0`. The workflow publishes the signed release APK; the in-app updater checks the latest GitHub Release. Keep the keystore and passwords backed up securely and never commit them.

## Current scope and limitations
- The Deriv Trader public feed works independently of MT5.
- XAUUSD/Forex via Deriv MT5 requires a Windows MT5 terminal or VPS running the bridge EA and a separately deployed HTTPS backend. This repository does not host a 24/7 backend.
- Push notifications require a deployed backend and Firebase configuration; they are not active by default.
- SMC/ICT elements are approximated by simple price/structure rules, not a full institutional-grade implementation. Validate on demo and backtest before relying on signals.
- Risk calculator estimates lot size only when the user supplies the correct broker-specific point value and contract specification.

## Security
No broker password or trading token is required for public market data. Never commit credentials, signing keys, or API secrets.
