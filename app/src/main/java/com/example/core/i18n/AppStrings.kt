package com.example.core.i18n

import androidx.compose.runtime.staticCompositionLocalOf

data class LocalizedCopy(
    val languageCode: String,
    val appName: String,
    val tagline: String,
    val navHome: String,
    val navGames: String,
    val navStudio: String,
    val navAwards: String,
    val navProfile: String,
    val welcomeBack: String,
    val searchHint: String,
    val featuredGames: String,
    val continuePlaying: String,
    val allGames: String,
    val comingSoon: String,
    val favorites: String,
    val quickStudio: String,
    val settingsTitle: String,
    val playNow: String,
    val rules: String,
    val offlineReady: String,
    val virtualRoom: String,
    val tournaments: String,
    val dailyChallenge: String
)

object AppLocalization {
    val english = LocalizedCopy(
        languageCode = "en",
        appName = "Prachurjo Games",
        tagline = "Play Beyond Imagination.",
        navHome = "Home",
        navGames = "Games",
        navStudio = "Studio",
        navAwards = "Awards",
        navProfile = "Profile",
        welcomeBack = "Welcome back",
        searchHint = "Search Carrom, Chess, 16 Guti…",
        featuredGames = "Featured Games",
        continuePlaying = "Continue Playing",
        allGames = "Playable in v1.0",
        comingSoon = "Coming Soon",
        favorites = "Favorites",
        quickStudio = "Open Studio",
        settingsTitle = "Settings & Control Center",
        playNow = "Play",
        rules = "Rules",
        offlineReady = "100% Offline",
        virtualRoom = "Virtual Room",
        tournaments = "Tournaments",
        dailyChallenge = "Daily Challenge"
    )

    val bangla = LocalizedCopy(
        languageCode = "bn",
        appName = "প্রাচুর্য গেমস",
        tagline = "কল্পনার বাইরেও খেলুন।",
        navHome = "হোম",
        navGames = "গেমস",
        navStudio = "স্টুডিও",
        navAwards = "অ্যাওয়ার্ডস",
        navProfile = "প্রোফাইল",
        welcomeBack = "স্বাগতম",
        searchHint = "ক্যারম, দাবা, ১৬ গুটি খুঁজুন…",
        featuredGames = "সেরা গেমস",
        continuePlaying = "খেলা চালিয়ে যান",
        allGames = "সংস্করণ ১.০ এ খেলার যোগ্য",
        comingSoon = "শীঘ্রই আসছে",
        favorites = "পছন্দের গেমস",
        quickStudio = "স্টুডিও খুলুন",
        settingsTitle = "সেটিংস ও কন্ট্রোল সেন্টার",
        playNow = "খেলুন",
        rules = "নিয়মাবলী",
        offlineReady = "সম্পূর্ণ অফলাইন",
        virtualRoom = "ভার্চুয়াল রুম",
        tournaments = "টুর্নামেন্ট",
        dailyChallenge = "ডেইলি চ্যালেঞ্জ"
    )

    fun forCode(code: String): LocalizedCopy = if (code == "bn") bangla else english
}

val LocalAppStrings = staticCompositionLocalOf { AppLocalization.english }
