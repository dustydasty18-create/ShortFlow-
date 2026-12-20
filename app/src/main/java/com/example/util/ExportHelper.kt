package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import com.example.data.local.JsonCodec
import com.example.data.model.BrandProfile
import com.example.data.model.VideoProject
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportHelper {

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun shareText(context: Context, subject: String, body: String, mimeType: String = "text/plain") {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Export $subject"))
    }

    fun projectToMarkdown(project: VideoProject, brand: BrandProfile?): String = buildString {
        appendLine("# ${project.title}")
        appendLine()
        appendLine("- **Brand**: ${brand?.name ?: "ShortFlow"}")
        appendLine("- **Platform**: ${project.platform.label}")
        appendLine("- **Stage**: ${project.stage.label}")
        appendLine("- **Target Duration**: ${project.targetDurationSec}s (Est. ${project.videoPackage.estimatedDurationSec}s · ${project.videoPackage.totalWordCount} words)")
        project.videoPackage.audit?.let { appendLine("- **Virality Score**: ${it.overallScore}/100 (${it.primaryEmotion})") }
        appendLine()

        if (project.videoPackage.hooks.isNotEmpty()) {
            appendLine("## 3-Second Hook Lab")
            project.videoPackage.hooks.forEach { h ->
                val star = if (h.isSelected) " [ACTIVE]" else ""
                appendLine("- **${h.archetype}** (${h.compositeScore}/100)$star: \"${h.text}\"")
            }
            appendLine()
        }

        if (project.videoPackage.scriptBeats.isNotEmpty()) {
            appendLine("## Retention-Mapped Script")
            project.videoPackage.scriptBeats.forEach { b ->
                val tag = if (b.isSeamlessLoop) " 🔁 LOOP" else if (b.isPatternInterrupt) " ⚡ INTERRUPT" else ""
                appendLine("### ${b.timeRange} — ${b.beatLabel}$tag")
                appendLine(b.spokenLine)
                if (b.visualCue.isNotBlank()) appendLine("> *Visual:* ${b.visualCue}")
                appendLine()
            }
        }

        if (project.videoPackage.storyboard.isNotEmpty()) {
            appendLine("## Storyboard")
            appendLine("| Time | Visual / Action | Text Overlay | Camera | SFX | Music |")
            appendLine("|------|----------------|--------------|--------|-----|-------|")
            project.videoPackage.storyboard.forEach { s ->
                appendLine("| ${s.timeRange} | ${s.visualAction} | ${s.onScreenText} | ${s.cameraMovement} | ${s.sfxCue} | ${s.musicMoodBpm} |")
            }
            appendLine()
        }

        val p = project.videoPackage.packaging
        appendLine("## Packaging & SEO")
        appendLine("- **YouTube Shorts Title**: ${p.youtubeTitle}")
        appendLine("- **Cover Text**: ${p.coverText}")
        appendLine("- **Caption**: ${p.caption}")
        appendLine("- **Pinned Comment**: ${p.pinnedComment}")
        appendLine("- **Hashtags**: ${(p.hashtagsBroad + p.hashtagsNiche + p.hashtagsMicro).joinToString(" ")}")
    }

    fun projectToJson(project: VideoProject): String {
        val obj = JSONObject().apply {
            put("id", project.id)
            put("brandId", project.brandId)
            put("title", project.title)
            put("topicBrief", project.topicBrief)
            put("platform", project.platform.label)
            put("stage", project.stage.label)
            put("targetDurationSec", project.targetDurationSec)
            put("scheduledDateMillis", project.scheduledDateMillis ?: JSONObject.NULL)
            put("videoPackage", JSONObject(JsonCodec.packageToJson(project.videoPackage)))
        }
        return obj.toString(2)
    }

    fun projectsToCsv(projects: List<VideoProject>, brandsById: Map<String, BrandProfile>): String {
        val df = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        fun esc(s: String): String = "\"${s.replace("\"", "\"\"").replace("\n", " ")}\""

        return buildString {
            appendLine("Date,Brand,Title,Platform,Stage,DurationSec,ViralityScore,CoverText,YouTubeTitle,Caption,Hashtags,Posted")
            projects.forEach { p ->
                val dateStr = p.scheduledDateMillis?.let { df.format(Date(it)) } ?: ""
                val brandName = brandsById[p.brandId]?.name ?: ""
                val score = p.videoPackage.audit?.overallScore?.toString() ?: ""
                val tags = (p.videoPackage.packaging.hashtagsBroad + p.videoPackage.packaging.hashtagsNiche + p.videoPackage.packaging.hashtagsMicro).joinToString(" ")
                appendLine(
                    listOf(
                        esc(dateStr),
                        esc(brandName),
                        esc(p.title),
                        esc(p.platform.label),
                        esc(p.stage.label),
                        p.targetDurationSec.toString(),
                        score,
                        esc(p.videoPackage.packaging.coverText),
                        esc(p.videoPackage.packaging.youtubeTitle),
                        esc(p.videoPackage.packaging.caption),
                        esc(tags),
                        if (p.isPostedComplete) "TRUE" else "FALSE"
                    ).joinToString(",")
                )
            }
        }
    }

    fun workspaceBackupJson(
        brands: List<BrandProfile>,
        projects: List<VideoProject>
    ): String {
        return JSONObject().apply {
            put("exportedAt", System.currentTimeMillis())
            put("brandCount", brands.size)
            put("projectCount", projects.size)
            put("brands", JSONArray().apply {
                brands.forEach { b ->
                    put(JSONObject().apply {
                        put("id", b.id)
                        put("name", b.name)
                        put("niche", b.niche)
                        put("subNiche", b.subNiche)
                        put("voiceTone", b.voiceTone)
                        put("primaryPlatform", b.primaryPlatform.label)
                        put("targetDurationSec", b.targetDurationSec)
                        put("bannedWords", JSONArray(b.bannedWords))
                        put("learnedRules", JSONArray(b.learnedRules))
                    })
                }
            })
            put("projects", JSONArray().apply {
                projects.forEach { put(JSONObject(projectToJson(it))) }
            })
        }.toString(2)
    }
}
