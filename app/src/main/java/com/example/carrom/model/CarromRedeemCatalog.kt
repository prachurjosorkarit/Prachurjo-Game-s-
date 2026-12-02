package com.example.carrom.model

enum class RedeemCategory(val label: String) {
    UNLIMITED("Unlimited Coins"),
    MEGA_COINS("Mega Coins"),
    GEAR_PACKS("Free Gear"),
    BONUS_SERIES("100+ Code Vault"),
}

data class RedeemCodeSpec(
    val code: String,
    val title: String,
    val description: String,
    val category: RedeemCategory,
    val coinsReward: Int = 0,
    val xpReward: Int = 0,
    val grantsUnlimitedCoins: Boolean = false,
    val unlockBoardId: String? = null,
    val unlockStrikerId: String? = null,
    val unlockPuckSetId: String? = null,
    val unlockTrailId: String? = null,
    val unlockAllVault: Boolean = false,
)

/**
 * 125+ 100% Offline Redeem Codes for Carrom Pro:
 * - 12 Unlimited Coins & VIP All-Access Codes
 * - 20 Mega Coin & XP Jackpot Codes
 * - 18 Free Luxury Gear Unlock Codes
 * - 75 Numbered Club Bonus Series Codes (CARROM001..CARROM040, GOLDPRO01..GOLDPRO35)
 */
object CarromRedeemCatalog {

