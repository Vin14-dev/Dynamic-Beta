package com.dynamicbeta.app.features.music

object MusicAppFilter {

    private val DEFAULT_BLOCKED_PACKAGES = setOf(
        "com.zhiliaoapp.musically",
        "com.zhiliaoapp.musically.go",
        "com.ss.android.ugc.trill",
        "com.ss.android.ugc.trill.go",
        "com.ss.android.ugc.aweme",
        "com.google.android.youtube",
        "com.google.android.youtube.tv",
        "com.google.android.youtube.tvkids",
        "com.google.android.apps.youtube.kids",
        "com.google.android.youtube.apimobile",
        "app.revanced.android.youtube",
        "app.rvx.android.youtube",
        "com.vanced.android.youtube",
        "com.instagram.android",
        "com.instagram.lite",
        "com.facebook.katana",
        "com.facebook.lite",
        "com.facebook.orca",
        "com.twitter.android",
        "com.snapchat.android",
        "com.kwai.bulldog",
        "com.kwai.video",
        "video.like",
        "com.whatsapp",
        "com.whatsapp.w4b",
        "org.telegram.messenger",
        "org.thunderdog.challegram",
        "com.android.chrome",
        "org.mozilla.firefox",
        "com.sec.android.app.sbrowser",
        "com.opera.browser",
        "com.opera.mini.native",
        "com.brave.browser",
        "net.quetta.browser",
        "com.microsoft.emmx",
        "com.ucmobile.intl",
        "com.netflix.mediaclient",
        "com.disney.disneyplus",
        "com.amazon.avod.thirdpartyclient",
        "com.transsion.magicshow",
        "com.hxcorp.anibiplay",
        "com.android.bluetooth",
        "com.google.android.googlequicksearchbox",
        "ai.perplexity.app.android",
        "ai.x.grok",
        "com.anthropic.claude",
        "com.openai.chatgpt"
    )

    private val EXPLICITLY_ALLOWED_YOUTUBE_MUSIC = setOf(
        "com.google.android.apps.youtube.music",
        "app.revanced.android.apps.youtube.music",
        "app.rvx.android.apps.youtube.music",
        "com.vanced.android.apps.youtube.music"
    )

    private val BLOCKED_SERVICE_CLASS_HINTS = listOf(
        "tts",
        "videoplayback",
        "cloakmediasession",
        "newsmediabrowser",
        "bluetoothmediabrowser",
        "samsungfinder"
    )

    fun isAllowedMusicPackage(
        packageName: String?,
        ownPackageName: String = "com.dynamicbeta.app"
    ): Boolean {
        if (packageName.isNullOrBlank()) return false
        val normalized = packageName.trim().lowercase()
        val ownNorm = ownPackageName.trim().lowercase()
        if (normalized == ownNorm || normalized == "$ownNorm.debug") return false
        if (normalized == "android" || normalized == "com.android.systemui" || normalized == "com.android.server.telecom") return false

        if (normalized in EXPLICITLY_ALLOWED_YOUTUBE_MUSIC || normalized.endsWith(".apps.youtube.music")) {
            return true
        }

        if (normalized in DEFAULT_BLOCKED_PACKAGES) return false

        if (normalized.endsWith(".browser") || normalized.contains(".browser.")) return false

        if (normalized.contains("musically") ||
            normalized.contains(".ugc.trill") ||
            normalized.contains(".ugc.aweme")
        ) {
            return false
        }

        if (normalized.contains("tiktok") && !normalized.contains("resso") && !normalized.contains("music")) {
            return false
        }

        if (normalized.contains("youtube") && !normalized.contains("music")) {
            return false
        }

        return true
    }

    fun isAllowedMusicService(
        packageName: String?,
        serviceClassName: String?,
        ownPackageName: String = "com.dynamicbeta.app"
    ): Boolean {
        if (!isAllowedMusicPackage(packageName, ownPackageName)) return false
        val cls = serviceClassName?.trim()?.lowercase().orEmpty()
        if (cls.isNotBlank() && BLOCKED_SERVICE_CLASS_HINTS.any { cls.contains(it) }) {
            return false
        }
        return true
    }

    fun isValidMusicMetadata(
        packageName: String,
        title: String?,
        artist: String?
    ): Boolean {
        if (!isAllowedMusicPackage(packageName)) return false
        val cleanTitle = title?.trim().orEmpty()
        if (cleanTitle.isBlank()) return false
        val lowerTitle = cleanTitle.lowercase()
        val lowerArtist = artist?.trim()?.lowercase().orEmpty()
        if (lowerTitle.contains("#shorts") || lowerArtist.contains("#shorts")) {
            return false
        }
        return true
    }
}