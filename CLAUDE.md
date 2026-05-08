# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```powershell
# Debug APK
.\gradlew.bat assembleDebug

# Release APK (needs keystore — see Signing below)
.\gradlew.bat assembleRelease

# Unit tests
.\gradlew.bat test

# Single test class
.\gradlew.bat :app:testDebugUnitTest --tests "com.bukuwarung.app.domain.usecase.CreateTransactionUseCaseTest"

# Install on connected device
.\gradlew.bat installDebug

# Clean
.\gradlew.bat clean
```

**Signing release build** — set in `local.properties` (not committed):
```
keystorePath=C\:/path/to/keystore.jks
keystorePassword=yourpass
keyAlias=youralias
keyPassword=yourpass
```
Or via env vars: `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

**Gradle wrapper jar missing?** Run once: `gradle wrapper --gradle-version 8.7` (requires Gradle installed globally).

**Android SDK not set?** Uncomment and edit `local.properties`: `sdk.dir=C\:\\Users\\<you>\\AppData\\Local\\Android\\Sdk`

## Project Overview

**Buku Warung Usaha Mikro** — offline-first Android POS app for Indonesian micro-businesses (UMKM). Target: warung kelontong, kios sembako, agen pulsa with 1–5 employees.

Key constraints:
- **100% offline** — no internet required, no Firebase, no cloud sync
- **APK size < 8 MB** — no Hilt/Dagger, no heavy DI frameworks
- **Min Android 5.0, 1 GB RAM** — optimize for low-end devices

## Tech Stack

| Layer | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose |
| Database | Room (SQLite) |
| Async | Kotlin Coroutines + Flow |
| Barcode | ML Kit (camera) |
| Thermal print | escpos-coffee (customized, Bluetooth) |

## Architecture

Clean architecture with no DI framework. Manual dependency wiring.

```
app/
  data/
    db/          # Room database, DAOs, entities
    repository/  # Repository implementations
  domain/
    model/       # Domain models
    repository/  # Repository interfaces
    usecase/     # Business logic
  ui/
    screens/     # Compose screens per feature
    components/  # Shared composables
  util/          # Helpers: barcode, printing, backup, license
```

## Database Schema

- **Store** — single-row store profile (name, owner, phone, receipt footer, logo)
- **Product** — barcode, name, sell price, stock, category
- **Transaction + TransactionItem** — cashier, timestamp, items with **price snapshot** (snapshot at sale time, never updates retroactively), discount, payment method, status
- **StockLog** — audit trail for every stock change (sale / return / manual adjustment)

## Feature Phases

**MVP (build first):**
- Store setup wizard (new store OR restore from `.bwdb` file)
- POS/cashier: barcode scan via camera, manual product search, cart, discount, payment
- Stock management: CRUD, color-coded low-stock indicator
- Receipt: screen preview + Bluetooth thermal print + save as image (share to WhatsApp)
- Local backup/restore: export/import `.bwdb` file

**V1.1 (premium, paid Rp 50.000 one-time):**
- Sales reports with charts (7–30 days)
- Product category filter
- Auto-backup on every N transactions
- PIN protection for reports/settings

## License System

Offline license validation only. Hash device hardware ID → compare against stored license key. Prevents APK copy to another device. No network call ever made.

## Distribution

APK distributed via WhatsApp groups and Google Drive links — not Play Store initially.
