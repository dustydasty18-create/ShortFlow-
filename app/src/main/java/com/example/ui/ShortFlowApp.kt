package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewKanban
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ViewKanban
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.BrandAvatar
import com.example.ui.components.BrandSwitcherPill
import com.example.ui.components.TeleprompterOverlay
import com.example.ui.screens.IdeasScreen
import com.example.ui.screens.LabScreen
import com.example.ui.screens.PipelineScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.AcidLime
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.VioletContainer
import com.example.ui.viewmodel.NavTab
import com.example.ui.viewmodel.ShortFlowViewModel

private data class NavItemSpec(
    val tab: NavTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NAV_ITEMS = listOf(
    NavItemSpec(NavTab.STUDIO, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavItemSpec(NavTab.IDEAS, Icons.Filled.Lightbulb, Icons.Outlined.Lightbulb),
    NavItemSpec(NavTab.PIPELINE, Icons.Filled.ViewKanban, Icons.Outlined.ViewKanban),
    NavItemSpec(NavTab.LAB, Icons.Filled.Biotech, Icons.Outlined.Biotech),
    NavItemSpec(NavTab.SETTINGS, Icons.Filled.Settings, Icons.Outlined.Settings)
)

@Composable
fun ShortFlowApp(viewModel: ShortFlowViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showBrandPicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    BackHandler(enabled = state.isTeleprompterOpen || state.currentTab != NavTab.STUDIO) {
        if (state.isTeleprompterOpen) {
            viewModel.setTeleprompterOpen(false)
        } else {
            viewModel.selectTab(NavTab.STUDIO)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianCanvas)
    ) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianCanvas,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianCanvas)
                        .statusBarsPadding()
                        .displayCutoutPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "ShortFlow",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "AI",
                            style = MaterialTheme.typography.headlineMedium,
                            color = AcidLime,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    BrandSwitcherPill(
                        brand = state.activeBrand,
                        onClick = { showBrandPicker = true }
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = CarbonSurface,
                        tonalElevation = 0.dp
                    ) {
                        NAV_ITEMS.forEach { item ->
                            val selected = state.currentTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        item.tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = AcidLime,
                                    selectedTextColor = AcidLime,
                                    indicatorColor = VioletContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = CarbonSurface
                    ) {
                        NAV_ITEMS.forEach { item ->
                            val selected = state.currentTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.tab.label
                                    )
                                },
                                label = { Text(item.tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = AcidLime,
                                    selectedTextColor = AcidLime,
                                    indicatorColor = VioletContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
                        when (state.currentTab) {
                            NavTab.STUDIO -> StudioScreen(
                                state = state,
                                onQuickGenerate = viewModel::quickGeneratePackage,
                                onSelectProject = viewModel::selectProject,
                                onRegenerateHooks = viewModel::regenerateHooks,
                                onSelectHook = viewModel::selectActiveHook,
                                onUpdateBeat = viewModel::updateScriptBeat,
                                onAddBeat = viewModel::addScriptBeat,
                                onDeleteBeat = viewModel::deleteScriptBeat,
                                onRewrite = viewModel::runRewrite,
                                onRunAudit = viewModel::runViralityAudit,
                                onOpenTeleprompter = { viewModel.setTeleprompterOpen(true) },
                                onClearError = viewModel::clearAiError,
                                onCopyMessage = viewModel::emitMessage,
                                onUpdatePackaging = viewModel::updatePackaging
                            )
                            NavTab.IDEAS -> IdeasScreen(
                                state = state,
                                onGenerateIdeas = viewModel::generateIdeas,
                                onReverseEngineer = viewModel::reverseEngineerReference,
                                onSendToPipeline = { idea -> viewModel.sendIdeaToPipeline(idea, openInStudio = true) },
                                onDeleteIdea = viewModel::deleteIdea,
                                onClearError = viewModel::clearAiError,
                                onMessage = viewModel::emitMessage
                            )
                            NavTab.PIPELINE -> PipelineScreen(
                                state = state,
                                onOpenInStudio = viewModel::openProjectInStudio,
                                onMoveStage = viewModel::moveProjectStage,
                                onTogglePosted = viewModel::toggleProjectPosted,
                                onUpdateSchedule = viewModel::updateProjectSchedule,
                                onDeleteProject = viewModel::deleteProject,
                                onRunAuditAndOpen = { projId ->
                                    viewModel.openProjectInStudio(projId)
                                    viewModel.runViralityAudit()
                                },
                                onMessage = viewModel::emitMessage
                            )
                            NavTab.LAB -> LabScreen(
                                state = state,
                                onDiagnose = viewModel::logAndDiagnosePostMortem,
                                onApplyRule = viewModel::applyRuleToBrand,
                                onDeleteLog = viewModel::deletePostMortem,
                                onClearError = viewModel::clearAiError
                            )
                            NavTab.SETTINGS -> SettingsScreen(
                                state = state,
                                onSelectModel = viewModel::setSelectedModel,
                                onSwitchBrand = viewModel::switchBrand,
                                onSaveBrand = viewModel::saveBrand,
                                onDeleteBrand = viewModel::deleteBrand,
                                onRemoveRule = viewModel::removeLearnedRule,
                                onAddRule = viewModel::addManualRule,
                                onMessage = viewModel::emitMessage
                            )
                        }
                    }
                }
            }
        }

        // Full-screen Teleprompter Overlay
        val activeProject = state.selectedProject
        AnimatedVisibility(
            visible = state.isTeleprompterOpen && activeProject != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            if (activeProject != null) {
                TeleprompterOverlay(
                    project = activeProject,
                    initialSpeed = state.userPrefs.teleprompterSpeed,
                    initialFontSp = state.userPrefs.teleprompterFontSp,
                    initialMirror = state.userPrefs.teleprompterMirror,
                    onSettingsChanged = viewModel::updateTeleprompterSettings,
                    onClose = { viewModel.setTeleprompterOpen(false) }
                )
            }
        }

        // Brand Picker Modal
        if (showBrandPicker) {
            AlertDialog(
                onDismissRequest = { showBrandPicker = false },
                containerColor = CarbonElevated,
                title = { Text("Switch Creator Brain", color = Color.White) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.brands.forEach { b ->
                            val selected = b.id == state.activeBrand?.id
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) VioletContainer else ObsidianCanvas,
                                border = BorderStroke(1.dp, if (selected) AcidLime else StudioOutline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        viewModel.switchBrand(b.id)
                                        showBrandPicker = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    BrandAvatar(b.avatarKey, size = 34.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(b.name, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                        Text("${b.niche} · ${b.learnedRules.size} rules", style = MaterialTheme.typography.labelSmall, color = SoftViolet)
                                    }
                                    if (selected) {
                                        Icon(Icons.Outlined.CheckCircle, "Active", tint = AcidLime)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        showBrandPicker = false
                        viewModel.selectTab(NavTab.SETTINGS)
                    }) {
                        Text("Manage Brands", color = ElectricViolet, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showBrandPicker = false }) {
                        Text("Close", color = SoftViolet)
                    }
                }
            )
        }
    }
}
