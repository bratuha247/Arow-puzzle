package com.example.ads

/**
 * Centralized Google AdMob configuration.
 *
 * All IDs below are OFFICIAL Google AdMob test IDs for safe development & QA.
 * Before publishing to Google Play:
 * 1. Replace the APPLICATION_ID meta-data value in app/src/main/AndroidManifest.xml.
 * 2. Replace the ad unit IDs below with your real AdMob ad unit IDs.
 * 3. Set IS_TEST_MODE = false and clear/update TEST_DEVICE_IDS.
 */
object AdMobConfig {
    const val IS_TEST_MODE = true

    // Official Google AdMob test ad unit IDs
    const val BANNER_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"
    const val INTERSTITIAL_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    const val REWARDED_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

    // Frequency cap rules
    const val LEVELS_BETWEEN_INTERSTITIALS = 3
    const val INTERSTITIAL_COOLDOWN_MS = 60_000L

    // Add hashed test device IDs from Logcat when verifying on physical hardware
    val TEST_DEVICE_IDS: List<String> = emptyList()
}
