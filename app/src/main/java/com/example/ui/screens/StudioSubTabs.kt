package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Loop
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.PackagingSeo
import com.example.data.model.RewriteAction
import com.example.data.model.ScriptBeat
import com.example.data.model.VideoProject
import com.example.ui.components.CopyIconButton
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MetricBarRow
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.ScoreBadge
import com.example.ui.components.ScoreGaugeRing
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioCard
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonHighlight
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.LimeContainer
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.SignalCoral
import com.example.ui.theme.SignalCyan
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.VioletContainer

@Composable
fun HookLabTab(
    project: VideoProject,
    isBusy: Boolean,
    onSelectHook: (String) -> Unit,
    onRegenerateHooks: () -> Unit,
    onCopy: (String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            title = "3-Second Hook Lab",
            subtitle = "Tap any hook to sync it directly to Script opening beat",
            trailing = {
                OutlinedButton(
                    onClick = onRegenerateHooks,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ElectricViolet),
                    modifier = Modifier.height(48.dp).testTag("refresh_hooks_button")
                ) {
                    Icon(Icons.Outlined.AutoAwesome, null, tint = AcidLime, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Refresh", color = Color.White)
                }
            }
        )

        if (project.videoPackage.hooks.isEmpty()) {
            EmptyStatePanel(
                title = "No hooks yet",
                tip = "Tap Refresh to generate 6 scored 3-second opening hooks for this topic.",
                actionLabel = "Generate Hooks",
                onAction = onRegenerateHooks
            )
        } else {
            project.videoPackage.hooks.forEach { hook ->
                StudioCard(
                    borderColor = if (hook.isSelected) AcidLime else StudioOutline,
                    containerColor = if (hook.isSelected) LimeContainer.copy(alpha = 0.25f) else CarbonElevated,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectHook(hook.id) }
                        .testTag("hook_card_${hook.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = if (hook.isSelected) AcidLime else VioletContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = hook.archetype.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (hook.isSelected) ObsidianCanvas else SoftViolet,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            if (hook.isSelected) {
                                Text(
                                    text = "ACTIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AcidLime
                                )
                            }
                        }
                        ScoreBadge(score = hook.compositeScore)
                        CopyIconButton(onClick = { onCopy("Hook", hook.text) })
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "\"${hook.text}\"",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniScorePill("Clarity", hook.clarityScore, Modifier.weight(1f))
                        MiniScorePill("Curiosity", hook.curiosityScore, Modifier.weight(1f))
                        MiniScorePill("Scroll-Stop", hook.scrollStopScore, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniScorePill(label: String, score: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = ObsidianCanvas.copy(alpha = 0.65f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, StudioOutline)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "$score",
                style = MaterialTheme.typography.labelMedium,
                color = if (score >= 88) AcidLime else Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ScriptTab(
    project: VideoProject,
    isBusy: Boolean,
    onUpdateBeat: (ScriptBeat) -> Unit,
    onAddBeat: () -> Unit,
    onDeleteBeat: (String) -> Unit,
    onRewrite: (RewriteAction) -> Unit,
    onCopy: (String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val fullScript = project.videoPackage.scriptBeats.joinToString("\n\n") {
            "[${it.timeRange} · ${it.beatLabel}]\n${it.spokenLine}"
        }
        SectionHeader(
            title = "Retention-Mapped Script",
            subtitle = "${project.videoPackage.totalWordCount} words · ~${project.videoPackage.estimatedDurationSec}s spoken",
            trailing = {
                CopyIconButton(
                    onClick = { onCopy("Full Script", fullScript) },
                    contentDescription = "Copy full script",
                    tag = "copy_full_script_button"
                )
            }
        )

        // One-tap Rewrite Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RewriteAction.entries.forEach { action ->
                AssistChip(
                    onClick = { if (!isBusy) onRewrite(action) },
                    enabled = !isBusy,
                    label = {
                        Text(
                            action.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = AcidLime,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(containerColor = VioletContainer),
                    border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.5f)),
                    modifier = Modifier.height(48.dp).testTag("rewrite_chip_${action.name}")
                )
            }
        }

        project.videoPackage.scriptBeats.forEach { beat ->
            var textState by remember(beat.id, beat.spokenLine) { mutableStateOf(beat.spokenLine) }
            StudioCard(
                containerColor = CarbonElevated,
                borderColor = when {
                    beat.isSeamlessLoop -> AcidLime.copy(alpha = 0.7f)
                    beat.isPatternInterrupt -> ElectricViolet.copy(alpha = 0.6f)
                    else -> StudioOutline
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = beat.timeRange,
                            style = MaterialTheme.typography.labelMedium,
                            color = AcidLime
                        )
                        Surface(
                            color = if (beat.isSeamlessLoop) LimeContainer else CarbonHighlight,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                if (beat.isSeamlessLoop) {
                                    Icon(Icons.Outlined.Loop, null, tint = AcidLime, modifier = Modifier.size(12.dp))
                                }
                                Text(
                                    text = beat.beatLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (beat.isSeamlessLoop) AcidLime else SoftViolet
                                )
                            }
                        }
                    }
                    CopyIconButton(onClick = { onCopy(beat.beatLabel, textState) })
                    IconButton(onClick = { onDeleteBeat(beat.id) }) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = "Remove beat",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = textState,
                    onValueChange = {
                        textState = it
                        onUpdateBeat(beat.copy(spokenLine = it))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricViolet,
                        unfocusedBorderColor = StudioOutline,
                        focusedContainerColor = ObsidianCanvas.copy(alpha = 0.6f),
                        unfocusedContainerColor = ObsidianCanvas.copy(alpha = 0.45f)
                    )
                )
                if (beat.visualCue.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Visual cue: ${beat.visualCue}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onAddBeat,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, StudioOutline),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("add_script_beat_button")
        ) {
            Icon(Icons.Outlined.Add, null, tint = AcidLime, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Add Script Beat", color = Color.White)
        }
    }
}

@Composable
fun StoryboardTab(
    project: VideoProject,
    onCopy: (String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            title = "Visual & Audio Storyboard",
            subtitle = "Shot-by-shot cues with 9:16 safe zones & AI prompts"
        )
        if (project.videoPackage.storyboard.isEmpty()) {
            EmptyStatePanel(
                title = "No storyboard shots yet",
                tip = "Generate a full video package in Studio to populate AI prompts, safe zones, camera moves, SFX, and BPM."
            )
        } else {
            project.videoPackage.storyboard.forEachIndexed { idx, shot ->
                StudioCard(containerColor = CarbonElevated) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(color = VioletContainer, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = "SHOT ${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftViolet,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Text(shot.timeRange, style = MaterialTheme.typography.labelMedium, color = AcidLime)
                        }
                        CopyIconButton(onClick = { onCopy("AI Prompt", shot.aiPrompt) })
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(shot.visualAction, style = MaterialTheme.typography.titleSmall, color = Color.White)
                    if (shot.spokenLine.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("\"${shot.spokenLine}\"", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = ObsidianCanvas.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("AI IMAGE / VIDEO PROMPT", style = MaterialTheme.typography.labelSmall, color = SoftViolet)
                            Text(shot.aiPrompt, style = MaterialTheme.typography.bodySmall, color = Color.White)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        StoryboardMetaRow("Overlay", "${shot.onScreenText} · ${shot.safeZoneNote}", SignalCyan)
                        StoryboardMetaRow("Camera", shot.cameraMovement, SoftViolet)
                        StoryboardMetaRow("SFX", shot.sfxCue, SignalAmber)
                        StoryboardMetaRow("Music", shot.musicMoodBpm, AcidLime)
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryboardMetaRow(label: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.width(62.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun AbVariantsTab(
    project: VideoProject,
    onCopy: (String, String) -> Unit
) {
    val ab = project.videoPackage.abVariants
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            title = "A/B Test Variants",
            subtitle = "Alternative hooks, mid-video re-hooks & closing CTAs"
        )
        StudioCard(containerColor = CarbonElevated) {
            Text("ALTERNATIVE OPENING HOOKS", style = MaterialTheme.typography.labelSmall, color = AcidLime)
            Spacer(Modifier.height(6.dp))
            if (ab.altHooks.isEmpty()) {
                Text("None generated yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            ab.altHooks.forEach { h ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("\"$h\"", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    CopyIconButton(onClick = { onCopy("Alt Hook", h) })
                }
            }
        }
        StudioCard(containerColor = CarbonElevated) {
            Text("MID-VIDEO RE-HOOKS", style = MaterialTheme.typography.labelSmall, color = SoftViolet)
            Spacer(Modifier.height(6.dp))
            if (ab.midReHooks.isEmpty()) {
                Text("None generated yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            ab.midReHooks.forEach { h ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("\"$h\"", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    CopyIconButton(onClick = { onCopy("Re-Hook", h) })
                }
            }
        }
        val ctas = listOf(
            "Comment Bait CTA" to ab.commentBaitCta,
            "Save Trigger CTA" to ab.saveTriggerCta,
            "Share Trigger CTA" to ab.shareTriggerCta,
            "Follow Hook CTA" to ab.followHookCta
        )
        ctas.forEach { (label, text) ->
            if (text.isNotBlank()) {
                StudioCard(containerColor = CarbonElevated) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = SignalCyan)
                            Spacer(Modifier.height(2.dp))
                            Text(text, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        }
                        CopyIconButton(onClick = { onCopy(label, text) })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PackagingSeoTab(
    project: VideoProject,
    onUpdatePackaging: (PackagingSeo) -> Unit,
    onCopy: (String, String) -> Unit
) {
    val p = project.videoPackage.packaging
    var caption by remember(project.id, p.caption) { mutableStateOf(p.caption) }
    var ytTitle by remember(project.id, p.youtubeTitle) { mutableStateOf(p.youtubeTitle) }
    var coverText by remember(project.id, p.coverText) { mutableStateOf(p.coverText) }
    var pinned by remember(project.id, p.pinnedComment) { mutableStateOf(p.pinnedComment) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(title = "Packaging & SEO", subtitle = "Ready-to-paste copy for ${project.platform.label}")

        StudioCard(containerColor = CarbonElevated) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("COVER TEXT (MAX 4 WORDS)", style = MaterialTheme.typography.labelSmall, color = AcidLime)
                CopyIconButton(onClick = { onCopy("Cover Text", coverText) })
            }
            OutlinedTextField(
                value = coverText,
                onValueChange = {
                    coverText = it
                    onUpdatePackaging(p.copy(coverText = it))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("YOUTUBE SHORTS TITLE", style = MaterialTheme.typography.labelSmall, color = SoftViolet)
                CopyIconButton(onClick = { onCopy("Title", ytTitle) })
            }
            OutlinedTextField(
                value = ytTitle,
                onValueChange = {
                    ytTitle = it
                    onUpdatePackaging(p.copy(youtubeTitle = it))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("CAPTION", style = MaterialTheme.typography.labelSmall, color = SoftViolet)
                CopyIconButton(onClick = { onCopy("Caption", caption) })
            }
            OutlinedTextField(
                value = caption,
                onValueChange = {
                    caption = it
                    onUpdatePackaging(p.copy(caption = it))
                },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("PINNED COMMENT PROMPT", style = MaterialTheme.typography.labelSmall, color = SignalCyan)
                CopyIconButton(onClick = { onCopy("Pinned Comment", pinned) })
            }
            OutlinedTextField(
                value = pinned,
                onValueChange = {
                    pinned = it
                    onUpdatePackaging(p.copy(pinnedComment = it))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )
        }

        val allTags = (p.hashtagsBroad + p.hashtagsNiche + p.hashtagsMicro).joinToString(" ")
        StudioCard(containerColor = CarbonElevated) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("TIERED HASHTAGS", style = MaterialTheme.typography.labelSmall, color = AcidLime)
                CopyIconButton(onClick = { onCopy("Hashtags", allTags) })
            }
            HashtagTierRow("Broad", p.hashtagsBroad, SoftViolet)
            Spacer(Modifier.height(6.dp))
            HashtagTierRow("Niche", p.hashtagsNiche, AcidLime)
            Spacer(Modifier.height(6.dp))
            HashtagTierRow("Micro", p.hashtagsMicro, SignalCyan)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HashtagTierRow(label: String, tags: List<String>, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = color)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (tags.isEmpty()) {
                Text("—", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                tags.forEach { tag ->
                    Surface(
                        color = ObsidianCanvas,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, StudioOutline)
                    ) {
                        Text(tag, style = MaterialTheme.typography.labelMedium, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ViralityAuditTab(
    project: VideoProject,
    isBusy: Boolean,
    onRunAudit: () -> Unit,
    onRewrite: (RewriteAction) -> Unit
) {
    val audit = project.videoPackage.audit
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            title = "Virality Audit & Pre-Check",
            subtitle = "Score pacing, fluff & policy safety before filming"
        )
        if (audit == null) {
            EmptyStatePanel(
                title = "Not audited yet",
                tip = "Run an automated Virality Audit before approving this video for filming.",
                actionLabel = "Run Virality Audit",
                onAction = onRunAudit
            )
            return
        }

        StudioCard(containerColor = CarbonElevated, borderColor = if (audit.overallScore >= 82) AcidLime.copy(alpha = 0.5f) else SignalAmber.copy(alpha = 0.6f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ScoreGaugeRing(score = audit.overallScore, size = 88.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (audit.overallScore >= 80) "READY TO FILM" else "NEEDS TIGHTENING",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (audit.overallScore >= 80) AcidLime else SignalAmber
                    )
                    Text(audit.readyToFilmSummary, style = MaterialTheme.typography.bodySmall, color = Color.White)
                    Text(
                        text = "Emotion: ${audit.primaryEmotion} · Reading: ${audit.readingGradeLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftViolet
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricBarRow("Hook Strength", audit.hookStrength, ElectricViolet)
                MetricBarRow("Retention Pacing", audit.retentionPacing, SignalCyan)
                MetricBarRow("Emotional Trigger (${audit.primaryEmotion})", audit.emotionalTriggerScore, SoftViolet)
                MetricBarRow("Shareability", audit.shareability, ElectricViolet)
                MetricBarRow("Save-Worthiness", audit.saveWorthiness, AcidLime)
            }
        }

        // Fluff Detector
        StudioCard(containerColor = CarbonElevated) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.WarningAmber, null, tint = SignalAmber, modifier = Modifier.size(18.dp))
                Text("FLUFF & JARGON DETECTOR", style = MaterialTheme.typography.labelSmall, color = SignalAmber)
            }
            Spacer(Modifier.height(8.dp))
            if (audit.fluffFlags.isEmpty()) {
                Text("Clean reading level and crisp pacing — no fluff detected.", style = MaterialTheme.typography.bodySmall, color = AcidLime)
            } else {
                audit.fluffFlags.forEach { flag ->
                    Surface(
                        color = AmberContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("\"${flag.excerpt}\"", style = MaterialTheme.typography.labelMedium, color = SignalAmber)
                            Text(flag.issue, style = MaterialTheme.typography.bodySmall, color = Color.White)
                            Text("Fix: ${flag.suggestion}", style = MaterialTheme.typography.bodySmall, color = AcidLime)
                        }
                    }
                }
            }
        }

        // Compliance Checks
        StudioCard(containerColor = CarbonElevated) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.Shield, null, tint = SignalCyan, modifier = Modifier.size(18.dp))
                Text("PLATFORM COMPLIANCE & SAFETY", style = MaterialTheme.typography.labelSmall, color = SignalCyan)
            }
            Spacer(Modifier.height(8.dp))
            audit.complianceFlags.forEach { c ->
                val (bg, fg) = when (c.severity.uppercase()) {
                    "RISK" -> CoralContainer to SignalCoral
                    "WARN" -> AmberContainer to SignalAmber
                    else -> LimeContainer to AcidLime
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
                        Text(c.severity, style = MaterialTheme.typography.labelSmall, color = fg, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(c.category, style = MaterialTheme.typography.labelLarge, color = Color.White)
                        Text(c.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        PrimaryActionButton(
            text = if (isBusy) "Auditing…" else "Re-Run Audit",
            onClick = onRunAudit,
            enabled = !isBusy,
            tag = "rerun_audit_button",
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RewriteAction.entries.forEach { action ->
                OutlinedButton(
                    onClick = { onRewrite(action) },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ElectricViolet),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(action.label, color = Color.White, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