    val allCodes: List<RedeemCodeSpec> = buildList {
        // 1. Unlimited Coins & All-Access VIP Codes (12)
        add(RedeemCodeSpec("UNLIMITEDCOINS", "Unlimited Coins VIP", "Activates Infinite Coins (∞) + 999,999 Bonus!", RedeemCategory.UNLIMITED, coinsReward = 999_999, xpReward = 500, grantsUnlimitedCoins = true))
        add(RedeemCodeSpec("INFINITEGOLD", "Infinite Gold Vault", "Activates Unlimited Coins (∞) forever offline!", RedeemCategory.UNLIMITED, coinsReward = 999_999, xpReward = 400, grantsUnlimitedCoins = true))
        add(RedeemCodeSpec("CARROMINF999", "Carrom Infinity 999", "Unlimited Coins (∞) + Sovereign 24K Board!", RedeemCategory.UNLIMITED, coinsReward = 999_999, grantsUnlimitedCoins = true, unlockBoardId = "sovereign_diamond"))
        add(RedeemCodeSpec("MAXCOINS2026", "Max Coins 2026", "Unlimited Coins (∞) + Rainbow Prism Trail!", RedeemCategory.UNLIMITED, coinsReward = 999_999, grantsUnlimitedCoins = true, unlockTrailId = "rainbow_prism"))
        add(RedeemCodeSpec("VIPUNLIMITED", "VIP Club Unlimited", "Unlimited Coins (∞) + Infinity Crown Striker!", RedeemCategory.UNLIMITED, coinsReward = 999_999, grantsUnlimitedCoins = true, unlockStrikerId = "infinity_crown"))
        add(RedeemCodeSpec("UNLOCKALLVIP", "Ultimate All-Vault Key", "Unlimited Coins (∞) + Unlocks ALL 82 Vault Items!", RedeemCategory.UNLIMITED, coinsReward = 999_999, xpReward = 2500, grantsUnlimitedCoins = true, unlockAllVault = true))
        add(RedeemCodeSpec("GODMODECOINS", "Grandmaster God Mode", "Unlimited Coins (∞) + 1,000 Rank XP!", RedeemCategory.UNLIMITED, coinsReward = 999_999, xpReward = 1000, grantsUnlimitedCoins = true))
        add(RedeemCodeSpec("ENDLESSGOLD", "Endless Gold Pass", "Activates Unlimited Coins (∞) offline!", RedeemCategory.UNLIMITED, coinsReward = 999_999, grantsUnlimitedCoins = true))
        add(RedeemCodeSpec("RICHCLUB999", "Rich Club 999", "Unlimited Coins (∞) + 24K Sovereign Pucks!", RedeemCategory.UNLIMITED, coinsReward = 999_999, grantsUnlimitedCoins = true, unlockPuckSetId = "sovereign_gold"))
        add(RedeemCodeSpec("OMEGACOIN", "Omega Coin Key", "Activates Unlimited Coins (∞) + Cosmic Nebula Board!", RedeemCategory.UNLIMITED, coinsReward = 999_999, grantsUnlimitedCoins = true, unlockBoardId = "cosmic_nebula"))
        add(RedeemCodeSpec("PROINFINITY", "Pro Infinity Key", "Activates Unlimited Coins (∞) + Quantum Star Striker!", RedeemCategory.UNLIMITED, coinsReward = 999_999, grantsUnlimitedCoins = true, unlockStrikerId = "quantum_star"))
        add(RedeemCodeSpec("CARROMKINGINF", "Carrom King Infinity", "Activates Unlimited Coins (∞) + All Vault Unlocks!", RedeemCategory.UNLIMITED, coinsReward = 999_999, xpReward = 1500, grantsUnlimitedCoins = true, unlockAllVault = true))

        // 2. Mega Coin & XP Packs (20)
        val megaPacks = listOf(
            Triple("CARROM10K", "10,000 Coin Chest", 10_000),
            Triple("CARROM25K", "25,000 Pro Chest", 25_000),
            Triple("CARROM50K", "50,000 Club Vault", 50_000),
            Triple("CARROM100K", "100,000 Royal Vault", 100_000),
            Triple("MEGA250K", "250,000 Mega Jackpot", 250_000),
            Triple("GOLD500K", "500,000 Gold Bullion", 500_000),
            Triple("MILLION1M", "1,000,000 Coin Jackpot", 1_000_000),
            Triple("ROYAL777", "Lucky 777 Royal Drop", 77_777),
            Triple("QUEENBONUS", "Red Queen Jackpot", 35_000),
            Triple("STRIKERPRO", "Striker Pro Bonus", 20_000),
            Triple("BREAKSHOT", "Power Break Pack", 15_000),
            Triple("BANKSHOTPRO", "Cushion Bank Bonus", 18_000),
            Triple("DOUBLEPOCKET", "Double Pocket Chest", 22_000),
            Triple("CLUBCHAMP", "Club Champion Prize", 40_000),
            Triple("GRANDMASTER", "Grandmaster Tribute", 150_000),
            Triple("FREESTYLE99", "Freestyle Scorer Pack", 30_000),
            Triple("DISCPOOLPRO", "Disc Pool Rush Pack", 28_000),
            Triple("BLITZ90SEC", "Time Attack Blitz Drop", 32_000),
            Triple("SURVIVALKING", "Survival Streak Prize", 45_000),
            Triple("TRICKSHOT10", "Trick-Shot Master Drop", 60_000),
        )
        for ((code, title, amt) in megaPacks) {
            add(RedeemCodeSpec(code, title, "Instant +$amt Offline Coins & +150 XP", RedeemCategory.MEGA_COINS, coinsReward = amt, xpReward = 150))
        }

        // 3. Free Luxury Gear Unlock Codes (18)
        add(RedeemCodeSpec("BOARDROSE", "Royal Mahogany Board", "Unlocks Royal Mahogany + 5,000 Coins", RedeemCategory.GEAR_PACKS, coinsReward = 5000, unlockBoardId = "royal_mahogany"))
        add(RedeemCodeSpec("BOARDEMERALD", "Emerald Club Board", "Unlocks Emerald Club + 5,000 Coins", RedeemCategory.GEAR_PACKS, coinsReward = 5000, unlockBoardId = "emerald_club"))
        add(RedeemCodeSpec("BOARDCYBER", "Obsidian Cyber Board", "Unlocks Obsidian Cyber + 5,000 Coins", RedeemCategory.GEAR_PACKS, coinsReward = 5000, unlockBoardId = "obsidian_neon"))
        add(RedeemCodeSpec("BOARDSAKURA", "Sakura Blossom Board", "Unlocks Sakura Blossom + 5,000 Coins", RedeemCategory.GEAR_PACKS, coinsReward = 5000, unlockBoardId = "sakura_silk"))
        add(RedeemCodeSpec("BOARDARCTIC", "Arctic Crystal Board", "Unlocks Arctic Crystal + 5,000 Coins", RedeemCategory.GEAR_PACKS, coinsReward = 5000, unlockBoardId = "arctic_crystal"))
        add(RedeemCodeSpec("BOARDMARBLE", "Pharaoh Marble Board", "Unlocks Pharaoh Marble + 8,000 Coins", RedeemCategory.GEAR_PACKS, coinsReward = 8000, unlockBoardId = "pharaoh_marble"))
        add(RedeemCodeSpec("BOARDLAVA", "Volcanic Forge Board", "Unlocks Volcanic Forge + 8,000 Coins", RedeemCategory.GEAR_PACKS, coinsReward = 8000, unlockBoardId = "lava_obsidian"))
        add(RedeemCodeSpec("BOARDTOKYO", "Tokyo Synthwave Board", "Unlocks Tokyo Synthwave + 10,000 Coins", RedeemCategory.GEAR_PACKS, coinsReward = 10000, unlockBoardId = "tokyo_synth"))
        add(RedeemCodeSpec("STRIKERDRAGON", "Golden Dragon Striker", "Unlocks Golden Dragon + 5,000 Coins", RedeemCategory.GEAR_PACKS, coinsReward = 5000, unlockStrikerId = "golden_dragon"))
        add(RedeemCodeSpec("STRIKERPHOENIX", "Phoenix Ember Striker", "Unlocks Phoenix Ember + 5,000 Coins", RedeemCategory.GEAR_PACKS, coinsReward = 5000, unlockStrikerId = "phoenix_ember"))
        add(RedeemCodeSpec("STRIKERCROWN", "Royal Crown Striker", "Unlocks Royal Crown + 8,000 Coins", RedeemCategory.GEAR_PACKS, coinsReward = 8000, unlockStrikerId = "royal_crown"))
        add(RedeemCodeSpec("STRIKERPRISM", "Grandmaster Prism", "Unlocks Grandmaster Prism + 10,000 Coins", RedeemCategory.GEAR_PACKS, coinsReward = 10000, unlockStrikerId = "grandmaster_diamond"))
        add(RedeemCodeSpec("STRIKEREMPEROR", "Dragon Emperor", "Unlocks Dragon Emperor + 12,000 Coins", RedeemCategory.GEAR_PACKS, coinsReward = 12000, unlockStrikerId = "dragon_emperor"))
        add(RedeemCodeSpec("PUCKRUBY", "Gold & Ruby Pucks", "Unlocks Gold & Ruby Set + 5,000 Coins", RedeemCategory.GEAR_PACKS, coinsReward = 5000, unlockPuckSetId = "gold_ruby"))
        add(RedeemCodeSpec("PUCKGALAXY", "Midnight Galaxy Pucks", "Unlocks Midnight Galaxy Set + 8,000 Coins", RedeemCategory.GEAR_PACKS, coinsReward = 8000, unlockPuckSetId = "midnight_galaxy"))
        add(RedeemCodeSpec("PUCKINFINITY", "Infinity Prism Pucks", "Unlocks Infinity Prism Set + 10,000 Coins", RedeemCategory.GEAR_PACKS, coinsReward = 10000, unlockPuckSetId = "infinity_prism"))
        add(RedeemCodeSpec("TRAILFLAME", "Ruby Flame Trail FX", "Unlocks Ruby Flame Trail + 5,000 Coins", RedeemCategory.GEAR_PACKS, coinsReward = 5000, unlockTrailId = "ruby_flame"))
        add(RedeemCodeSpec("TRAILLIGHTNING", "Royal Lightning FX", "Unlocks Royal Lightning Trail + 8,000 Coins", RedeemCategory.GEAR_PACKS, coinsReward = 8000, unlockTrailId = "royal_lightning"))

        // 4. Numbered 100+ Club Bonus Series Codes (75 codes -> Total 125 unique codes!)
        for (i in 1..40) {
            val num = i.toString().padStart(3, '0')
            val reward = 5_000 + (i * 1_000)
            add(
                RedeemCodeSpec(
                    code = "CARROM$num",
                    title = "Club Pass #$num",
                    description = "Instant +$reward Coins & +50 XP",
                    category = RedeemCategory.BONUS_SERIES,
                    coinsReward = reward,
                    xpReward = 50,
                )
            )
        }
        for (i in 1..35) {
            val num = i.toString().padStart(2, '0')
            val reward = 10_000 + (i * 2_500)
            add(
                RedeemCodeSpec(
                    code = "GOLDPRO$num",
                    title = "Gold Pro Drop #$num",
                    description = "Instant +$reward Coins & +100 XP",
                    category = RedeemCategory.BONUS_SERIES,
                    coinsReward = reward,
                    xpReward = 100,
                )
            )
        }
    }

    private val byCodeMap: Map<String, RedeemCodeSpec> = allCodes.associateBy { it.code.uppercase() }

    fun find(rawInput: String): RedeemCodeSpec? {
        val cleaned = rawInput.trim().uppercase().replace(" ", "").replace("-", "")
        return byCodeMap[cleaned]
    }
}
