package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.AnimationCategory
import com.example.model.AnimationEngineType
import com.example.model.ChargingAnimationPreset

object AnimationCatalog {

    private data class PaletteSeed(
        val name: String,
        val primary: Color,
        val secondary: Color,
        val tertiary: Color,
        val speed: Float,
        val rings: Int,
        val particles: Int,
        val tag: String = ""
    )

    val presets: List<ChargingAnimationPreset> by lazy {
        buildList {
            var counter = 1
            fun addGroup(
                prefix: String,
                category: AnimationCategory,
                engine: AnimationEngineType,
                seeds: List<PaletteSeed>
            ) {
                seeds.forEachIndexed { idx, seed ->
                    add(
                        ChargingAnimationPreset(
                            id = "${prefix}_${idx + 1}",
                            number = counter++,
                            name = seed.name,
                            category = category,
                            engineType = engine,
                            primaryColor = seed.primary,
                            secondaryColor = seed.secondary,
                            tertiaryColor = seed.tertiary,
                            speedMultiplier = seed.speed,
                            ringCount = seed.rings,
                            particleCount = seed.particles,
                            tag = seed.tag
                        )
                    )
                }
            }

            // 1. NEON (10)
            addGroup(
                "neon", AnimationCategory.NEON, AnimationEngineType.NEON_PULSE,
                listOf(
                    PaletteSeed("Cyan Volt", Color(0xFF00F0FF), Color(0xFFA3FF12), Color(0xFF0066FF), 1.0f, 3, 24, "Popular"),
                    PaletteSeed("Electric Magenta", Color(0xFFFF2E93), Color(0xFF00E5FF), Color(0xFF9D4EDD), 1.15f, 4, 28, "Hot"),
                    PaletteSeed("Hyper Lime", Color(0xFFB4FF00), Color(0xFF00FFA3), Color(0xFF14B8A6), 1.25f, 3, 22),
                    PaletteSeed("Ultraviolet Arc", Color(0xFF9B5DE5), Color(0xFFF15BB5), Color(0xFF00BBF9), 0.95f, 5, 30),
                    PaletteSeed("Laser Tangerine", Color(0xFFFF6D00), Color(0xFFFFEA00), Color(0xFFFF0054), 1.3f, 3, 26),
                    PaletteSeed("Synthwave Sunset", Color(0xFFFF4D6D), Color(0xFFFFB703), Color(0xFF7209B7), 1.05f, 4, 24),
                    PaletteSeed("Arctic Laser", Color(0xFF72EFDD), Color(0xFF4EA8DE), Color(0xFF5E60CE), 0.9f, 4, 20),
                    PaletteSeed("Acid Mint", Color(0xFF00FF87), Color(0xFF60EFFF), Color(0xFF0061FF), 1.2f, 3, 24),
                    PaletteSeed("Ruby Voltage", Color(0xFFFF003C), Color(0xFFFF758F), Color(0xFF00F5D4), 1.35f, 4, 28),
                    PaletteSeed("Prism Edge", Color(0xFF00F5D4), Color(0xFFFEE440), Color(0xFFF15BB5), 1.1f, 5, 32, "4K Glow")
                )
            )

            // 2. FIRE (10)
            addGroup(
                "fire", AnimationCategory.FIRE, AnimationEngineType.FIRE_VORTEX,
                listOf(
                    PaletteSeed("Solar Flare", Color(0xFFFF5400), Color(0xFFFFBD00), Color(0xFFFF0054), 1.15f, 3, 36, "Trending"),
                    PaletteSeed("Blue Plasma Flame", Color(0xFF00B4D8), Color(0xFF90E0EF), Color(0xFF7209B7), 1.25f, 4, 34),
                    PaletteSeed("Crimson Ember", Color(0xFFE63946), Color(0xFFFF9F1C), Color(0xFF9E0059), 0.95f, 3, 30),
                    PaletteSeed("Magma Core", Color(0xFFFF3B00), Color(0xFFFFD000), Color(0xFF6A040F), 1.1f, 4, 38),
                    PaletteSeed("Emerald Blaze", Color(0xFF10B981), Color(0xFFA3FF12), Color(0xFF047857), 1.2f, 3, 32),
                    PaletteSeed("Phoenix Wing", Color(0xFFFF6B35), Color(0xFFFFD166), Color(0xFFEF476F), 1.3f, 5, 40, "Dynamic"),
                    PaletteSeed("Violet Inferno", Color(0xFFC77DFF), Color(0xFFFF4D6D), Color(0xFF5A189A), 1.15f, 4, 34),
                    PaletteSeed("Gold Spark", Color(0xFFFFC300), Color(0xFFFFF3B0), Color(0xFFFF7B00), 1.0f, 3, 28),
                    PaletteSeed("Obsidian Torch", Color(0xFFFF4800), Color(0xFFFF9E00), Color(0xFF370617), 0.9f, 4, 30),
                    PaletteSeed("Supernova Heat", Color(0xFFFF006E), Color(0xFFFFBE0B), Color(0xFFFB5607), 1.4f, 5, 42)
                )
            )

            // 3. WATER (10)
            addGroup(
                "water", AnimationCategory.WATER, AnimationEngineType.WATER_WAVE,
                listOf(
                    PaletteSeed("Ocean Tide", Color(0xFF0096C7), Color(0xFF48CAE4), Color(0xFFCAF0F8), 1.0f, 3, 24, "Smooth"),
                    PaletteSeed("Aqua Surge", Color(0xFF00F5D4), Color(0xFF00BBF9), Color(0xFF4CC9F0), 1.2f, 3, 28),
                    PaletteSeed("Deep Lagoon", Color(0xFF023E8A), Color(0xFF00B4D8), Color(0xFF90E0EF), 0.85f, 4, 22),
                    PaletteSeed("Coral Reef Wave", Color(0xFF06D6A0), Color(0xFF118AB2), Color(0xFFEF476F), 1.1f, 3, 26),
                    PaletteSeed("Glacier Melt", Color(0xFFADE8F4), Color(0xFF48CAE4), Color(0xFF0077B6), 0.95f, 4, 20),
                    PaletteSeed("Bioluminescent", Color(0xFF00F0FF), Color(0xFF3A86FF), Color(0xFFA3FF12), 1.25f, 4, 32, "Glow"),
                    PaletteSeed("Monsoon Ripple", Color(0xFF4EA8DE), Color(0xFF5E60CE), Color(0xFF80FFDB), 1.05f, 3, 24),
                    PaletteSeed("Tropical Mist", Color(0xFF2EC4B6), Color(0xFFCBF3F0), Color(0xFF011627), 0.9f, 3, 22),
                    PaletteSeed("Liquid Mercury", Color(0xFFD8E2DC), Color(0xFF9D8189), Color(0xFF00E5FF), 1.15f, 4, 26),
                    PaletteSeed("Hydro Vortex", Color(0xFF0077B6), Color(0xFF00F5D4), Color(0xFF90E0EF), 1.35f, 5, 30)
                )
            )

            // 4. GALAXY (10)
            addGroup(
                "galaxy", AnimationCategory.GALAXY, AnimationEngineType.GALAXY_ORBIT,
                listOf(
                    PaletteSeed("Andromeda Spiral", Color(0xFF8B5CF6), Color(0xFF00F0FF), Color(0xFFF472B6), 1.0f, 4, 42, "Popular"),
                    PaletteSeed("Nebula Bloom", Color(0xFFFF007F), Color(0xFF7209B7), Color(0xFF4CC9F0), 1.15f, 5, 48),
                    PaletteSeed("Pulsar Core", Color(0xFF00E5FF), Color(0xFFFFFFFF), Color(0xFF3A0CA3), 1.35f, 4, 38),
                    PaletteSeed("Saturn Rings", Color(0xFFFFB703), Color(0xFFFB8500), Color(0xFF8ECAE6), 0.9f, 6, 36),
                    PaletteSeed("Cosmic Dust", Color(0xFFC77DFF), Color(0xFFE0AAFF), Color(0xFF240046), 0.85f, 4, 44),
                    PaletteSeed("Black Hole Halo", Color(0xFFFF6D00), Color(0xFFFF0054), Color(0xFF4361EE), 1.2f, 5, 40, "3D Orbit"),
                    PaletteSeed("Starlight Drift", Color(0xFF90E0EF), Color(0xFFFDE68A), Color(0xFF818CF8), 0.95f, 4, 50),
                    PaletteSeed("Orion Belt", Color(0xFF38BDF8), Color(0xFFA78BFA), Color(0xFF34D399), 1.1f, 5, 40),
                    PaletteSeed("Quasar Beam", Color(0xFF00FF87), Color(0xFF60EFFF), Color(0xFFC084FC), 1.3f, 4, 46),
                    PaletteSeed("Supercluster", Color(0xFFF43F5E), Color(0xFF8B5CF6), Color(0xFF06B6D4), 1.25f, 6, 52)
                )
            )

            // 5. IPHONE STYLE (10)
            addGroup(
                "iphone", AnimationCategory.IPHONE, AnimationEngineType.IPHONE_MAGSAFE,
                listOf(
                    PaletteSeed("MagSafe Classic", Color(0xFF30D158), Color(0xFF00F5A0), Color(0xFFFFFFFF), 1.0f, 3, 18, "iOS Style"),
                    PaletteSeed("MagSafe Titanium", Color(0xFFE5E7EB), Color(0xFF60A5FA), Color(0xFF38BDF8), 0.95f, 3, 16),
                    PaletteSeed("Pro Max Cyan", Color(0xFF0A84FF), Color(0xFF64D2FF), Color(0xFF30D158), 1.1f, 4, 20),
                    PaletteSeed("Dynamic Emerald", Color(0xFF34C759), Color(0xFFA3FF12), Color(0xFF00C7BE), 1.05f, 3, 22),
                    PaletteSeed("Midnight Gold", Color(0xFFFFD60A), Color(0xFFFF9F0A), Color(0xFFFFFFFF), 0.9f, 3, 16),
                    PaletteSeed("Deep Purple Pro", Color(0xFFBF5AF2), Color(0xFF5E5CE6), Color(0xFFFF375F), 1.15f, 4, 20, "Clean"),
                    PaletteSeed("Ceramic Coral", Color(0xFFFF375F), Color(0xFFFF6482), Color(0xFFFF9F0A), 1.0f, 3, 18),
                    PaletteSeed("StandBy Red", Color(0xFFFF453A), Color(0xFFFF6961), Color(0xFFFF9F0A), 0.85f, 3, 14),
                    PaletteSeed("Sierra Blue", Color(0xFF5AC8FA), Color(0xFF007AFF), Color(0xFFAF52DE), 1.1f, 4, 18),
                    PaletteSeed("Ultra Mint", Color(0xFF00F5D4), Color(0xFF30D158), Color(0xFF64D2FF), 1.2f, 4, 22)
                )
            )

            // 6. HEART (10)
            addGroup(
                "heart", AnimationCategory.HEART, AnimationEngineType.HEART_BEAT,
                listOf(
                    PaletteSeed("Neon Heartbeat", Color(0xFFFF2A85), Color(0xFFFF85A1), Color(0xFF00F0FF), 1.0f, 3, 24, "Popular"),
                    PaletteSeed("Velvet Rose", Color(0xFFE11D48), Color(0xFFFB7185), Color(0xFFFDA4AF), 0.9f, 4, 22),
                    PaletteSeed("Love Pulse", Color(0xFFFF006E), Color(0xFF8338EC), Color(0xFFFFBE0B), 1.15f, 3, 28),
                    PaletteSeed("Candy Pop", Color(0xFFFF4D6D), Color(0xFFFFC8DD), Color(0xFFA2D2FF), 1.1f, 3, 26),
                    PaletteSeed("Cyber Heart", Color(0xFFFF007F), Color(0xFF00F5D4), Color(0xFF7209B7), 1.25f, 4, 30),
                    PaletteSeed("Golden Affection", Color(0xFFFF6B6B), Color(0xFFFFD166), Color(0xFFF4A261), 0.95f, 3, 22),
                    PaletteSeed("Cherry Blossom", Color(0xFFFF70A6), Color(0xFFFF9770), Color(0xFFFFD670), 1.0f, 4, 28),
                    PaletteSeed("Crimson Tempo", Color(0xFFD90429), Color(0xFFEF233C), Color(0xFFFF8FA3), 1.3f, 3, 24),
                    PaletteSeed("Lavender Crush", Color(0xFFC084FC), Color(0xFFF472B6), Color(0xFF38BDF8), 0.95f, 4, 26),
                    PaletteSeed("Infinite Spark", Color(0xFFFF1E56), Color(0xFFFFAC41), Color(0xFFFFFFFF), 1.2f, 5, 32)
                )
            )

            // 7. BATTERY RING (10)
            addGroup(
                "ring", AnimationCategory.RING, AnimationEngineType.BATTERY_RING,
                listOf(
                    PaletteSeed("Turbine Ring", Color(0xFF00F0FF), Color(0xFFA3FF12), Color(0xFF38BDF8), 1.05f, 4, 18, "Precision"),
                    PaletteSeed("Dual Gyro", Color(0xFFFFB703), Color(0xFFFB8500), Color(0xFF00F5D4), 1.2f, 5, 20),
                    PaletteSeed("Volt Halo", Color(0xFFA3FF12), Color(0xFF00FF87), Color(0xFF00E5FF), 1.15f, 4, 22),
                    PaletteSeed("Chrono Dial", Color(0xFF60A5FA), Color(0xFFA78BFA), Color(0xFFF472B6), 0.9f, 5, 16),
                    PaletteSeed("Reactor Core", Color(0xFF00E5FF), Color(0xFFFF3D7F), Color(0xFFFFEA00), 1.35f, 6, 24, "Turbo"),
                    PaletteSeed("Emerald Gauge", Color(0xFF10B981), Color(0xFF34D399), Color(0xFF6EE7B7), 1.0f, 3, 14),
                    PaletteSeed("Crimson Tach", Color(0xFFF43F5E), Color(0xFFFB923C), Color(0xFFFACC15), 1.25f, 4, 20),
                    PaletteSeed("Cobalt Orbit", Color(0xFF3B82F6), Color(0xFF06B6D4), Color(0xFFE0F2FE), 0.95f, 4, 18),
                    PaletteSeed("Apex Ring", Color(0xFFC084FC), Color(0xFF22D3EE), Color(0xFFA3FF12), 1.15f, 5, 22),
                    PaletteSeed("Titanium HUD", Color(0xFFCBD5E1), Color(0xFF38BDF8), Color(0xFF0EA5E9), 1.0f, 4, 16)
                )
            )

            // 8. CYBER (10)
            addGroup(
                "cyber", AnimationCategory.CYBER, AnimationEngineType.CYBER_MATRIX,
                listOf(
                    PaletteSeed("Matrix Grid", Color(0xFF00FF66), Color(0xFFA3FF12), Color(0xFF00B4D8), 1.15f, 4, 34, "Cyber"),
                    PaletteSeed("Night City 2099", Color(0xFFFF0055), Color(0xFF00F0FF), Color(0xFFFEE440), 1.25f, 4, 36),
                    PaletteSeed("Glitch Protocol", Color(0xFF00F5D4), Color(0xFFFF007F), Color(0xFF8338EC), 1.4f, 5, 38),
                    PaletteSeed("Terminal Cyan", Color(0xFF22D3EE), Color(0xFF0EA5E9), Color(0xFF38BDF8), 1.0f, 3, 28),
                    PaletteSeed("Overclock Amber", Color(0xFFFF9E00), Color(0xFFFFEA00), Color(0xFFFF0054), 1.3f, 4, 32),
                    PaletteSeed("Neural Net", Color(0xFF818CF8), Color(0xFF34D399), Color(0xFF22D3EE), 1.1f, 5, 36),
                    PaletteSeed("Byte Stream", Color(0xFF10B981), Color(0xFF6EE7B7), Color(0xFF3B82F6), 1.2f, 3, 30),
                    PaletteSeed("Mecha Frame", Color(0xFFF43F5E), Color(0xFFE11D48), Color(0xFF00F0FF), 1.05f, 4, 32),
                    PaletteSeed("Holo Deck", Color(0xFF38BDF8), Color(0xFFC084FC), Color(0xFFF472B6), 0.95f, 4, 34),
                    PaletteSeed("Quantum Gate", Color(0xFFA3FF12), Color(0xFF00F0FF), Color(0xFFFF006E), 1.35f, 5, 40)
                )
            )

            // 9. AURORA (10)
            addGroup(
                "aurora", AnimationCategory.AURORA, AnimationEngineType.AURORA_RIBBON,
                listOf(
                    PaletteSeed("Nordic Lights", Color(0xFF00FF87), Color(0xFF00E5FF), Color(0xFF7209B7), 0.9f, 4, 24, "Serene"),
                    PaletteSeed("Polar Emerald", Color(0xFF10B981), Color(0xFF34D399), Color(0xFF06B6D4), 0.85f, 3, 22),
                    PaletteSeed("Borealis Violet", Color(0xFFA855F7), Color(0xFFEC4899), Color(0xFF38BDF8), 1.0f, 4, 26),
                    PaletteSeed("Solstice Silk", Color(0xFF2DD4BF), Color(0xFFA3E635), Color(0xFF38BDF8), 0.95f, 4, 24),
                    PaletteSeed("Dawn Mirage", Color(0xFFFB7185), Color(0xFFFBBF24), Color(0xFF818CF8), 1.05f, 3, 22),
                    PaletteSeed("Ice Prism", Color(0xFF67E8F9), Color(0xFFA5B4FC), Color(0xFFF0ABFC), 0.9f, 5, 28),
                    PaletteSeed("Twilight Wave", Color(0xFF6366F1), Color(0xFF06B6D4), Color(0xFF10B981), 1.1f, 4, 26),
                    PaletteSeed("Celestial Veil", Color(0xFFF472B6), Color(0xFFC084FC), Color(0xFF22D3EE), 0.88f, 4, 24),
                    PaletteSeed("Jade Horizon", Color(0xFF059669), Color(0xFF00F5D4), Color(0xFF90E0EF), 1.0f, 3, 20),
                    PaletteSeed("Prism Drift", Color(0xFF00F0FF), Color(0xFFA3FF12), Color(0xFFFF3D7F), 1.15f, 5, 30)
                )
            )

            // 10. MINIMAL (10)
            addGroup(
                "minimal", AnimationCategory.MINIMAL, AnimationEngineType.MINIMAL_ARC,
                listOf(
                    PaletteSeed("Pure White Arc", Color(0xFFF8FAFC), Color(0xFF94A3B8), Color(0xFF38BDF8), 0.85f, 2, 10, "Battery Saver"),
                    PaletteSeed("Mono Cyan Line", Color(0xFF00F0FF), Color(0xFF0284C7), Color(0xFF0F172A), 0.9f, 2, 10),
                    PaletteSeed("Volt Needle", Color(0xFFA3FF12), Color(0xFF65A30D), Color(0xFF1E293B), 0.95f, 2, 12),
                    PaletteSeed("Zen Coral", Color(0xFFFF5C8A), Color(0xFFFB7185), Color(0xFF334155), 0.8f, 2, 8),
                    PaletteSeed("Slate Precision", Color(0xFFE2E8F0), Color(0xFF64748B), Color(0xFF38BDF8), 0.85f, 3, 10),
                    PaletteSeed("Warm Amber Arc", Color(0xFFFBBF24), Color(0xFFF59E0B), Color(0xFF1E293B), 0.9f, 2, 10),
                    PaletteSeed("Mint Whisper", Color(0xFF34D399), Color(0xFF10B981), Color(0xFF0F172A), 0.85f, 2, 10),
                    PaletteSeed("Lavender Thread", Color(0xFFC084FC), Color(0xFF818CF8), Color(0xFF1E293B), 0.88f, 2, 10),
                    PaletteSeed("Carbon Gauge", Color(0xFF38BDF8), Color(0xFF94A3B8), Color(0xFFF8FAFC), 1.0f, 3, 12),
                    PaletteSeed("Stealth OLED", Color(0xFF4ADE80), Color(0xFF22C55E), Color(0xFF052E16), 0.75f, 2, 6, "OLED")
                )
            )
        }
    }

    fun findById(id: String): ChargingAnimationPreset =
        presets.firstOrNull { it.id == id } ?: presets.first()
}
