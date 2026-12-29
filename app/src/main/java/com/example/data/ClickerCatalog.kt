package com.example.data

import kotlin.math.pow
import kotlin.math.roundToLong

enum class UpgradeType {
    TAP_POWER,
    AUTO_CLICKER,
}

enum class UpgradeFilter(val label: String) {
    ALL("All"),
    TAP_POWER("Tap Power"),
    AUTO_CLICKER("Auto-Clickers"),
}

data class ClickerUpgrade(
    val id: String,
    val name: String,
    val description: String,
    val type: UpgradeType,
    val baseCost: Double,
    val costGrowth: Double,
    val tapBonus: Double = 0.0,
    val autoPerSecBonus: Double = 0.0,
    val xpPerPurchase: Int = 20,
) {
    fun costForOwned(owned: Int): Long {
        return (baseCost * costGrowth.pow(owned)).roundToLong().coerceAtLeast(1L)
    }
}

object ClickerCatalog {
    // Carefully tuned so early upgrades unlock smoothly within seconds of tapping,
    // and auto-clickers scale steadily without exploding instantly.
    val upgrades: List<ClickerUpgrade> = listOf(
        ClickerUpgrade(
            id = "finger_grip",
            name = "2-Ply Finger Grip",
            description = "Extra plush tap grip for crisper flushes.",
            type = UpgradeType.TAP_POWER,
            baseCost = 10.0,
            costGrowth = 1.42,
            tapBonus = 1.0,
            xpPerPurchase = 15,
        ),
        ClickerUpgrade(
            id = "leaky_faucet",
            name = "Leaky Faucet",
            description = "Steadily drips clicks in the background.",
            type = UpgradeType.AUTO_CLICKER,
            baseCost = 15.0,
            costGrowth = 1.24,
            autoPerSecBonus = 0.5,
            xpPerPurchase = 18,
        ),
        ClickerUpgrade(
            id = "rubber_duck_crew",
            name = "Rubber Duck Crew",
            description = "Tiny squeaky ducks paddling the flush lever.",
            type = UpgradeType.AUTO_CLICKER,
            baseCost = 55.0,
            costGrowth = 1.25,
            autoPerSecBonus = 2.0,
            xpPerPurchase = 25,
        ),
        ClickerUpgrade(
            id = "golden_plunger",
            name = "Golden Plunger",
            description = "Heavy-duty suction power on every tap.",
            type = UpgradeType.TAP_POWER,
            baseCost = 110.0,
            costGrowth = 1.48,
            tapBonus = 5.0,
            xpPerPurchase = 35,
        ),
        ClickerUpgrade(
            id = "bidet_turbo",
            name = "Turbo Bidet Jet",
            description = "High-pressure aqua stream auto-clicking nonstop.",
            type = UpgradeType.AUTO_CLICKER,
            baseCost = 240.0,
            costGrowth = 1.26,
            autoPerSecBonus = 8.0,
            xpPerPurchase = 45,
        ),
        ClickerUpgrade(
            id = "bathroom_choir",
            name = "Acoustics Choir",
            description = "Tile reverb turns humming into pure clicks.",
            type = UpgradeType.AUTO_CLICKER,
            baseCost = 700.0,
            costGrowth = 1.27,
            autoPerSecBonus = 22.0,
            xpPerPurchase = 65,
        ),
        ClickerUpgrade(
            id = "royal_handle",
            name = "Diamond Lever",
            description = "Royal porcelain engineering boosts tap power.",
            type = UpgradeType.TAP_POWER,
            baseCost = 1200.0,
            costGrowth = 1.52,
            tapBonus = 25.0,
            xpPerPurchase = 80,
        ),
        ClickerUpgrade(
            id = "porcelain_bot",
            name = "Porcelain Bot",
            description = "Automated plumber droid flushing 24/7.",
            type = UpgradeType.AUTO_CLICKER,
            baseCost = 2200.0,
            costGrowth = 1.28,
            autoPerSecBonus = 65.0,
            xpPerPurchase = 100,
        ),
        ClickerUpgrade(
            id = "vortex_engine",
            name = "Royal Vortex Engine",
            description = "Hyper-swirl generator powering your toilet empire.",
            type = UpgradeType.AUTO_CLICKER,
            baseCost = 6500.0,
            costGrowth = 1.30,
            autoPerSecBonus = 180.0,
            xpPerPurchase = 150,
        ),
    )

    fun baseTapPower(ownedCounts: Map<String, Int>): Double {
        var total = 1.0
        for (item in upgrades) {
            if (item.tapBonus > 0.0) {
                total += item.tapBonus * (ownedCounts[item.id] ?: 0)
            }
        }
        return total
    }

    fun baseAutoPerSecond(ownedCounts: Map<String, Int>): Double {
        var total = 0.0
        for (item in upgrades) {
            if (item.autoPerSecBonus > 0.0) {
                total += item.autoPerSecBonus * (ownedCounts[item.id] ?: 0)
            }
        }
        return total
    }

    fun levelMultiplier(level: Int): Double {
        return 1.0 + ((level - 1).coerceAtLeast(0) * 0.10)
    }

    fun formatCompact(value: Double): String {
        val absVal = if (value < 0.0) 0.0 else value
        return when {
            absVal >= 1_000_000_000.0 -> String.format(java.util.Locale.US, "%.2fB", absVal / 1_000_000_000.0)
            absVal >= 1_000_000.0 -> String.format(java.util.Locale.US, "%.2fM", absVal / 1_000_000.0)
            absVal >= 10_000.0 -> String.format(java.util.Locale.US, "%.1fK", absVal / 1_000.0)
            else -> String.format(java.util.Locale.US, "%,d", absVal.toLong())
        }
    }

    fun formatRate(rate: Double): String {
        return when {
            rate >= 10_000.0 -> formatCompact(rate)
            rate >= 100.0 -> String.format(java.util.Locale.US, "%.0f", rate)
            else -> String.format(java.util.Locale.US, "%.1f", rate)
        }
    }

    // Slow XP Booster Clicker economy:
    // - Manual XP tap yields exactly +1 XP per click (very slow grind)
    // - First Auto-XP upgrade costs 2,000 Flushes (2k) for +1 Auto XP/sec
    // - Skipping +2 levels instantly costs 2,500,000 Flushes (2,500k)
    const val XP_BOOSTER_TAP_AMOUNT = 1
    const val AUTO_XP_BASE_COST = 2_000.0
    const val AUTO_XP_COST_GROWTH = 1.9
    const val LEVEL_SKIP_COST_FLUSHES = 2_500_000.0
    const val LEVEL_SKIP_COUNT = 2

    fun autoXpUpgradeCost(currentAutoXpLevel: Int): Long {
        val owned = currentAutoXpLevel.coerceAtLeast(0)
        return (AUTO_XP_BASE_COST * AUTO_XP_COST_GROWTH.pow(owned)).roundToLong().coerceAtLeast(2_000L)
    }
}
