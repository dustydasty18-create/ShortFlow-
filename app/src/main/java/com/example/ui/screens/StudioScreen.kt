package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PlatformType
import com.example.data.model.RewriteAction
import com.example.data.model.ScriptBeat
import com.example.data.model.VideoProject
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiLoadingSkeletonCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PlatformBadge
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.ScoreBadge
import com.example.ui.components.StudioCard
import com.example.ui.theme.AcidLime
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonHighlight
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.LimeContainer
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.VioletContainer
import com.example.ui.viewmodel.AiStatus
import com.example.ui.viewmodel.ShortFlowUiState
import com.example.util.ExportHelper

private val STUDIO_SUBTABS = listOf(
    "Hooks",
    "Script",
    "Storyboard",
    "A/B Test",
    "SEO",
    "Audit"
)

@Composable
fun StudioScreen(
    state: ShortFlowUiState,
    onQuickGenerate: (String, PlatformType, Int) -> Unit,
    onSelectProject: (String) -> Unit,
    onRegenerateHooks: () -> Unit,
    onSelectHook: (VideoProject, String) -> Unit,
    onUpdateBeat: (VideoProject, ScriptBeat) -> Unit,
    onAddBeat: (VideoProject) -> Unit,
    onDeleteBeat: (VideoProject, String) -> Unit,
    onRewrite: (RewriteAction) -> Unit,
    onRunAudit: () -> Unit,
    onOpenTeleprompter: () -> Unit,
    onClearError: () -> Unit,
    onCopyMessage: (String) -> Unit,
    onUpdatePackaging: (VideoProject, com.example.data.model.PackagingSeo) -> Unit
) {
    val context = LocalContext.current
    var topicInput by remember { mutableStateOf("") }
    var isAdvancedMode by remember { mutableStateOf(false) }
    var selectedPlatform by remember(state.activeBrand?.id) {
        mutableStateOf(state.activeBrand?.primaryPlatform ?: PlatformType.REELS)
    }
    var selectedDuration by remember(state.activeBrand?.id) {
        mutableIntStateOf(state.activeBrand?.targetDurationSec ?: 30)
    }
    var activeSubTab by remember { mutableIntStateOf(1) } // Default to Retention Script for wow factor
    var showExportMenu by remember { mutableStateOf(false) }

    val project = state.selectedProject
    val isBusy = state.aiStatus is AiStatus.Loading

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("studio_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Quick Generate / Advanced Studio Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = CarbonSurface,
                border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.4f))
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_studio_hero),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = 0.35f,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        ObsidianCanvas.copy(alpha = 0.55f),
                                        CarbonSurface.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isAdvancedMode) "ADVANCED STUDIO" else "QUICK GENERATE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AcidLime
                                )
                                Text(
                                    text = "Turn any idea into a viral shoot kit",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isAdvancedMode) VioletContainer else CarbonElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (isAdvancedMode) ElectricViolet else StudioOutline
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { isAdvancedMode = !isAdvancedMode }
                                    .testTag("studio_mode_toggle")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Tune,
                                        contentDescription = "Toggle mode",
                                        tint = if (isAdvancedMode) AcidLime else SoftViolet,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isAdvancedMode) "Advanced" else "Quick",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = topicInput,
                            onValueChange = { topicInput = it },
                            placeholder = {
                                Text(
                                    "e.g. \"3 iPhone mic hacks that cut echo in half\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("studio_topic_input"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AcidLime,
                                unfocusedBorderColor = StudioOutline,
                                focusedContainerColor = ObsidianCanvas.copy(alpha = 0.7f),
                                unfocusedContainerColor = ObsidianCanvas.copy(alpha = 0.6f)
                            )
                        )

                        if (isAdvancedMode) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PlatformType.entries.forEach { plat ->
                                    FilterChip(
                                        selected = selectedPlatform == plat,
                                        onClick = { selectedPlatform = plat },
                                        label = { Text(plat.label, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = VioletContainer,
                                            selectedLabelColor = AcidLime
                                        )
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(15, 30, 45, 60).forEach { sec ->
                                    FilterChip(
                                        selected = selectedDuration == sec,
                                        onClick = { selectedDuration = sec },
                                        label = { Text("${sec}s", style = MaterialTheme.typography.labelMedium) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = LimeContainer,
                                            selectedLabelColor = AcidLime
                                        )
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PrimaryActionButton(
                                text = if (isBusy) "Generating…" else "Generate Package",
                                onClick = {
                                    val submitted = topicInput.trim()
                                    onQuickGenerate(submitted, selectedPlatform, selectedDuration)
                                    if (submitted.isNotBlank()) topicInput = ""
                                },
                                enabled = !isBusy,
                                accentLime = true,
                                tag = "quick_generate_button",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Text(
                            text = "Model: ${state.userPrefs.selectedModel.displayName} · Auto-applies ${state.activeBrand?.learnedRules?.size ?: 0} brand rule(s)",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftViolet
                        )
                    }
                }
            }
        }

        // Loading / Error banners
        when (val status = state.aiStatus) {
            is AiStatus.Loading -> item {
                AiLoadingSkeletonCard(label = status.label, charsReceived = status.charsReceived)
            }
            is AiStatus.Error -> item {
                AiErrorBanner(message = status.message, onDismiss = onClearError)
            }
            AiStatus.Idle -> Unit
        }

        // Project Selector Strip
        if (state.projects.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.projects.forEach { proj ->
                        val active = proj.id == project?.id
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) VioletContainer else CarbonElevated,
                            border = BorderStroke(
                                1.dp,
                                if (active) ElectricViolet else StudioOutline
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectProject(proj.id) }
                                .testTag("studio_project_chip_${proj.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PlatformBadge(proj.platform)
                                Text(
                                    text = proj.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(148.dp)
                                )
                                proj.videoPackage.audit?.let {
                                    ScoreBadge(score = it.overallScore)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (project == null) {
            item {
                EmptyStatePanel(
                    title = "No project selected",
                    tip = "Type a rough idea above and tap Generate Package to create your first viral shoot kit."
                )
            }
        } else {
            // Active Project Header + Teleprompter + Export Actions
            item {
                StudioCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PlatformBadge(project.platform)
                                Surface(
                                    color = CarbonHighlight,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = project.stage.label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftViolet,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "${project.videoPackage.totalWordCount}w · ~${project.videoPackage.estimatedDurationSec}s / ${project.targetDurationSec}s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (project.videoPackage.estimatedDurationSec <= project.targetDurationSec + 5)
                                        AcidLime else MaterialTheme.colorScheme.error
                                )
                            }
                            Text(
                                text = project.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { showExportMenu = true },
                                modifier = Modifier.testTag("studio_export_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.FileDownload,
                                    contentDescription = "Export package",
                                    tint = AcidLime
                                )
                            }
                            DropdownMenu(
                                expanded = showExportMenu,
                                onDismissRequest = { showExportMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Share Markdown Brief") },
                                    onClick = {
                                        showExportMenu = false
                                        val md = ExportHelper.projectToMarkdown(project, state.activeBrand)
                                        ExportHelper.shareText(context, project.title, md, "text/markdown")
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Copy Markdown Brief") },
                                    onClick = {
                                        showExportMenu = false
                                        val md = ExportHelper.projectToMarkdown(project, state.activeBrand)
                                        ExportHelper.copyToClipboard(context, project.title, md)
                                        onCopyMessage("Markdown brief copied!")
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Share JSON Package") },
                                    onClick = {
                                        showExportMenu = false
                                        val json = ExportHelper.projectToJson(project)
                                        ExportHelper.shareText(context, "${project.title}.json", json, "application/json")
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenTeleprompter,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AcidLime.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_teleprompter_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PlayCircleOutline,
                                contentDescription = null,
                                tint = AcidLime,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Teleprompter", color = AcidLime, fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = onRunAudit,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ElectricViolet),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("studio_run_audit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = SoftViolet,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = project.videoPackage.audit?.let { "Audit ${it.overallScore}" } ?: "Run Audit",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // 6 Editable Sub-Tabs
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    STUDIO_SUBTABS.forEachIndexed { idx, label ->
                        val selected = activeSubTab == idx
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) AcidLime else CarbonElevated,
                            border = BorderStroke(1.dp, if (selected) AcidLime else StudioOutline),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { activeSubTab = idx }
                                .testTag("studio_subtab_$label")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) ObsidianCanvas else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            // Sub-tab Content
            item {
                when (activeSubTab) {
                    0 -> HookLabTab(
                        project = project,
                        isBusy = isBusy,
                        onSelectHook = { hookId -> onSelectHook(project, hookId) },
                        onRegenerateHooks = onRegenerateHooks,
                        onCopy = { label, text ->
                            ExportHelper.copyToClipboard(context, label, text)
                            onCopyMessage("$label copied!")
                        }
                    )
                    1 -> ScriptTab(
                        project = project,
                        isBusy = isBusy,
                        onUpdateBeat = { onUpdateBeat(project, it) },
                        onAddBeat = { onAddBeat(project) },
                        onDeleteBeat = { onDeleteBeat(project, it) },
                        onRewrite = onRewrite,
                        onCopy = { label, text ->
                            ExportHelper.copyToClipboard(context, label, text)
                            onCopyMessage("$label copied!")
                        }
                    )
                    2 -> StoryboardTab(
                        project = project,
                        onCopy = { label, text ->
                            ExportHelper.copyToClipboard(context, label, text)
                            onCopyMessage("$label copied!")
                        }
                    )
                    3 -> AbVariantsTab(
                        project = project,
                        onCopy = { label, text ->
                            ExportHelper.copyToClipboard(context, label, text)
                            onCopyMessage("$label copied!")
                        }
                    )
                    4 -> PackagingSeoTab(
                        project = project,
                        onUpdatePackaging = { onUpdatePackaging(project, it) },
                        onCopy = { label, text ->
                            ExportHelper.copyToClipboard(context, label, text)
                            onCopyMessage("$label copied!")
                        }
                    )
                    else -> ViralityAuditTab(
                        project = project,
                        isBusy = isBusy,
                        onRunAudit = onRunAudit,
                        onRewrite = onRewrite
                    )
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}
