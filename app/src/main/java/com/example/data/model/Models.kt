package com.example.data.model

import java.util.UUID

enum class PlatformType(val label: String, val shortLabel: String) {
    TIKTOK("TikTok", "TT"),
    REELS("Instagram Reels", "IG"),
    SHORTS("YouTube Shorts", "YT")
}

enum class EditingStyle(val label: String) {
    TALKING_HEAD("Talking Head"),
    FACELESS_BROLL("Faceless B-Roll"),
    SCREEN_RECORDING("Screen Recording"),
    KINETIC_CAPTIONS("Kinetic Captions"),
    SKIT("Skit / POV")
}

enum class PipelineStage(val label: String, val order: Int) {
    IDEA("Idea", 0),
    SCRIPTING("Scripting", 1),
    APPROVED("Approved", 2),
    FILMING("Filming", 3),
    EDITING("Editing", 4),
    SCHEDULED("Scheduled", 5),
    PUBLISHED("Published", 6)
}

enum class RewriteAction(val label: String, val instruction: String) {
    TIGHTEN_HOOK(
        "Tighten Hook",
        "Rewrite the opening 0-3s hook beat to be punchier, under 11 words, zero throat-clearing, maximum curiosity gap."
    ),
    MORE_CONTROVERSIAL(
        "Make More Controversial",
        "Sharpen the thesis into a bold, defensible contrarian hot take that sparks respectful debate in comments."
    ),
    SHORTEN_30S(
        "Shorten to 30s",
        "Compress the entire script to ~70-82 spoken words (30 seconds at brisk pace) keeping the hook, one core twist, payoff, and seamless loop."
    ),
    ADD_SEAMLESS_LOOP(
        "Add Seamless Loop",
        "Rewrite the final line so it syntactically and rhythmically flows directly back into the very first word of the opening hook."
    )
}

enum class AiModelOption(
    val modelId: String,
    val displayName: String,
    val badge: String,
    val description: String,
    val useMinimalThinking: Boolean
) {
    HYDROGEN(
        modelId = "gemini-4-hydrogen",
        displayName = "Gemini 4 Hydrogen",
        badge = "Default",
        description = "Balanced intelligence & speed for full scripts, storyboards, and audits.",
        useMinimalThinking = false
    ),
    FLASH_38(
        modelId = "gemini-3.8-flash",
        displayName = "Gemini 3.8 Flash",
        badge = "Creative",
        description = "Strong narrative hooks, contrarian angles, and rich rewrites.",
        useMinimalThinking = false
    ),
    FLASH_LITE(
        modelId = "gemini-3.5-flash-lite",
        displayName = "Gemini 3.5 Flash-Lite",
        badge = "Fastest",
        description = "Ultra-low latency for rapid hook batches and idea brainstorming.",
        useMinimalThinking = true
    );

    companion object {
        fun fromId(id: String?): AiModelOption =
            entries.firstOrNull { it.modelId == id } ?: HYDROGEN
    }
}

data class BrandProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val niche: String,
    val subNiche: String,
    val audiencePersona: String,
    val painPoints: String,
    val languageContext: String = "English (US) · punchy creator vernacular",
    val voiceTone: String = "Calm authority with sharp curiosity hooks",
    val primaryPlatform: PlatformType = PlatformType.REELS,
    val targetDurationSec: Int = 45,
    val pillarViralReach: Int = 40,
    val pillarAuthority: Int = 30,
    val pillarRelatability: Int = 20,
    val pillarConversion: Int = 10,
    val editingStyle: EditingStyle = EditingStyle.TALKING_HEAD,
    val bannedWords: List<String> = emptyList(),
    val ctaStyle: String = "Save-worthy checklist trigger + subtle follow",
    val learnedRules: List<String> = emptyList(),
    val avatarKey: String = "tech",
    val updatedAt: Long = System.currentTimeMillis()
)

