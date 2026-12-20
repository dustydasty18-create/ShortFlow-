package com.example.data.local

import com.example.data.model.AbVariants
import com.example.data.model.ComplianceFlag
import com.example.data.model.FluffFlag
import com.example.data.model.HookOption
import com.example.data.model.IdeaItem
import com.example.data.model.PackagingSeo
import com.example.data.model.ReferenceTeardown
import com.example.data.model.ScriptBeat
import com.example.data.model.StoryboardShot
import com.example.data.model.VideoPackage
import com.example.data.model.ViralityAudit
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object JsonCodec {

    fun stringListToJson(list: List<String>): String = JSONArray(list).toString()

    fun jsonToStringList(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    fun packageToJson(pkg: VideoPackage): String {
        val root = JSONObject()
        root.put("hooks", hooksToJsonArray(pkg.hooks))
        root.put("scriptBeats", beatsToJsonArray(pkg.scriptBeats))
        root.put("storyboard", shotsToJsonArray(pkg.storyboard))
        root.put("abVariants", abToJsonObject(pkg.abVariants))
        root.put("packaging", packagingToJsonObject(pkg.packaging))
        pkg.audit?.let { root.put("audit", auditToJsonObject(it)) }
        return root.toString()
    }

    fun jsonToPackage(raw: String): VideoPackage {
        if (raw.isBlank()) return VideoPackage()
        return runCatching {
            val root = JSONObject(raw)
            VideoPackage(
                hooks = parseHooks(root.optJSONArray("hooks")),
                scriptBeats = parseBeats(root.optJSONArray("scriptBeats")),
                storyboard = parseShots(root.optJSONArray("storyboard")),
                abVariants = parseAbVariants(root.optJSONObject("abVariants")),
                packaging = parsePackaging(root.optJSONObject("packaging")),
                audit = root.optJSONObject("audit")?.let { parseAudit(it) }
            )
        }.getOrDefault(VideoPackage())
    }

    fun hooksToJsonArray(hooks: List<HookOption>): JSONArray = JSONArray().apply {
        hooks.forEach { h ->
            put(
                JSONObject().apply {
                    put("id", h.id)
                    put("archetype", h.archetype)
                    put("text", h.text)
                    put("clarityScore", h.clarityScore)
                    put("curiosityScore", h.curiosityScore)
                    put("scrollStopScore", h.scrollStopScore)
                    put("isSelected", h.isSelected)
                }
            )
        }
    }

    fun parseHooks(arr: JSONArray?): List<HookOption> {
        if (arr == null) return emptyList()
        val list = (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            HookOption(
                id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                archetype = o.optString("archetype", "Curiosity Gap"),
                text = o.optString("text"),
                clarityScore = o.optInt("clarityScore", 80).coerceIn(0, 100),
                curiosityScore = o.optInt("curiosityScore", 82).coerceIn(0, 100),
                scrollStopScore = o.optInt("scrollStopScore", 80).coerceIn(0, 100),
                isSelected = o.optBoolean("isSelected", i == 0)
            )
        }
        return if (list.isNotEmpty() && list.none { it.isSelected }) {
            list.mapIndexed { idx, h -> h.copy(isSelected = idx == 0) }
        } else list
    }

    fun beatsToJsonArray(beats: List<ScriptBeat>): JSONArray = JSONArray().apply {
        beats.forEach { b ->
            put(
                JSONObject().apply {
                    put("id", b.id)
                    put("timeRange", b.timeRange)
                    put("beatLabel", b.beatLabel)
                    put("spokenLine", b.spokenLine)
                    put("visualCue", b.visualCue)
                    put("isPatternInterrupt", b.isPatternInterrupt)
                    put("isSeamlessLoop", b.isSeamlessLoop)
                }
            )
        }
    }

    fun parseBeats(arr: JSONArray?): List<ScriptBeat> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            ScriptBeat(
                id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                timeRange = o.optString("timeRange", "00:00–00:03"),
                beatLabel = o.optString("beatLabel", "Beat"),
                spokenLine = o.optString("spokenLine"),
                visualCue = o.optString("visualCue"),
                isPatternInterrupt = o.optBoolean("isPatternInterrupt", false),
                isSeamlessLoop = o.optBoolean("isSeamlessLoop", false)
            )
        }
    }

    fun shotsToJsonArray(shots: List<StoryboardShot>): JSONArray = JSONArray().apply {
        shots.forEach { s ->
            put(
                JSONObject().apply {
                    put("id", s.id)
                    put("timeRange", s.timeRange)
                    put("spokenLine", s.spokenLine)
                    put("visualAction", s.visualAction)
                    put("aiPrompt", s.aiPrompt)
                    put("onScreenText", s.onScreenText)
                    put("safeZoneNote", s.safeZoneNote)
                    put("cameraMovement", s.cameraMovement)
                    put("sfxCue", s.sfxCue)
                    put("musicMoodBpm", s.musicMoodBpm)
                }
            )
        }
    }

    fun parseShots(arr: JSONArray?): List<StoryboardShot> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            StoryboardShot(
                id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                timeRange = o.optString("timeRange"),
                spokenLine = o.optString("spokenLine"),
                visualAction = o.optString("visualAction"),
                aiPrompt = o.optString("aiPrompt"),
                onScreenText = o.optString("onScreenText"),
                safeZoneNote = o.optString("safeZoneNote", "Center-upper third (clear bottom 25%)"),
                cameraMovement = o.optString("cameraMovement"),
                sfxCue = o.optString("sfxCue"),
                musicMoodBpm = o.optString("musicMoodBpm")
            )
        }
    }

    fun abToJsonObject(ab: AbVariants): JSONObject = JSONObject().apply {
        put("altHooks", JSONArray(ab.altHooks))
        put("midReHooks", JSONArray(ab.midReHooks))
        put("commentBaitCta", ab.commentBaitCta)
        put("saveTriggerCta", ab.saveTriggerCta)
        put("shareTriggerCta", ab.shareTriggerCta)
        put("followHookCta", ab.followHookCta)
    }

    fun parseAbVariants(o: JSONObject?): AbVariants {
        if (o == null) return AbVariants()
        return AbVariants(
            altHooks = parseStringArray(o.optJSONArray("altHooks")),
            midReHooks = parseStringArray(o.optJSONArray("midReHooks")),
            commentBaitCta = o.optString("commentBaitCta"),
            saveTriggerCta = o.optString("saveTriggerCta"),
            shareTriggerCta = o.optString("shareTriggerCta"),
            followHookCta = o.optString("followHookCta")
        )
    }

    fun packagingToJsonObject(p: PackagingSeo): JSONObject = JSONObject().apply {
        put("caption", p.caption)
        put("youtubeTitle", p.youtubeTitle)
        put("hashtagsBroad", JSONArray(p.hashtagsBroad))
        put("hashtagsNiche", JSONArray(p.hashtagsNiche))
        put("hashtagsMicro", JSONArray(p.hashtagsMicro))
        put("pinnedComment", p.pinnedComment)
        put("coverText", p.coverText)
    }

    fun parsePackaging(o: JSONObject?): PackagingSeo {
        if (o == null) return PackagingSeo()
        return PackagingSeo(
            caption = o.optString("caption"),
            youtubeTitle = o.optString("youtubeTitle"),
            hashtagsBroad = parseStringArray(o.optJSONArray("hashtagsBroad")),
            hashtagsNiche = parseStringArray(o.optJSONArray("hashtagsNiche")),
            hashtagsMicro = parseStringArray(o.optJSONArray("hashtagsMicro")),
            pinnedComment = o.optString("pinnedComment"),
            coverText = o.optString("coverText")
        )
    }

    fun auditToJsonObject(a: ViralityAudit): JSONObject = JSONObject().apply {
        put("overallScore", a.overallScore)
        put("hookStrength", a.hookStrength)
        put("retentionPacing", a.retentionPacing)
        put("emotionalTriggerScore", a.emotionalTriggerScore)
        put("primaryEmotion", a.primaryEmotion)
        put("shareability", a.shareability)
        put("saveWorthiness", a.saveWorthiness)
        put("readingGradeLevel", a.readingGradeLevel)
        put("readyToFilmSummary", a.readyToFilmSummary)
        put(
            "fluffFlags",
            JSONArray().apply {
                a.fluffFlags.forEach {
                    put(
                        JSONObject().apply {
                            put("excerpt", it.excerpt)
                            put("issue", it.issue)
                            put("suggestion", it.suggestion)
                        }
                    )
                }
            }
        )
        put(
            "complianceFlags",
            JSONArray().apply {
                a.complianceFlags.forEach {
                    put(
                        JSONObject().apply {
                            put("category", it.category)
                            put("severity", it.severity)
                            put("note", it.note)
                        }
                    )
                }
            }
        )
    }

    fun parseAudit(o: JSONObject): ViralityAudit {
        val fluffArr = o.optJSONArray("fluffFlags")
        val fluff = if (fluffArr != null) {
            (0 until fluffArr.length()).mapNotNull { i ->
                val f = fluffArr.optJSONObject(i) ?: return@mapNotNull null
                FluffFlag(
                    excerpt = f.optString("excerpt"),
                    issue = f.optString("issue"),
                    suggestion = f.optString("suggestion")
                )
            }
        } else emptyList()

        val compArr = o.optJSONArray("complianceFlags")
        val comp = if (compArr != null) {
            (0 until compArr.length()).mapNotNull { i ->
                val c = compArr.optJSONObject(i) ?: return@mapNotNull null
                ComplianceFlag(
                    category = c.optString("category"),
                    severity = c.optString("severity", "OK").uppercase(),
                    note = c.optString("note")
                )
            }
        } else emptyList()

        return ViralityAudit(
            overallScore = o.optInt("overallScore", 0).coerceIn(0, 100),
            hookStrength = o.optInt("hookStrength", 0).coerceIn(0, 100),
            retentionPacing = o.optInt("retentionPacing", 0).coerceIn(0, 100),
            emotionalTriggerScore = o.optInt("emotionalTriggerScore", 0).coerceIn(0, 100),
            primaryEmotion = o.optString("primaryEmotion", "Curiosity"),
            shareability = o.optInt("shareability", 0).coerceIn(0, 100),
            saveWorthiness = o.optInt("saveWorthiness", 0).coerceIn(0, 100),
            readingGradeLevel = o.optString("readingGradeLevel", "Grade 6"),
            fluffFlags = fluff,
            complianceFlags = comp,
            readyToFilmSummary = o.optString("readyToFilmSummary")
        )
    }

    fun parseIdeasArray(arr: JSONArray?, brandId: String, sourceRef: String? = null): List<IdeaItem> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            IdeaItem(
                brandId = brandId,
                title = o.optString("title"),
                angle = o.optString("angle"),
                pillar = o.optString("pillar", "Viral Reach"),
                hookArchetype = o.optString("hookArchetype", "Curiosity Gap"),
                trendReason = o.optString("trendReason"),
                sourceReference = sourceRef
            )
        }
    }

    fun parseTeardown(o: JSONObject, brandId: String, referenceSummary: String): ReferenceTeardown {
        val ideas = parseIdeasArray(
            arr = o.optJSONArray("variations"),
            brandId = brandId,
            sourceRef = referenceSummary.take(120)
        )
        return ReferenceTeardown(
            originalSummary = referenceSummary,
            hookStructure = o.optString("hookStructure"),
            pacingPattern = o.optString("pacingPattern"),
            emotionalTrigger = o.optString("emotionalTrigger"),
            whyItWorked = o.optString("whyItWorked"),
            variations = ideas
        )
    }

    private fun parseStringArray(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotBlank() }
    }
}
