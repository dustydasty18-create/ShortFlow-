package com.example.data.ai

import android.util.Log
import com.example.data.local.JsonCodec
import com.example.data.model.AiModelOption
import com.example.data.model.BrandProfile
import com.example.data.model.HookOption
import com.example.data.model.IdeaItem
import com.example.data.model.PlatformType
import com.example.data.model.PostMortemLog
import com.example.data.model.ReferenceTeardown
import com.example.data.model.RewriteAction
import com.example.data.model.ScriptBeat
import com.example.data.model.VideoPackage
import com.example.data.model.VideoProject
import com.example.data.model.ViralityAudit
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiAgentRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class GeneratedPackageResult(
    val title: String,
    val videoPackage: VideoPackage
)

data class RewriteScriptResult(
    val beats: List<ScriptBeat>,
    val summaryNote: String
)

data class DiagnosisResult(
    val primaryBottleneck: String,
    val diagnosisSummary: String,
    val actionSteps: List<String>,
    val extractedBrandRule: String
)

class AiAgentRepository {

    private fun buildModel(
        modelName: String,
        useMinimalThinking: Boolean,
        schema: Schema,
        maxTokens: Int
    ): GenerativeModel {
        val level = if (useMinimalThinking) ThinkingLevel.MINIMAL else ThinkingLevel.LOW
        return Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    "You are ShortFlow AI, an elite short-form viral video producer, retention strategist, " +
                        "and script doctor for TikTok, Instagram Reels, and YouTube Shorts. " +
                        "Write crisp, natural spoken copy at a 6th-8th grade reading level with zero throat-clearing, " +
                        "frequent pattern interrupts every 5-7 seconds, and seamless replay loops. " +
                        "Strictly follow the JSON schema and never include banned words."
                )
            },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = maxTokens
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun executeJsonStream(
        selectedModel: AiModelOption,
        schema: Schema,
        maxTokens: Int,
        prompt: String,
        onProgressChars: ((Int) -> Unit)? = null
    ): JSONObject {
        val primary = buildModel(
            modelName = selectedModel.modelId,
            useMinimalThinking = selectedModel.useMinimalThinking,
            schema = schema,
            maxTokens = maxTokens
        )
        val fallback = buildModel(
            modelName = AiModelOption.FLASH_LITE.modelId,
            useMinimalThinking = true,
            schema = schema,
            maxTokens = maxTokens
        )

        val shouldUseFallback = selectedModel != AiModelOption.FLASH_LITE

        suspend fun streamFrom(model: GenerativeModel): String {
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onProgressChars?.invoke(buffer.length)
                }
            }
            return buffer.toString()
        }

        val rawJson = try {
            withTimeout(PRIMARY_TIMEOUT_MS) { streamFrom(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (!shouldUseFallback) throw e
            Log.w(TAG, "Primary ${selectedModel.modelId} timed out; failing over to Flash-Lite", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { streamFrom(fallback) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!shouldUseFallback || !isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary ${selectedModel.modelId} hit transient error; failing over to Flash-Lite", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { streamFrom(fallback) }
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("The AI model returned an empty response. Please try again.")
        }
        return JSONObject(rawJson)
    }

    private fun brandContext(brand: BrandProfile): String = buildString {
        appendLine("BRAND PROFILE:")
        appendLine("- Name: ${brand.name}")
        appendLine("- Niche / Sub-niche: ${brand.niche} / ${brand.subNiche}")
        appendLine("- Target Audience: ${brand.audiencePersona}")
        appendLine("- Pain Points: ${brand.painPoints}")
        appendLine("- Language & Context: ${brand.languageContext}")
        appendLine("- Voice / Tone: ${brand.voiceTone}")
        appendLine("- Platform Focus: ${brand.primaryPlatform.label} | Target Duration: ${brand.targetDurationSec}s")
        appendLine(
            "- Content Pillar Ratios: ${brand.pillarViralReach}% Viral Reach, " +
                "${brand.pillarAuthority}% Authority/Value, " +
                "${brand.pillarRelatability}% Relatability/Community, " +
                "${brand.pillarConversion}% Conversion"
        )
        appendLine("- Editing Style Preset: ${brand.editingStyle.label}")
        appendLine("- CTA Style Preference: ${brand.ctaStyle}")
        if (brand.bannedWords.isNotEmpty()) {
            appendLine("- BANNED WORDS / SHADOWBAN RISKS (NEVER USE): ${brand.bannedWords.joinToString(", ")}")
        }
        if (brand.learnedRules.isNotEmpty()) {
            appendLine("- LEARNED RULES FROM PAST POST-MORTEMS (MUST APPLY):")
            brand.learnedRules.forEach { appendLine("  * $it") }
        }
    }

    suspend fun generateFullPackage(
        model: AiModelOption,
        brand: BrandProfile,
        topic: String,
        platform: PlatformType,
        durationSec: Int,
        onProgressChars: ((Int) -> Unit)? = null
    ): GeneratedPackageResult {
        val targetWords = (durationSec * 2.55f).toInt()
        val prompt = """
            ${brandContext(brand)}
            
            TASK: Create a complete, production-ready short-form video package for ${platform.label}.
            TOPIC / IDEA: "$topic"
            TARGET DURATION: ${durationSec} seconds (~$targetWords spoken words total across scriptBeats).
            
            Requirements:
            - hooks: 5 to 6 distinct hooks using varied proven archetypes (Curiosity Gap, Contrarian/Hot Take, Pattern Interrupt, Stop Doing This, Visual Shock, Story Cold Open). Score each 0-100 honestly.
            - scriptBeats: Exact timestamped beats (00:00–00:03 Hook, Stakes/Open Loop, Body beats with pattern interrupt every 5-7s, Payoff, and final Seamless Loop line that flows syntactically back into word 1 of the Hook).
            - storyboard: 4 shot-by-shot cards with 9:16 Imagen/Veo prompts, safe-zone notes, camera moves, SFX cues, and music mood + BPM.
            - abVariants: Alternative hooks, mid-video re-hooks, and 4 CTAs (comment bait, save trigger, share trigger, follow hook).
            - packaging: Platform caption, YouTube Shorts SEO title, broad/niche/micro hashtag tiers, debate pinned comment, cover text max 4 words.
            - audit: Honest virality audit (overall + 5 sub-scores), fluff flags, and compliance checks verifying banned words.
        """.trimIndent()

        val json = executeJsonStream(model, AiSchemas.fullVideoPackageSchema, 8192, prompt, onProgressChars)
        val pkg = VideoPackage(
            hooks = JsonCodec.parseHooks(json.optJSONArray("hooks")),
            scriptBeats = JsonCodec.parseBeats(json.optJSONArray("scriptBeats")),
            storyboard = JsonCodec.parseShots(json.optJSONArray("storyboard")),
            abVariants = JsonCodec.parseAbVariants(json.optJSONObject("abVariants")),
            packaging = JsonCodec.parsePackaging(json.optJSONObject("packaging")),
            audit = json.optJSONObject("audit")?.let { JsonCodec.parseAudit(it) }
        )
        return GeneratedPackageResult(
            title = json.optString("title").ifBlank { topic.take(48) },
            videoPackage = pkg
        )
    }

    suspend fun regenerateHooks(
        model: AiModelOption,
        brand: BrandProfile,
        project: VideoProject
    ): List<HookOption> {
        val prompt = """
            ${brandContext(brand)}
            VIDEO TITLE: "${project.title}"
            BRIEF: "${project.topicBrief}"
            PLATFORM: ${project.platform.label}
            
            Generate 6 fresh, scroll-stopping 3-second opening hooks covering all major archetypes:
            Curiosity Gap, Contrarian/Hot Take, Pattern Interrupt, Stop Doing This, Visual Shock, Story Cold Open.
            Score each 0-100 on clarity, curiosity, and scroll-stop power.
        """.trimIndent()

        val json = executeJsonStream(model, AiSchemas.hookBatchSchema, 4096, prompt)
        return JsonCodec.parseHooks(json.optJSONArray("hooks"))
    }

    suspend fun rewriteScript(
        model: AiModelOption,
        brand: BrandProfile,
        project: VideoProject,
        action: RewriteAction
    ): RewriteScriptResult {
        val currentScript = project.videoPackage.scriptBeats.joinToString("\n") {
            "[${it.timeRange}] (${it.beatLabel}): ${it.spokenLine}"
        }
        val prompt = """
            ${brandContext(brand)}
            VIDEO: "${project.title}" (${project.platform.label}, target ${project.targetDurationSec}s)
            CURRENT SCRIPT:
            $currentScript
            
            REWRITE INSTRUCTION: ${action.instruction}
            Return the full updated timestamped scriptBeats array keeping visualCue crisp and marking the final Seamless Loop beat.
        """.trimIndent()

        val json = executeJsonStream(model, AiSchemas.scriptRewriteSchema, 4096, prompt)
        return RewriteScriptResult(
            beats = JsonCodec.parseBeats(json.optJSONArray("scriptBeats")),
            summaryNote = json.optString("summaryNote", "Script updated with ${action.label}.")
        )
    }

    suspend fun runViralityAudit(
        model: AiModelOption,
        brand: BrandProfile,
        project: VideoProject
    ): ViralityAudit {
        val scriptText = project.videoPackage.scriptBeats.joinToString("\n") {
            "[${it.timeRange}] ${it.spokenLine}"
        }
        val prompt = """
            ${brandContext(brand)}
            AUDIT THIS ${project.platform.label.uppercase()} VIDEO BEFORE FILMING:
            Title: ${project.title}
            Cover Text: ${project.videoPackage.packaging.coverText}
            Caption: ${project.videoPackage.packaging.caption}
            Word Count: ${project.videoPackage.totalWordCount} (~${project.videoPackage.estimatedDurationSec}s vs ${project.targetDurationSec}s target)
            Script:
            $scriptText
            
            Evaluate brutally and honestly:
            1. Overall score (0-100) + Hook Strength, Retention Pacing, Emotional Trigger, Shareability, Save-Worthiness.
            2. Fluff detector: flag slow openings, weak transitions, or jargon above 8th-grade reading level.
            3. Platform compliance & safety pre-check: check banned words (${brand.bannedWords.joinToString(", ")}), risky claims, engagement bait, copyright/watermark risks, and 9:16 safe zones.
        """.trimIndent()

        val json = executeJsonStream(model, AiSchemas.auditSchema, 4096, prompt)
        return JsonCodec.parseAudit(json)
    }

    suspend fun generateIdeasBatch(
        model: AiModelOption,
        brand: BrandProfile,
        count: Int,
        focusTopic: String
    ): List<IdeaItem> {
        val clamped = count.coerceIn(5, 30)
        val prompt = """
            ${brandContext(brand)}
            
            Generate $clamped original, high-retention short-form video ideas mapped closely to the brand's Content Pillar ratios.
            ${if (focusTopic.isNotBlank()) "Optional campaign focus / trend theme: \"$focusTopic\"" else "Focus on timely search and viral trend angles for the audience."}
            Each idea must have a crisp title, unique angle, pillar tag, hook archetype, and trend/search reason.
        """.trimIndent()

        val json = executeJsonStream(model, AiSchemas.ideaBatchSchema, 8192, prompt)
        return JsonCodec.parseIdeasArray(json.optJSONArray("ideas"), brandId = brand.id)
    }

    suspend fun reverseEngineerReference(
        model: AiModelOption,
        brand: BrandProfile,
        referenceText: String
    ): ReferenceTeardown {
        val prompt = """
            ${brandContext(brand)}
            
            REVERSE-ENGINEER THIS VIRAL VIDEO REFERENCE (TRANSCRIPT OR SUMMARY):
            "$referenceText"
            
            1. Break down its hook structure, pacing pattern, emotional trigger, and why the algorithm rewarded it.
            2. Generate 5 completely original variations tailored to ${brand.name}'s niche, voice, and audience (never plagiarize phrasing).
        """.trimIndent()

        val json = executeJsonStream(model, AiSchemas.referenceTeardownSchema, 6144, prompt)
        return JsonCodec.parseTeardown(json, brandId = brand.id, referenceSummary = referenceText)
    }

    suspend fun diagnosePostMortem(
        model: AiModelOption,
        brand: BrandProfile,
        projectTitle: String,
        platform: PlatformType,
        views: Long,
        avgWatchTimeSec: Float,
        percentViewed: Float,
        threeSecHoldPercent: Float,
        likes: Long,
        comments: Long,
        saves: Long,
        shares: Long
    ): DiagnosisResult {
        val saveRate = if (views > 0) String.format("%.2f%%", (saves.toFloat() / views) * 100f) else "0%"
        val shareRate = if (views > 0) String.format("%.2f%%", (shares.toFloat() / views) * 100f) else "0%"
        val prompt = """
            ${brandContext(brand)}
            
            POST-MORTEM METRICS FOR "$projectTitle" (${platform.label}):
            - Views: $views
            - Avg Watch Time: ${avgWatchTimeSec}s
            - Avg % Viewed: ${percentViewed}%
            - 3-Second Hold Rate: ${threeSecHoldPercent}% (Swipe-Away: ${100f - threeSecHoldPercent}%)
            - Likes: $likes | Comments: $comments
            - Saves: $saves ($saveRate) | Shares: $shares ($shareRate)
            
            Diagnose the single biggest bottleneck (e.g., low 3s hold = weak opening hook; mid-video drop = slow transition; high views/low shares = weak emotional payoff; low saves = missing reference utility).
            Provide 3 specific actionable next steps and 1 concise Brand Rule that can be injected into future script generations.
        """.trimIndent()

        val json = executeJsonStream(model, AiSchemas.postMortemDiagnosisSchema, 4096, prompt)
        val stepsArr = json.optJSONArray("actionSteps")
        val steps = if (stepsArr != null) {
            (0 until stepsArr.length()).map { stepsArr.optString(it) }.filter { it.isNotBlank() }
        } else emptyList()

        return DiagnosisResult(
            primaryBottleneck = json.optString("primaryBottleneck", "Retention Diagnostic"),
            diagnosisSummary = json.optString("diagnosisSummary"),
            actionSteps = steps,
            extractedBrandRule = json.optString("extractedBrandRule")
        )
    }
}
