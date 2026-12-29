# BLRfood — Android App

Native Jetpack Compose & Material 3 Android client for **BLRfood** (`blrfood.com`), a curated guide to 60+ standout Bengaluru restaurants, heritage tiffin shrines, microbreweries, cafés, and late-night biryani spots.

## Highlights
- **Android 15+ (API 35+) Ready**: `compileSdk = 36`, `targetSdk = 35`, `minSdk = 26`, edge-to-edge system bars, IME-aware sheets, and Predictive Back support.
- **Material 3 UI**: Tonal surface container hierarchy, Light & Dark theme switcher, 48dp+ ergonomic touch targets, and crisp serif + sans-serif typography.
- **Smooth Discovery & Filtering**: Debounced background search, neighborhood/cuisine/budget/dietary filters, sorting, and precomputed live Open/Closed status badges.
- **Authentic Restaurant Logos**: Async loading with Coil memory + disk caching and category-tinted monogram + emoji fallbacks.
- **Interactive Bengaluru Map**: OpenStreetMap tile rendering with pan/zoom gestures, category pins, and slide-up preview cards.
- **Wishlist, Roulette & Story Cards**: Persistent local wishlist, "Surprise Me" roulette dialog, WhatsApp/Email/native trail sharing, and 1080×1920 PNG Story Card export.

## Tech Stack
- Kotlin + Jetpack Compose + Material 3
- ViewModel + StateFlow + Coroutines
- Coil (`coil-compose`) for image loading & caching
- OpenStreetMap tiles + Android `Canvas` / `FileProvider` / `MediaStore`

## Build & Run
```bash
./gradlew assembleDebug
```
Or open the project directory in Android Studio and run the `:app` configuration on an Android 8.0+ (recommended Android 15+) device or emulator.
