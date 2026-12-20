package com.example.data.ai

import com.google.firebase.ai.type.Schema

object AiSchemas {

    private val hookSchema = Schema.obj(
        properties = mapOf(
            "archetype" to Schema.string("Hook archetype such as Curiosity Gap, Contrarian/Hot Take, Pattern Interrupt, Stop Doing This, Visual Shock, or Story Cold Open"),
            "text" to Schema.string("Spoken opening 0-3 second hook line"),
            "clarityScore" to Schema.integer("0-100 score for clarity"),
            "curiosityScore" to Schema.integer("0-100 score for curiosity gap"),
            "scrollStopScore" to Schema.integer("0-100 score for scroll-stop power")
        )
    )

    private val scriptBeatSchema = Schema.obj(
        properties = mapOf(
            "timeRange" to Schema.string("Exact timestamp range like 00:00–00:03"),
            "beatLabel" to Schema.string("Beat role: Hook, Stakes & Loop, Pattern Interrupt, Core Beat, Payoff, or Seamless Loop"),
            "spokenLine" to Schema.string("Exact spoken line to read in teleprompter"),
            "visualCue" to Schema.string("Brief director note for visual action or edit interrupt"),
            "isPatternInterrupt" to Schema.boolean("True if this beat executes a visual/audio pattern interrupt"),
            "isSeamlessLoop" to Schema.boolean("True only for the final loop line that feeds back into the opening word")
        )
    )

    private val storyboardShotSchema = Schema.obj(
        properties = mapOf(
            "timeRange" to Schema.string("Timestamp range matching script"),
            "spokenLine" to Schema.string("Spoken words during this shot"),
            "visualAction" to Schema.string("Camera action or B-roll idea"),
            "aiPrompt" to Schema.string("Ready-to-use 9:16 vertical Imagen/Veo or stock search prompt"),
            "onScreenText" to Schema.string("Punchy on-screen caption text overlay"),
            "safeZoneNote" to Schema.string("9:16 safe-zone placement note"),
            "cameraMovement" to Schema.string("Camera movement or edit zoom"),
            "sfxCue" to Schema.string("Sound effect cue"),
            "musicMoodBpm" to Schema.string("Music mood and BPM")
        )
    )

    private val abVariantsSchema = Schema.obj(
        properties = mapOf(
            "altHooks" to Schema.array(Schema.string(), "2-3 alternative opening hooks for A/B tests"),
            "midReHooks" to Schema.array(Schema.string(), "2 mid-video re-hooks"),
            "commentBaitCta" to Schema.string("Comment-sparking CTA"),
            "saveTriggerCta" to Schema.string("Save/bookmark trigger CTA"),
            "shareTriggerCta" to Schema.string("Share/send-to-friend CTA"),
            "followHookCta" to Schema.string("Follow conversion CTA")
        )
    )

    private val packagingSchema = Schema.obj(
        properties = mapOf(
            "caption" to Schema.string("Platform-specific caption ready to post"),
            "youtubeTitle" to Schema.string("Keyword-rich title for YouTube Shorts under 70 chars"),
            "hashtagsBroad" to Schema.array(Schema.string(), "2-3 broad hashtags starting with #"),
            "hashtagsNiche" to Schema.array(Schema.string(), "3 niche hashtags starting with #"),
            "hashtagsMicro" to Schema.array(Schema.string(), "2-3 micro hashtags starting with #"),
            "pinnedComment" to Schema.string("Debate-sparking pinned comment prompt"),
            "coverText" to Schema.string("Max 4 words thumbnail/cover overlay text")
        )
    )

    private val fluffFlagSchema = Schema.obj(
        properties = mapOf(
            "excerpt" to Schema.string("Exact short phrase from script"),
            "issue" to Schema.string("Why it slows pacing or exceeds 8th-grade reading level"),
            "suggestion" to Schema.string("Tighter rewrite")
        )
    )

