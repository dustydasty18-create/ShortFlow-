package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.ViewKanban
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.PipelineStage
import com.example.data.model.VideoProject
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PlatformBadge
import com.example.ui.components.ScoreBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioCard
import com.example.ui.theme.AcidLime
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.LimeContainer
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.VioletContainer
import com.example.ui.viewmodel.ShortFlowUiState
import com.example.util.ExportHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun PipelineScreen(
    state: ShortFlowUiState,
    onOpenInStudio: (String) -> Unit,
    onMoveStage: (VideoProject, PipelineStage) -> Unit,
    onTogglePosted: (VideoProject) -> Unit,
    onUpdateSchedule: (VideoProject, Long) -> Unit,
    onDeleteProject: (String) -> Unit,
    onRunAuditAndOpen: (String) -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var isCalendarView by remember { mutableStateOf(false) }
    var stageFilter by remember { mutableStateOf<PipelineStage?>(null) }
    var calendarRangeDays by remember { mutableIntStateOf(7) }
    var pendingAuditGateProject by remember { mutableStateOf<VideoProject?>(null) }

    val brandsById = remember(state.brands) { state.brands.associateBy { it.id } }
    val filteredProjects = remember(state.projects, stageFilter) {
        if (stageFilter == null) state.projects
        else state.projects.filter { it.stage == stageFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("pipeline_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Pipeline & Schedule",
                subtitle = "${state.projects.size} videos across 7 production stages",
                trailing = {
                    OutlinedButton(
                        onClick = {
                            val csv = ExportHelper.projectsToCsv(state.projects, brandsById)
                            ExportHelper.shareText(context, "ShortFlow_Schedule.csv", csv, "text/csv")
                            onMessage("Exported batch CSV schedule.")
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AcidLime.copy(alpha = 0.6f)),
                        modifier = Modifier.height(48.dp).testTag("export_csv_button")
                    ) {
                        Icon(Icons.Outlined.FileDownload, null, tint = AcidLime, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("CSV", color = AcidLime, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // View Mode Switcher (Kanban vs Batch Calendar)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (!isCalendarView) VioletContainer else CarbonElevated,
                    border = BorderStroke(1.dp, if (!isCalendarView) ElectricViolet else StudioOutline),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { isCalendarView = false }
                        .testTag("pipeline_kanban_toggle")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.ViewKanban, null, tint = if (!isCalendarView) AcidLime else SoftViolet, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Kanban", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCalendarView) VioletContainer else CarbonElevated,
                    border = BorderStroke(1.dp, if (isCalendarView) ElectricViolet else StudioOutline),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { isCalendarView = true }
                        .testTag("pipeline_calendar_toggle")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.CalendarMonth, null, tint = if (isCalendarView) AcidLime else SoftViolet, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("7/30d Plan", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }
        }

        if (!isCalendarView) {
            // Stage Filter Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = stageFilter == null,
                        onClick = { stageFilter = null },
                        label = { Text("All (${state.projects.size})", style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LimeContainer,
                            selectedLabelColor = AcidLime
                        )
                    )
                    PipelineStage.entries.forEach { st ->
                        val count = state.projects.count { it.stage == st }
                        FilterChip(
                            selected = stageFilter == st,
                            onClick = { stageFilter = st },
                            label = { Text("${st.label} ($count)", style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VioletContainer,
                                selectedLabelColor = AcidLime
                            )
                        )
                    }
                }
            }

            if (filteredProjects.isEmpty()) {
                item {
                    EmptyStatePanel(
                        title = "No videos in this stage",
                        tip = "Promote an idea from the Ideas tab or generate a video package in Studio."
                    )
                }
            } else {
                items(filteredProjects, key = { it.id }) { proj ->
                    PipelineCard(
                        project = proj,
                        brandName = brandsById[proj.brandId]?.name ?: "Brand",
                        onOpenInStudio = { onOpenInStudio(proj.id) },
                        onRequestStageMove = { target ->
                            if (target == PipelineStage.APPROVED && proj.videoPackage.audit == null) {
                                pendingAuditGateProject = proj
                            } else {
                                onMoveStage(proj, target)
                            }
                        },
                        onDelete = { onDeleteProject(proj.id) }
                    )
                }
            }
        } else {
            // 7-day / 30-day Batch Calendar List
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(7, 30).forEach { days ->
                        FilterChip(
                            selected = calendarRangeDays == days,
                            onClick = { calendarRangeDays = days },
                            label = { Text("Next $days Days", style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LimeContainer,
                                selectedLabelColor = AcidLime
                            )
                        )
                    }
                }
            }

            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
            val startOfToday = cal.timeInMillis
            val df = SimpleDateFormat("EEE, MMM d", Locale.US)

            val dayBuckets = (0 until calendarRangeDays).map { offset ->
                val dayStart = startOfToday + offset * TimeUnit.DAYS.toMillis(1)
                val dayEnd = dayStart + TimeUnit.DAYS.toMillis(1)
                val items = state.projects.filter { p ->
                    val s = p.scheduledDateMillis ?: return@filter false
                    s in dayStart until dayEnd
                }
                Triple(dayStart, df.format(Date(dayStart)), items)
            }

            items(dayBuckets, key = { it.first }) { (dayMillis, label, dayProjects) ->
                StudioCard(
                    containerColor = if (dayProjects.isNotEmpty()) CarbonElevated else ObsidianCanvas,
                    borderColor = if (dayProjects.isNotEmpty()) ElectricViolet.copy(alpha = 0.5f) else StudioOutline
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (dayMillis == startOfToday) "TODAY · $label" else label.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (dayProjects.isNotEmpty()) AcidLime else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${dayProjects.size} scheduled",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftViolet
                        )
                    }
                    if (dayProjects.isEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        val unscheduled = state.projects.firstOrNull { it.scheduledDateMillis == null }
                        if (unscheduled != null) {
                            TextButton(onClick = { onUpdateSchedule(unscheduled, dayMillis) }) {
                                Text("+ Schedule \"${unscheduled.title.take(24)}\"", color = SoftViolet, style = MaterialTheme.typography.labelSmall)
                            }
                        } else {
                            Text("Open posting slot", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        Spacer(Modifier.height(6.dp))
                        dayProjects.forEach { proj ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenInStudio(proj.id) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = proj.isPostedComplete,
                                    onCheckedChange = { onTogglePosted(proj) },
                                    colors = CheckboxDefaults.colors(checkedColor = AcidLime, checkmarkColor = ObsidianCanvas)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = proj.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                        textDecoration = if (proj.isPostedComplete) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Text(
                                        text = "${proj.stage.label} · ${proj.targetDurationSec}s",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                PlatformBadge(proj.platform)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    pendingAuditGateProject?.let { proj ->
        AlertDialog(
            onDismissRequest = { pendingAuditGateProject = null },
            containerColor = CarbonElevated,
            title = { Text("Audit Before Approving?", color = Color.White) },
            text = {
                Text(
                    "\"${proj.title}\" hasn't passed a Virality Audit yet. Running the audit checks retention pacing, fluff, and banned words before filming.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingAuditGateProject = null
                    onRunAuditAndOpen(proj.id)
                }) {
                    Text("Audit in Studio", color = AcidLime, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingAuditGateProject = null
                    onMoveStage(proj, PipelineStage.APPROVED)
                }) {
                    Text("Approve Anyway", color = SignalAmber)
                }
            }
        )
    }
}

@Composable
private fun PipelineCard(
    project: VideoProject,
    brandName: String,
    onOpenInStudio: () -> Unit,
    onRequestStageMove: (PipelineStage) -> Unit,
    onDelete: () -> Unit
) {
    var showStageMenu by remember { mutableStateOf(false) }
    val df = remember { SimpleDateFormat("MMM d", Locale.US) }

    StudioCard(
        containerColor = CarbonElevated,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenInStudio)
            .testTag("pipeline_card_${project.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlatformBadge(project.platform)
                Text(brandName, style = MaterialTheme.typography.labelSmall, color = SoftViolet)
                project.scheduledDateMillis?.let {
                    Text("· ${df.format(Date(it))}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            project.videoPackage.audit?.let { ScoreBadge(score = it.overallScore) }
        }
        Spacer(Modifier.height(6.dp))
        Text(project.title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.SemiBold)
        if (project.topicBrief.isNotBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(project.topicBrief, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box {
                Surface(
                    color = VioletContainer,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showStageMenu = true }
                        .testTag("stage_dropdown_${project.id}")
                ) {
                    Text(
                        text = "${project.stage.label} ▾",
                        style = MaterialTheme.typography.labelMedium,
                        color = AcidLime,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
                DropdownMenu(
                    expanded = showStageMenu,
                    onDismissRequest = { showStageMenu = false }
                ) {
                    PipelineStage.entries.forEach { st ->
                        DropdownMenuItem(
                            text = { Text(st.label) },
                            onClick = {
                                showStageMenu = false
                                onRequestStageMove(st)
                            }
                        )
                    }
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.DeleteOutline, "Delete project", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }
    }
}
