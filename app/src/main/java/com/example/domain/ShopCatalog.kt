package com.example.domain

import androidx.compose.ui.graphics.Color

/**
 * 60 unique procedural cosmetic shop items:
 * - 20 Arrow Skins
 * - 10 Board Themes
 * - 10 Backgrounds
 * - 10 Particle Effects
 * - 10 Special Visual Effects
 */
object ShopCatalog {
    const val DEFAULT_ARROW_SKIN = "arrow_ceramic"
    const val DEFAULT_BOARD_THEME = "board_pearl"
    const val DEFAULT_BACKGROUND = "bg_world_auto"
    const val DEFAULT_PARTICLE = "part_sparkle"
    const val DEFAULT_FX = "fx_clean_glow"

    val defaultIds: Set<String> = setOf(
        DEFAULT_ARROW_SKIN,
        DEFAULT_BOARD_THEME,
        DEFAULT_BACKGROUND,
        DEFAULT_PARTICLE,
        DEFAULT_FX,
    )

    val arrowSkins: List<ShopItem> = listOf(
        ShopItem("arrow_ceramic", "Ceramic Classic", "Crisp enamel 2.5D tiles", CosmeticCategory.ARROW_SKIN, 0, Color(0xFF3B5BFF), Color(0xFF14B881), Color(0xFFF5A623), 0, true),
        ShopItem("arrow_cobalt", "Cobalt Steel", "Brushed deep blue alloy", CosmeticCategory.ARROW_SKIN, 150, Color(0xFF1D4ED8), Color(0xFF3B82F6), Color(0xFF93C5FD), 1),
        ShopItem("arrow_emerald", "Emerald Jade", "Polished forest gemstone", CosmeticCategory.ARROW_SKIN, 180, Color(0xFF059669), Color(0xFF34D399), Color(0xFFA7F3D0), 2),
        ShopItem("arrow_coral", "Coral Pulse", "Warm sunset ceramic", CosmeticCategory.ARROW_SKIN, 200, Color(0xFFE11D48), Color(0xFFFB7185), Color(0xFFFECDD3), 3),
        ShopItem("arrow_amber", "Solar Amber", "Honey-gold glowing bevel", CosmeticCategory.ARROW_SKIN, 220, Color(0xFFD97706), Color(0xFFFBBF24), Color(0xFFFEF3C7), 4),
        ShopItem("arrow_mint", "Arctic Mint", "Frosted cool pastel tiles", CosmeticCategory.ARROW_SKIN, 240, Color(0xFF0D9488), Color(0xFF2DD4BF), Color(0xFFCCFBF1), 5),
        ShopItem("arrow_royal", "Royal Amethyst", "Deep violet jewel facets", CosmeticCategory.ARROW_SKIN, 280, Color(0xFF6D28D9), Color(0xFFA78BFA), Color(0xFFEDE9FE), 6),
        ShopItem("arrow_neon_cyan", "Neon Cyber", "Electric cyan rim glow", CosmeticCategory.ARROW_SKIN, 320, Color(0xFF0F172A), Color(0xFF06B6D4), Color(0xFF67E8F9), 7),
        ShopItem("arrow_neon_pink", "Synthwave", "Hot magenta neon core", CosmeticCategory.ARROW_SKIN, 340, Color(0xFF1E1B4B), Color(0xFFEC4899), Color(0xFFF9A8D4), 8),
        ShopItem("arrow_obsidian", "Obsidian Gold", "Matte black & gold inlay", CosmeticCategory.ARROW_SKIN, 380, Color(0xFF18181B), Color(0xFF3F3F46), Color(0xFFF5A623), 9),
        ShopItem("arrow_crystal", "Prism Crystal", "Faceted diamond chevron", CosmeticCategory.ARROW_SKIN, 420, Color(0xFF38BDF8), Color(0xFF818CF8), Color(0xFFFFFFFF), 10),
        ShopItem("arrow_lava", "Magma Core", "Cracked ember molten glow", CosmeticCategory.ARROW_SKIN, 450, Color(0xFF7F1D1D), Color(0xFFEA580C), Color(0xFFFDE047), 11),
        ShopItem("arrow_sakura", "Sakura Petal", "Soft blossom pearl tiles", CosmeticCategory.ARROW_SKIN, 480, Color(0xFFBE185D), Color(0xFFF472B6), Color(0xFFFCE7F3), 12),
        ShopItem("arrow_bamboo", "Zen Bamboo", "Organic sage woodgrain", CosmeticCategory.ARROW_SKIN, 500, Color(0xFF3F6212), Color(0xFF84CC16), Color(0xFFECFCCB), 13),
        ShopItem("arrow_ocean", "Tidal Glass", "Deep sea translucent sheen", CosmeticCategory.ARROW_SKIN, 520, Color(0xFF0369A1), Color(0xFF22D3EE), Color(0xFFE0F2FE), 14),
        ShopItem("arrow_comet", "Comet Bolt", "Aerodynamic racing chevron", CosmeticCategory.ARROW_SKIN, 560, Color(0xFF1E3A8A), Color(0xFF60A5FA), Color(0xFFFDE68A), 15),
        ShopItem("arrow_holo", "Holo Foil", "Iridescent shifting prism", CosmeticCategory.ARROW_SKIN, 640, Color(0xFF6366F1), Color(0xFF14B8A6), Color(0xFFF472B6), 16),
        ShopItem("arrow_marble", "Ivory Marble", "Sculpted white stone & brass", CosmeticCategory.ARROW_SKIN, 680, Color(0xFFE2E8F0), Color(0xFF94A3B8), Color(0xFFB45309), 17),
        ShopItem("arrow_aurora", "Aurora Borealis", "Polar teal & violet glow", CosmeticCategory.ARROW_SKIN, 750, Color(0xFF042F2E), Color(0xFF10B981), Color(0xFFA855F7), 18),
        ShopItem("arrow_ultimate", "Master Crown", "Radiant gold & cosmic ink", CosmeticCategory.ARROW_SKIN, 950, Color(0xFF312E81), Color(0xFFF5A623), Color(0xFFFFFBEB), 19),
    )