    private val complianceFlagSchema = Schema.obj(
        properties = mapOf(
            "category" to Schema.string("Check category: Banned Words, Claims, Engagement Bait, Copyright, or Safe Zones"),
            "severity" to Schema.enumeration(listOf("OK", "WARN", "RISK")),
            "note" to Schema.string("Short actionable note")
        )
    )

    val auditSchema = Schema.obj(
        properties = mapOf(
            "overallScore" to Schema.integer("Overall virality score 0-100"),
            "hookStrength" to Schema.integer("0-100 hook strength"),
            "retentionPacing" to Schema.integer("0-100 retention pacing"),
            "emotionalTriggerScore" to Schema.integer("0-100 emotional trigger strength"),
            "primaryEmotion" to Schema.string("Primary emotion: Awe, Curiosity, Humor, Urgency, Relief, or Relatability"),
            "shareability" to Schema.integer("0-100 shareability score"),
            "saveWorthiness" to Schema.integer("0-100 save-worthiness score"),
            "readingGradeLevel" to Schema.string("Estimated reading level e.g. Grade 6"),
            "fluffFlags" to Schema.array(fluffFlagSchema, "0-4 detected fluff/jargon spots"),
            "complianceFlags" to Schema.array(complianceFlagSchema, "3-5 compliance/safety checks"),
            "readyToFilmSummary" to Schema.string("1-2 sentence verdict before filming")
        )
    )

    val fullVideoPackageSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Crisp working project title"),
            "hooks" to Schema.array(hookSchema, "5-6 distinct hooks using varied archetypes"),
            "scriptBeats" to Schema.array(scriptBeatSchema, "Exact timestamped retention-mapped script ending with seamless loop"),
            "storyboard" to Schema.array(storyboardShotSchema, "3-5 shot-by-shot visual/audio storyboard cards"),
            "abVariants" to abVariantsSchema,
            "packaging" to packagingSchema,
            "audit" to auditSchema
        )
    )

    val hookBatchSchema = Schema.obj(
        properties = mapOf(
            "hooks" to Schema.array(hookSchema, "5-7 distinct hooks")
        )
    )

    val scriptRewriteSchema = Schema.obj(
        properties = mapOf(
            "scriptBeats" to Schema.array(scriptBeatSchema, "Rewritten timestamped script beats ending with seamless loop"),
            "summaryNote" to Schema.string("One sentence summarizing what changed")
        )
    )

    val ideaItemSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Specific viral video idea title"),
            "angle" to Schema.string("Unique twist or core value proposition"),
            "pillar" to Schema.enumeration(
                listOf("Viral Reach", "Authority/Value", "Relatability/Community", "Conversion")
            ),
            "hookArchetype" to Schema.string("Best opening hook archetype"),
            "trendReason" to Schema.string("Why this angle taps search or trend momentum")
        )
    )

    val ideaBatchSchema = Schema.obj(
        properties = mapOf(
            "ideas" to Schema.array(ideaItemSchema, "Batch of short-form video ideas mapped to content pillars")
        )
    )

    val referenceTeardownSchema = Schema.obj(
        properties = mapOf(
            "hookStructure" to Schema.string("Exact mechanics of the reference hook"),
            "pacingPattern" to Schema.string("Beat rhythm and retention structure"),
            "emotionalTrigger" to Schema.string("Core emotion driving watch time/shares"),
            "whyItWorked" to Schema.string("Why the algorithm rewarded this video"),
            "variations" to Schema.array(ideaItemSchema, "5 original niche-adapted variations")
        )
    )

    val postMortemDiagnosisSchema = Schema.obj(
        properties = mapOf(
            "primaryBottleneck" to Schema.string("Short diagnosis label for the main performance bottleneck"),
            "diagnosisSummary" to Schema.string("2-3 sentences diagnosing the exact drop-off or share/save gap"),
            "actionSteps" to Schema.array(Schema.string(), "3 concrete edits or tests for the next video"),
            "extractedBrandRule" to Schema.string("One concise, reusable rule to save into the Brand Profile")
        )
    )
}
