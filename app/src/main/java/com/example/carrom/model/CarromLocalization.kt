package com.example.carrom.model

/**
 * Instant Offline Bilingual Helper (English / বাংলা) controlled by CareerProfile.languageCode.
 */
object CarromStrings {
    fun tr(isBn: Boolean, en: String, bn: String): String = if (isBn) bn else en

    fun navHome(isBn: Boolean) = tr(isBn, "Home", "হোম")
    fun navCups(isBn: Boolean) = tr(isBn, "Cups", "টুর্নামেন্ট")
    fun navVault(isBn: Boolean) = tr(isBn, "Vault", "ভল্ট")
    fun navProfile(isBn: Boolean) = tr(isBn, "Profile", "প্রোফাইল")

    fun secProfile(isBn: Boolean) = tr(isBn, "PLAYER PROFILE", "প্লেয়ার প্রোফাইল")
    fun secWallet(isBn: Boolean) = tr(isBn, "COINS & DIAMONDS", "কয়েন ও ডায়মন্ড")
    fun secQuickPlay(isBn: Boolean) = tr(isBn, "QUICK PLAY", "কুইক প্লে")
    fun secGameModes(isBn: Boolean) = tr(isBn, "GAME MODES (12)", "গেম মোডসমূহ (১২)")
    fun secMultiplayer(isBn: Boolean) = tr(isBn, "OFFLINE MULTIPLAYER", "অফলাইন মাল্টিপ্লেয়ার")
    fun secTournament(isBn: Boolean) = tr(isBn, "TOURNAMENT MODES", "টুর্নামেন্ট মোড")
    fun secPractice(isBn: Boolean) = tr(isBn, "PRACTICE MODES", "প্র্যাকটিস মোড")
    fun secCustomization(isBn: Boolean) = tr(isBn, "CUSTOMIZATION VAULT", "কাস্টমাইজেশন ভল্ট")
    fun secShop(isBn: Boolean) = tr(isBn, "COIN & DIAMOND SHOP", "কয়েন ও ডায়মন্ড শপ")
    fun secStatistics(isBn: Boolean) = tr(isBn, "STATISTICS & LEADERBOARD", "পরিসংখ্যান ও লিডারবোর্ড")
    fun secAchievements(isBn: Boolean) = tr(isBn, "ACHIEVEMENTS", "অর্জনসমূহ")
    fun secSettings(isBn: Boolean) = tr(isBn, "SETTINGS & GUIDE", "সেটিংস ও গাইড")
}
