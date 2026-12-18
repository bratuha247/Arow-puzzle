# ArrowMind: Puzzle Quest

A native portrait Android logic puzzle game built with **Kotlin**, **Jetpack Compose**, **Canvas 2D**, **Room**, **DataStore**, procedural offline audio, and **Google AdMob + UMP**.

## Key Features
- **1,000 Unique Solvable Levels** across **10 themed worlds** (100 levels each): Green Valley, Blue Ocean, Crystal Mountains, Desert Kingdom, Neon City, Frozen Planet, Magic Forest, Lava Kingdom, Cosmic Galaxy, and Ultimate Dimension.
- **Tactile 2.5D Gameplay**: Smooth rounded ceramic tiles with contact shadows, directional arrows (`Up`, `Down`, `Left`, `Right`), shaped board masks (Rectangle, Diamond, Cross, Ring, Octagon, Hourglass, Frame, Steps, Chamber, Portal), exit flights, particle bursts, blocked wobble + obstacle highlight, and golden hint sightlines.
- **Forgiving Early Worlds + Quest Lives**: Max 5 lives regenerating 1 every 30 minutes with monotonic/wall-clock anti-tamper protection. Worlds 1–2 are forgiving (no life lost on blocked taps); from World 3 onward, blocked taps consume 1 life.
- **Cosmetic Shop (60 Items)**: 20 Arrow Skins, 10 Board Themes, 10 Backgrounds, 10 Particle Effects, and 10 Special FX — all rendered live procedurally on Canvas.
- **42 Achievements & Daily Challenges**: Offline deterministic daily puzzles, 7-day calendar tracking, streak rewards, daily login bonus, and claimable achievement badges.
- **Procedural Offline Audio**: Synthesized PCM sound effects (combo-scaled launch chimes, clicks, blocked thuds, fanfares) and a calming ambient harmonic music loop with independent volume toggles and haptics.
- **Google AdMob + UMP Consent**: Official Google Mobile Ads SDK (`play-services-ads:25.6.0`) and User Messaging Platform (`user-messaging-platform:4.0.0`) configured with official Google **test** ad unit IDs.
  - Interstitial ads strictly after every 3 completed levels (after leaving the victory screen, never during gameplay or launch, with cooldown).
  - Optional rewarded ads for +1 Life, Free Hint, 2× Level Coins, and Shop Bonus Chest (+100 Coins).
  - Adaptive banners strictly on non-gameplay screens (Main Menu bottom, Shop bottom).

## Replacing Test AdMob IDs for Production
1. Open `app/src/main/AndroidManifest.xml` and replace `com.google.android.gms.ads.APPLICATION_ID` (`ca-app-pub-3940256099942544~3347511713`) with your real AdMob App ID.
2. Open `app/src/main/java/com/example/ads/AdMobConfig.kt` and replace `BANNER_UNIT_ID`, `INTERSTITIAL_UNIT_ID`, and `REWARDED_UNIT_ID` with your real ad unit IDs.
3. Set `IS_TEST_MODE = false` and configure `TEST_DEVICE_IDS` only for QA devices.
4. Configure your consent message in the AdMob console under **Privacy & messaging** for UMP.
