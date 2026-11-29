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

## One-time signing-key setup from an Android phone

Do this before uninstalling the currently installed app. The keystore is the permanent identity of AURORA updates.

1. Install **Termux from F-Droid** (not an unofficial APK mirror). Open it and run:
   ```sh
   pkg update -y
   pkg install openjdk-17 coreutils -y
   ```
   If Termux says the `openjdk-17` package is unavailable, stop and ask for help; do not create a different key with another tool.
2. Create the permanent keystore:
   ```sh
   keytool -genkeypair -v -keystore aurora-release.jks -alias aurora -keyalg RSA -keysize 2048 -validity 10000
   ```
   Choose a strong password and use the same password for the keystore and key when prompted. Keep it private. Remember the alias `aurora`.
3. Make a Base64 copy:
   ```sh
   base64 -w 0 aurora-release.jks > aurora-keystore-base64.txt
   ```
   Open that text file in a text editor and copy its entire contents.
4. In GitHub mobile browser, open **odz-021/aurora → Settings → Secrets and variables → Actions → New repository secret**. Add these four secrets:
   - `AURORA_KEYSTORE_BASE64`: entire contents of `aurora-keystore-base64.txt`
   - `AURORA_KEYSTORE_PASSWORD`: the password chosen above
   - `AURORA_KEY_ALIAS`: `aurora`
   - `AURORA_KEY_PASSWORD`: the same password
5. Never upload `aurora-release.jks` or the passwords into repository files, issues, chat, or screenshots. Keep a second encrypted backup of the JKS file in a safe place. Losing it means future in-place updates become impossible.
6. After all four secrets are saved, create a version tag such as `v1.2.0`. The Android workflow verifies the key and publishes the signed APK as a GitHub Release.

The current debug APK cannot be updated in place by the new release key. After the first signed APK is built and the Release page shows its APK asset, uninstall the old AURORA once, install that signed APK, and future signed releases using the same keystore can update in place.
