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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.IdeaItem
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiLoadingSkeletonCard
import com.example.ui.components.CopyIconButton
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioCard
import com.example.ui.theme.AcidLime
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.LimeContainer
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SignalCyan
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.VioletContainer
import com.example.ui.viewmodel.AiStatus
import com.example.ui.viewmodel.ShortFlowUiState
import com.example.util.ExportHelper

private val PILLAR_FILTERS = listOf("All", "Viral Reach", "Authority/Value", "Relatability/Community", "Conversion")

@Composable
fun IdeasScreen(
    state: ShortFlowUiState,
    onGenerateIdeas: (Int, String) -> Unit,
    onReverseEngineer: (String) -> Unit,
    onSendToPipeline: (IdeaItem) -> Unit,
    onDeleteIdea: (String) -> Unit,
    onClearError: () -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var batchCount by remember { mutableIntStateOf(10) }
    var focusTopic by remember { mutableStateOf("") }
    var referenceText by remember { mutableStateOf("") }
    var showReversePanel by remember { mutableStateOf(false) }
    var pillarFilter by remember { mutableStateOf("All") }

    val isBusy = state.aiStatus is AiStatus.Loading
    val filteredIdeas = remember(state.brandIdeas, pillarFilter) {
        if (pillarFilter == "All") state.brandIdeas
        else state.brandIdeas.filter { it.pillar.equals(pillarFilter, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("ideas_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Idea Engine",
                subtitle = "Mapped to ${state.activeBrand?.name ?: "brand"} pillars & trend angles",
                trailing = {
                    OutlinedButton(
                        onClick = { showReversePanel = !showReversePanel },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (showReversePanel) AcidLime else ElectricViolet),
                        modifier = Modifier.height(48.dp).testTag("toggle_reverse_engineer_button")
                    ) {
                        Icon(Icons.Outlined.Psychology, null, tint = AcidLime, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reverse", color = Color.White)
                    }
                }
            )
        }

        // Batch Idea Generator Card
        item {
            StudioCard(containerColor = CarbonElevated, borderColor = ElectricViolet.copy(alpha = 0.4f)) {
                Text("BATCH GENERATE IDEAS", style = MaterialTheme.typography.labelSmall, color = AcidLime)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = focusTopic,
                    onValueChange = { focusTopic = it },
                    placeholder = { Text("Optional focus theme or trend keyword…") },
                    modifier = Modifier.fillMaxWidth().testTag("ideas_focus_input"),
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(10, 20, 30).forEach { count ->
                        FilterChip(
                            selected = batchCount == count,
                            onClick = { batchCount = count },
                            label = { Text("$count", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VioletContainer,
                                selectedLabelColor = AcidLime
                            )
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    PrimaryActionButton(
                        text = if (isBusy) "Working…" else "Generate $batchCount",
                        onClick = { onGenerateIdeas(batchCount, focusTopic) },
                        enabled = !isBusy,
                        accentLime = true,
                        tag = "generate_ideas_button"
                    )
                }
            }
        }

        // Reverse-Engineer Reference Panel
        if (showReversePanel) {
            item {
                StudioCard(containerColor = VioletContainer.copy(alpha = 0.45f), borderColor = ElectricViolet) {
                    Text("REVERSE-ENGINEER VIRAL REFERENCE", style = MaterialTheme.typography.labelSmall, color = AcidLime)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Paste a viral transcript or video summary. The agent extracts hook mechanics, pacing, and emotional triggers, then builds 5 niche variations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = referenceText,
                        onValueChange = { referenceText = it },
                        placeholder = { Text("Paste transcript or summary here…") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth().testTag("reverse_reference_input"),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    PrimaryActionButton(
                        text = if (isBusy) "Analyzing…" else "Extract Mechanics + 5 Variations",
                        onClick = { onReverseEngineer(referenceText) },
                        enabled = !isBusy,
                        tag = "analyze_reference_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Latest Teardown Breakdown
        state.latestTeardown?.let { td ->
            item {
                StudioCard(containerColor = CarbonElevated, borderColor = AcidLime.copy(alpha = 0.6f)) {
                    Text("REFERENCE TEARDOWN", style = MaterialTheme.typography.labelSmall, color = AcidLime)
                    Spacer(Modifier.height(6.dp))
                    TeardownRow("Hook Structure", td.hookStructure)
                    TeardownRow("Pacing Pattern", td.pacingPattern)
                    TeardownRow("Emotional Trigger", td.emotionalTrigger)
                    TeardownRow("Why It Worked", td.whyItWorked)
                }
            }
        }

        when (val status = state.aiStatus) {
            is AiStatus.Loading -> item { AiLoadingSkeletonCard(status.label, status.charsReceived) }
            is AiStatus.Error -> item { AiErrorBanner(status.message, onClearError) }
            AiStatus.Idle -> Unit
        }

        // Pillar Filter Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PILLAR_FILTERS.forEach { pillar ->
                    FilterChip(
                        selected = pillarFilter == pillar,
                        onClick = { pillarFilter = pillar },
                        label = { Text(pillar, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LimeContainer,
                            selectedLabelColor = AcidLime
                        )
                    )
                }
            }
        }

        if (filteredIdeas.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = "No ideas in this pillar yet",
                    tip = "Generate a fresh batch above or switch the pillar filter to All."
                )
            }
        } else {
            items(filteredIdeas, key = { it.id }) { idea ->
                StudioCard(containerColor = CarbonElevated) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                            Surface(color = VioletContainer, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    idea.pillar,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftViolet,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Surface(color = ObsidianCanvas, shape = RoundedCornerShape(6.dp), border = BorderStroke(1.dp, StudioOutline)) {
                                Text(
                                    idea.hookArchetype,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SignalCyan,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                        CopyIconButton(onClick = {
                            ExportHelper.copyToClipboard(context, idea.title, "${idea.title}\n${idea.angle}")
                            onMessage("Idea copied!")
                        })
                        IconButton(onClick = { onDeleteIdea(idea.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, "Delete idea", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(idea.title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(idea.angle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(4.dp))
                    Text("Trend angle: ${idea.trendReason}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { onSendToPipeline(idea) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AcidLime.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("send_idea_pipeline_${idea.id}")
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Send, null, tint = AcidLime, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (idea.linkedProjectId != null) "Open Again in Studio" else "Send to Pipeline",
                            color = AcidLime,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun TeardownRow(label: String, text: String) {
    Column(modifier = Modifier.padding(vertical = 3.dp)) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = SoftViolet)
        Text(text, style = MaterialTheme.typography.bodySmall, color = Color.White)
    }
}