data class IdeaItem(
    val id: String = UUID.randomUUID().toString(),
    val brandId: String,
    val title: String,
    val angle: String,
    val pillar: String,
    val hookArchetype: String,
    val trendReason: String,
    val sourceReference: String? = null,
    val linkedProjectId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class ReferenceTeardown(
    val originalSummary: String,
    val hookStructure: String,
    val pacingPattern: String,
    val emotionalTrigger: String,
    val whyItWorked: String,
    val variations: List<IdeaItem>
)

data class HookOption(
    val id: String = UUID.randomUUID().toString(),
    val archetype: String,
    val text: String,
    val clarityScore: Int,
    val curiosityScore: Int,
    val scrollStopScore: Int,
    val isSelected: Boolean = false
) {
    val compositeScore: Int
        get() = ((clarityScore + curiosityScore + scrollStopScore) / 3f).toInt().coerceIn(0, 100)
}

data class ScriptBeat(
    val id: String = UUID.randomUUID().toString(),
    val timeRange: String,
    val beatLabel: String,
    val spokenLine: String,
    val visualCue: String,
    val isPatternInterrupt: Boolean = false,
    val isSeamlessLoop: Boolean = false
)

data class StoryboardShot(
    val id: String = UUID.randomUUID().toString(),
    val timeRange: String,
    val spokenLine: String,
    val visualAction: String,
    val aiPrompt: String,
    val onScreenText: String,
    val safeZoneNote: String,
    val cameraMovement: String,
    val sfxCue: String,
    val musicMoodBpm: String
)

data class AbVariants(
    val altHooks: List<String> = emptyList(),
    val midReHooks: List<String> = emptyList(),
    val commentBaitCta: String = "",
    val saveTriggerCta: String = "",
    val shareTriggerCta: String = "",
    val followHookCta: String = ""
)

data class PackagingSeo(
    val caption: String = "",
    val youtubeTitle: String = "",
    val hashtagsBroad: List<String> = emptyList(),
    val hashtagsNiche: List<String> = emptyList(),
    val hashtagsMicro: List<String> = emptyList(),
    val pinnedComment: String = "",
    val coverText: String = ""
)

data class FluffFlag(
    val excerpt: String,
    val issue: String,
    val suggestion: String
)

data class ComplianceFlag(
    val category: String,
    val severity: String, // "OK", "WARN", "RISK"
    val note: String
)

data class ViralityAudit(
    val overallScore: Int = 0,
    val hookStrength: Int = 0,
    val retentionPacing: Int = 0,
    val emotionalTriggerScore: Int = 0,
    val primaryEmotion: String = "Curiosity",
    val shareability: Int = 0,
    val saveWorthiness: Int = 0,
    val readingGradeLevel: String = "Grade 6",
    val fluffFlags: List<FluffFlag> = emptyList(),
    val complianceFlags: List<ComplianceFlag> = emptyList(),
    val readyToFilmSummary: String = ""
)

data class VideoPackage(
    val hooks: List<HookOption> = emptyList(),
    val scriptBeats: List<ScriptBeat> = emptyList(),
    val storyboard: List<StoryboardShot> = emptyList(),
    val abVariants: AbVariants = AbVariants(),
    val packaging: PackagingSeo = PackagingSeo(),
    val audit: ViralityAudit? = null
) {
    val totalWordCount: Int
        get() = scriptBeats.sumOf { beat ->
            beat.spokenLine.trim().split(Regex("\\s+")).count { it.isNotBlank() }
        }

    // ~2.6 words per second for energetic short-form delivery
    val estimatedDurationSec: Int
        get() = if (totalWordCount == 0) 0 else kotlin.math.ceil(totalWordCount / 2.6).toInt()
}

data class VideoProject(
    val id: String = UUID.randomUUID().toString(),
    val brandId: String,
    val title: String,
    val topicBrief: String,
    val platform: PlatformType = PlatformType.REELS,
    val stage: PipelineStage = PipelineStage.SCRIPTING,
    val targetDurationSec: Int = 45,
    val scheduledDateMillis: Long? = null,
    val isPostedComplete: Boolean = false,
    val videoPackage: VideoPackage = VideoPackage(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class PostMortemLog(
    val id: String = UUID.randomUUID().toString(),
    val projectId: String?,
    val projectTitle: String,
    val brandId: String,
    val platform: PlatformType,
    val views: Long,
    val avgWatchTimeSec: Float,
    val percentViewed: Float,
    val threeSecHoldPercent: Float,
    val likes: Long,
    val comments: Long,
    val saves: Long,
    val shares: Long,
    val primaryBottleneck: String,
    val diagnosisSummary: String,
    val actionSteps: List<String>,
    val extractedBrandRule: String,
    val ruleSavedToProfile: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val swipeAwayRate: Float
        get() = (100f - threeSecHoldPercent).coerceIn(0f, 100f)

    val saveRate: Float
        get() = if (views <= 0) 0f else (saves.toFloat() / views) * 100f

    val shareRate: Float
        get() = if (views <= 0) 0f else (shares.toFloat() / views) * 100f
}