    val boardThemes: List<ShopItem> = listOf(
        ShopItem("board_pearl", "World Adaptive", "Matches each world palette", CosmeticCategory.BOARD_THEME, 0, Color(0xFFF4F6FB), Color(0xFFDCE4F2), Color(0xFF3B5BFF), 0, true),
        ShopItem("board_ceramic", "Pure Ceramic", "Clean gallery white frame", CosmeticCategory.BOARD_THEME, 180, Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFF64748B), 1),
        ShopItem("board_walnut", "Warm Walnut", "Classic tabletop wood", CosmeticCategory.BOARD_THEME, 240, Color(0xFF6D4C41), Color(0xFF4E342E), Color(0xFFD7CCC8), 2),
        ShopItem("board_slate", "Midnight Slate", "Deep architectural stone", CosmeticCategory.BOARD_THEME, 280, Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF38BDF8), 3),
        ShopItem("board_mint", "Soft Mint", "Calming botanical tray", CosmeticCategory.BOARD_THEME, 300, Color(0xFFE6FAF3), Color(0xFFB5EBD7), Color(0xFF059669), 4),
        ShopItem("board_sand", "Dune Sandstone", "Sun-warmed desert tablet", CosmeticCategory.BOARD_THEME, 340, Color(0xFFFDF3E1), Color(0xFFEBD2A4), Color(0xFFD97706), 5),
        ShopItem("board_cyber", "Cyber Grid", "Dark chassis with cyan lines", CosmeticCategory.BOARD_THEME, 420, Color(0xFF0E172A), Color(0xFF172554), Color(0xFF22D3EE), 6),
        ShopItem("board_frosted", "Glacial Glass", "Crisp frosted crystal plate", CosmeticCategory.BOARD_THEME, 460, Color(0xFFEBF7FF), Color(0xFFBFE2FA), Color(0xFF0284C7), 7),
        ShopItem("board_obsidian", "Royal Obsidian", "Velvet dark with gold trim", CosmeticCategory.BOARD_THEME, 560, Color(0xFF14111D), Color(0xFF272136), Color(0xFFF5A623), 8),
        ShopItem("board_astral", "Astral Prism", "Deep indigo cosmic slab", CosmeticCategory.BOARD_THEME, 700, Color(0xFF191138), Color(0xFF311B6B), Color(0xFFE879F9), 9),
    )

    val backgrounds: List<ShopItem> = listOf(
        ShopItem("bg_world_auto", "World Atmosphere", "Shifts with your current world", CosmeticCategory.BACKGROUND, 0, Color(0xFF10B981), Color(0xFF3B5BFF), Color(0xFFF3F6FC), 0, true),
        ShopItem("bg_morning", "Cloudy Dawn", "Soft sunlit morning sky", CosmeticCategory.BACKGROUND, 200, Color(0xFFFFF3E0), Color(0xFFDBEAFE), Color(0xFFF59E0B), 1),
        ShopItem("bg_lagoon", "Azure Lagoon", "Breezy tropical gradients", CosmeticCategory.BACKGROUND, 240, Color(0xFFCCFBF1), Color(0xFF60A5FA), Color(0xFF0EA5E9), 2),
        ShopItem("bg_lavender", "Lavender Mist", "Dreamy lilac horizon", CosmeticCategory.BACKGROUND, 260, Color(0xFFF3E8FF), Color(0xFFC4B5FD), Color(0xFF7C3AED), 3),
        ShopItem("bg_sunset", "Amber Sunset", "Warm apricot twilight glow", CosmeticCategory.BACKGROUND, 320, Color(0xFFFFEDD5), Color(0xFFFDA4AF), Color(0xFFEA580C), 4),
        ShopItem("bg_midnight", "Starlit Velvet", "Calm deep navy night sky", CosmeticCategory.BACKGROUND, 380, Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF93C5FD), 5),
        ShopItem("bg_forest", "Emerald Canopy", "Quiet deep woodland tint", CosmeticCategory.BACKGROUND, 420, Color(0xFF064E3B), Color(0xFF10B981), Color(0xFF6EE7B7), 6),
        ShopItem("bg_neon", "Neon Horizon", "Retro-modern violet dusk", CosmeticCategory.BACKGROUND, 480, Color(0xFF1E1B4B), Color(0xFF701A75), Color(0xFF22D3EE), 7),
        ShopItem("bg_volcano", "Ember Forge", "Warm glowing obsidian air", CosmeticCategory.BACKGROUND, 540, Color(0xFF2B0E0E), Color(0xFF9A3412), Color(0xFFFBBF24), 8),
        ShopItem("bg_cosmic", "Deep Nebula", "Radiant galaxy stardust", CosmeticCategory.BACKGROUND, 680, Color(0xFF090D24), Color(0xFF3B0764), Color(0xFF38BDF8), 9),
    )

    val particleEffects: List<ShopItem> = listOf(
        ShopItem("part_sparkle", "Clean Sparkle", "Crisp enamel dot bursts", CosmeticCategory.PARTICLE_EFFECT, 0, Color(0xFF3B5BFF), Color(0xFFF5A623), Color(0xFFFFFFFF), 0, true),
        ShopItem("part_confetti", "Confetti Pop", "Festive multicolor squares", CosmeticCategory.PARTICLE_EFFECT, 180, Color(0xFFEF4444), Color(0xFF10B981), Color(0xFFF59E0B), 1),
        ShopItem("part_stars", "Star Shower", "Twinkling golden stars", CosmeticCategory.PARTICLE_EFFECT, 220, Color(0xFFF5A623), Color(0xFFFDE047), Color(0xFFFFFFFF), 2),
        ShopItem("part_bubbles", "Aqua Bubbles", "Soft buoyant glass rings", CosmeticCategory.PARTICLE_EFFECT, 250, Color(0xFF06B6D4), Color(0xFFBAE6FD), Color(0xFFFFFFFF), 3),
        ShopItem("part_petals", "Blossom Petals", "Drifting rose & ivory leaves", CosmeticCategory.PARTICLE_EFFECT, 290, Color(0xFFEC4899), Color(0xFFFBCFE8), Color(0xFFFFFFFF), 4),
        ShopItem("part_embers", "Fire Embers", "Warm rising molten sparks", CosmeticCategory.PARTICLE_EFFECT, 330, Color(0xFFF97316), Color(0xFFEF4444), Color(0xFFFDE047), 5),
        ShopItem("part_snow", "Frost Flakes", "Crisp crystalline ice shards", CosmeticCategory.PARTICLE_EFFECT, 360, Color(0xFF38BDF8), Color(0xFFE0F2FE), Color(0xFFFFFFFF), 6),
        ShopItem("part_diamonds", "Prism Shards", "Spinning jewel triangles", CosmeticCategory.PARTICLE_EFFECT, 420, Color(0xFF8B5CF6), Color(0xFF22D3EE), Color(0xFFF472B6), 7),
        ShopItem("part_sparks", "Electric Sparks", "High-energy lightning ticks", CosmeticCategory.PARTICLE_EFFECT, 480, Color(0xFF0EA5E9), Color(0xFFFACC15), Color(0xFFFFFFFF), 8),
        ShopItem("part_supernova", "Cosmic Dust", "Glowing orbital starlight", CosmeticCategory.PARTICLE_EFFECT, 620, Color(0xFF6366F1), Color(0xFFF5A623), Color(0xFFEC4899), 9),
    )

    val specialEffects: List<ShopItem> = listOf(
        ShopItem("fx_clean_glow", "Soft Shadow", "Refined tactile contact glow", CosmeticCategory.SPECIAL_FX, 0, Color(0xFF3B5BFF), Color(0xFF93C5FD), Color(0xFFFFFFFF), 0, true),
        ShopItem("fx_ripple", "Board Ripple", "Expanding wave ring on exit", CosmeticCategory.SPECIAL_FX, 220, Color(0xFF0EA5E9), Color(0xFF38BDF8), Color(0xFFE0F2FE), 1),
        ShopItem("fx_trail", "Speed Ribbon", "Smooth comet tail streak", CosmeticCategory.SPECIAL_FX, 260, Color(0xFF10B981), Color(0xFF6EE7B7), Color(0xFFFFFFFF), 2),
        ShopItem("fx_gold_halo", "Golden Halo", "Warm radiant exit aura", CosmeticCategory.SPECIAL_FX, 310, Color(0xFFF5A623), Color(0xFFFDE68A), Color(0xFFFFFFFF), 3),
        ShopItem("fx_neon_pulse", "Neon Pulse", "Electric cyan scanline trail", CosmeticCategory.SPECIAL_FX, 380, Color(0xFF06B6D4), Color(0xFFEC4899), Color(0xFF67E8F9), 4),
        ShopItem("fx_shimmer", "Silk Shimmer", "Subtle glossy sheen sweep", CosmeticCategory.SPECIAL_FX, 420, Color(0xFF8B5CF6), Color(0xFFC4B5FD), Color(0xFFFFFFFF), 5),
        ShopItem("fx_shockwave", "Sonic Ring", "Crisp double shockwave pulse", CosmeticCategory.SPECIAL_FX, 480, Color(0xFF2563EB), Color(0xFF22D3EE), Color(0xFFFDE047), 6),
        ShopItem("fx_prism", "Chroma Split", "Pastel rainbow echo trail", CosmeticCategory.SPECIAL_FX, 540, Color(0xFFEC4899), Color(0xFF10B981), Color(0xFFF5A623), 7),
        ShopItem("fx_flare", "Solar Flare", "Bright burst behind launch", CosmeticCategory.SPECIAL_FX, 600, Color(0xFFF97316), Color(0xFFFACC15), Color(0xFFFFFFFF), 8),
        ShopItem("fx_astral", "Astral Orbit", "Luminous cosmic energy wake", CosmeticCategory.SPECIAL_FX, 720, Color(0xFF6366F1), Color(0xFFF472B6), Color(0xFF22D3EE), 9),
    )

    val allItems: List<ShopItem> =
        arrowSkins + boardThemes + backgrounds + particleEffects + specialEffects

    fun itemsByCategory(category: CosmeticCategory): List<ShopItem> = when (category) {
        CosmeticCategory.ARROW_SKIN -> arrowSkins
        CosmeticCategory.BOARD_THEME -> boardThemes
        CosmeticCategory.BACKGROUND -> backgrounds
        CosmeticCategory.PARTICLE_EFFECT -> particleEffects
        CosmeticCategory.SPECIAL_FX -> specialEffects
    }

    fun byId(id: String): ShopItem? = allItems.firstOrNull { it.id == id }
    fun arrowSkinOrDefault(id: String): ShopItem = arrowSkins.firstOrNull { it.id == id } ?: arrowSkins.first()
    fun boardThemeOrDefault(id: String): ShopItem = boardThemes.firstOrNull { it.id == id } ?: boardThemes.first()
    fun backgroundOrDefault(id: String): ShopItem = backgrounds.firstOrNull { it.id == id } ?: backgrounds.first()
    fun particleOrDefault(id: String): ShopItem = particleEffects.firstOrNull { it.id == id } ?: particleEffects.first()
    fun fxOrDefault(id: String): ShopItem = specialEffects.firstOrNull { it.id == id } ?: specialEffects.first()
}
