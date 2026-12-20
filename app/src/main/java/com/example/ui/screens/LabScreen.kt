package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.PlatformType
import com.example.data.model.PostMortemLog
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiLoadingSkeletonCard
import com.example.ui.components.PlatformBadge
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioCard
import com.example.ui.theme.AcidLime
import com.example.ui.theme.CarbonElevated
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
import com.example.ui.viewmodel.AiStatus
import com.example.ui.viewmodel.ShortFlowUiState

@Composable
fun LabScreen(
    state: ShortFlowUiState,
    onDiagnose: (
        projectId: String?,
        projectTitle: String,
        platform: PlatformType,
        views: Long,
        avgWatchSec: Float,
        percentViewed: Float,
        hold3sPercent: Float,
        likes: Long,
        comments: Long,
        saves: Long,
        shares: Long
    ) -> Unit,
    onApplyRule: (PostMortemLog) -> Unit,
    onDeleteLog: (String) -> Unit,
    onClearError: () -> Unit
) {
    var title by remember(state.selectedProject?.id) {
        mutableStateOf(state.selectedProject?.title ?: "")
    }
    var platform by remember(state.activeBrand?.id) {
        mutableStateOf(state.activeBrand?.primaryPlatform ?: PlatformType.REELS)
    }
    var views by remember { mutableStateOf("12500") }
    var avgWatch by remember { mutableStateOf("18.4") }
    var pctViewed by remember { mutableStateOf("62") }
    var hold3s by remember { mutableStateOf("58") }
    var likes by remember { mutableStateOf("640") }
    var comments by remember { mutableStateOf("38") }
    var saves by remember { mutableStateOf("190") }
    var shares by remember { mutableStateOf("42") }

    val isBusy = state.aiStatus is AiStatus.Loading

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("lab_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Performance Lab",
                subtitle = "Log real metrics → AI diagnoses bottlenecks & upgrades your Brand Brain"
            )
        }

        // Quick Stats Logger Card
        item {
            StudioCard(containerColor = CarbonElevated, borderColor = ElectricViolet.copy(alpha = 0.45f)) {
                Text("LOG PUBLISHED POST-MORTEM", style = MaterialTheme.typography.labelSmall, color = AcidLime)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Video Title") },
                    modifier = Modifier.fillMaxWidth().testTag("lab_title_input"),
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlatformType.entries.forEach { p ->
                        FilterChip(
                            selected = platform == p,
                            onClick = { platform = p },
                            label = { Text(p.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VioletContainer,
                                selectedLabelColor = AcidLime
                            )
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("Views", views, { views = it }, Modifier.weight(1f))
                    NumField("3s Hold %", hold3s, { hold3s = it }, Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("Avg Watch (s)", avgWatch, { avgWatch = it }, Modifier.weight(1f))
                    NumField("% Viewed", pctViewed, { pctViewed = it }, Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("Likes", likes, { likes = it }, Modifier.weight(1f))
                    NumField("Comments", comments, { comments = it }, Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("Saves", saves, { saves = it }, Modifier.weight(1f))
                    NumField("Shares", shares, { shares = it }, Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                PrimaryActionButton(
                    text = if (isBusy) "Diagnosing…" else "Diagnose Bottleneck + Extract Rule",
                    onClick = {
                        onDiagnose(
                            state.selectedProject?.id,
                            title,
                            platform,
                            views.toLongOrNull() ?: 0L,
                            avgWatch.toFloatOrNull() ?: 0f,
                            pctViewed.toFloatOrNull() ?: 0f,
                            hold3s.toFloatOrNull() ?: 0f,
                            likes.toLongOrNull() ?: 0L,
                            comments.toLongOrNull() ?: 0L,
                            saves.toLongOrNull() ?: 0L,
                            shares.toLongOrNull() ?: 0L
                        )
                    },
                    enabled = !isBusy,
                    accentLime = true,
                    tag = "lab_diagnose_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        when (val status = state.aiStatus) {
            is AiStatus.Loading -> item { AiLoadingSkeletonCard(status.label, status.charsReceived) }
            is AiStatus.Error -> item { AiErrorBanner(status.message, onClearError) }
            AiStatus.Idle -> Unit
        }

        item {
            SectionHeader(title = "Diagnosis History", subtitle = "${state.postMortems.size} logged videos")
        }

        items(state.postMortems, key = { it.id }) { log ->
            StudioCard(containerColor = CarbonElevated, borderColor = StudioOutline) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        PlatformBadge(log.platform)
                        Text(log.projectTitle, style = MaterialTheme.typography.titleSmall, color = Color.White)
                    }
                    IconButton(onClick = { onDeleteLog(log.id) }) {
                        Icon(Icons.Outlined.DeleteOutline, "Delete log", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiChip("Views", formatCompact(log.views), Color.White, Modifier.weight(1f))
                    KpiChip("3s Hold", "${log.threeSecHoldPercent.toInt()}%", if (log.threeSecHoldPercent >= 68f) AcidLime else SignalCoral, Modifier.weight(1f))
                    KpiChip("Viewed", "${log.percentViewed.toInt()}%", if (log.percentViewed >= 70f) AcidLime else SignalAmber, Modifier.weight(1f))
                    KpiChip("Save %", String.format("%.1f%%", log.saveRate), SignalCyan, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Surface(color = CoralContainer.copy(alpha = 0.6f), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = "BOTTLENECK: ${log.primaryBottleneck}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SignalCoral,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(log.diagnosisSummary, style = MaterialTheme.typography.bodySmall, color = Color.White)
                if (log.actionSteps.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    log.actionSteps.forEach { step ->
                        Text("• $step", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (log.extractedBrandRule.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = if (log.ruleSavedToProfile) LimeContainer.copy(alpha = 0.5f) else VioletContainer.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (log.ruleSavedToProfile) AcidLime else ElectricViolet)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    imageVector = if (log.ruleSavedToProfile) Icons.Outlined.BookmarkAdded else Icons.Outlined.Lightbulb,
                                    contentDescription = null,
                                    tint = AcidLime,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (log.ruleSavedToProfile) "SAVED TO BRAND BRAIN" else "EXTRACTED BRAND RULE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AcidLime
                                )
                            }
                            Text("\"${log.extractedBrandRule}\"", style = MaterialTheme.typography.bodySmall, color = Color.White)
                            if (!log.ruleSavedToProfile) {
                                PrimaryActionButton(
                                    text = "Save Rule to Brand Profile",
                                    onClick = { onApplyRule(log) },
                                    accentLime = true,
                                    tag = "apply_rule_${log.id}",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun NumField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    )
}

@Composable
private fun KpiChip(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = ObsidianCanvas.copy(alpha = 0.7f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, StudioOutline)
    ) {
        Column(modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelMedium, color = valueColor, fontWeight = FontWeight.Bold)
        }
    }
}

private fun formatCompact(n: Long): String = when {
    n >= 1_000_000 -> String.format("%.1fM", n / 1_000_000f)
    n >= 1_000 -> String.format("%.1fK", n / 1_000f)
    else -> n.toString()
}
