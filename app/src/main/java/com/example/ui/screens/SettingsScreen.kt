package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.unit.dp
import com.example.data.model.AiModelOption
import com.example.data.model.BrandProfile
import com.example.data.model.EditingStyle
import com.example.data.model.PlatformType
import com.example.ui.components.BrandAvatar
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
import com.example.ui.viewmodel.ShortFlowUiState
import com.example.util.ExportHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: ShortFlowUiState,
    onSelectModel: (AiModelOption) -> Unit,
    onSwitchBrand: (String) -> Unit,
    onSaveBrand: (BrandProfile) -> Unit,
    onDeleteBrand: (String) -> Unit,
    onRemoveRule: (BrandProfile, String) -> Unit,
    onAddRule: (BrandProfile, String) -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var editingBrand by remember { mutableStateOf<BrandProfile?>(null) }
    var isCreatingBrand by remember { mutableStateOf(false) }
    var newRuleText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("settings_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Creator Brain & AI",
                subtitle = "Manage Brand Profiles, learned rules & active Gemini model"
            )
        }

        // Built-in AI Model Settings Panel
        item {
            StudioCard(containerColor = CarbonElevated, borderColor = ElectricViolet.copy(alpha = 0.5f)) {
                val firebaseReady = remember {
                    com.google.firebase.FirebaseApp.getApps(context).isNotEmpty()
                }
                val hasGoogleAppId = remember {
                    context.resources.getIdentifier("google_app_id", "string", context.packageName) != 0
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.VerifiedUser, null, tint = if (firebaseReady) AcidLime else MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                    Column {
                        Text("GEMINI AI ENGINE · v${com.example.BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.labelSmall, color = AcidLime)
                        Text(
                            text = when {
                                firebaseReady -> "Firebase AI Logic connected · No API key required"
                                hasGoogleAppId -> "Config found, FirebaseApp not initialized yet"
                                else -> "Missing google-services.json in this APK build"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (firebaseReady) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                AiModelOption.entries.forEach { option ->
                    val selected = state.userPrefs.selectedModel == option
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) VioletContainer else ObsidianCanvas.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, if (selected) AcidLime else StudioOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectModel(option) }
                            .testTag("model_option_${option.name}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(option.displayName, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                    Surface(
                                        color = if (selected) LimeContainer else CarbonElevated,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(option.badge.uppercase(), style = MaterialTheme.typography.labelSmall, color = if (selected) AcidLime else SoftViolet, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                                Text(option.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (selected) {
                                Icon(Icons.Outlined.CheckCircle, "Selected", tint = AcidLime, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Auto-failover: Transient 429/503/timeout errors safely retry on Gemini 3.5 Flash-Lite.",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftViolet
                )
            }
        }

        // Brand Profiles Section
        item {
            SectionHeader(
                title = "Brand Profiles (${state.brands.size})",
                subtitle = "Tap to activate or edit persona, pillars & banned words",
                trailing = {
                    OutlinedButton(
                        onClick = { isCreatingBrand = true },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AcidLime.copy(alpha = 0.7f)),
                        modifier = Modifier.height(48.dp).testTag("add_brand_button")
                    ) {
                        Icon(Icons.Outlined.Add, null, tint = AcidLime, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("New", color = AcidLime)
                    }
                }
            )
        }

        items(state.brands, key = { it.id }) { brand ->
            val isActive = state.activeBrand?.id == brand.id
            StudioCard(
                containerColor = if (isActive) VioletContainer.copy(alpha = 0.35f) else CarbonElevated,
                borderColor = if (isActive) AcidLime else StudioOutline,
                modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable { onSwitchBrand(brand.id) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BrandAvatar(brand.avatarKey, size = 40.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(brand.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            if (isActive) {
                                Text("ACTIVE", style = MaterialTheme.typography.labelSmall, color = AcidLime)
                            }
                        }
                        Text("${brand.niche} · ${brand.primaryPlatform.label} · ${brand.targetDurationSec}s", style = MaterialTheme.typography.bodySmall, color = SoftViolet)
                    }
                    IconButton(onClick = { editingBrand = brand }) {
                        Icon(Icons.Outlined.Edit, "Edit brand", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { onDeleteBrand(brand.id) }) {
                        Icon(Icons.Outlined.DeleteOutline, "Delete brand", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Pillars: ${brand.pillarViralReach}% Reach · ${brand.pillarAuthority}% Value · ${brand.pillarRelatability}% Community · ${brand.pillarConversion}% Convert",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (brand.bannedWords.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("BANNED:", style = MaterialTheme.typography.labelSmall, color = SignalCyan, modifier = Modifier.padding(top = 3.dp, end = 4.dp))
                        brand.bannedWords.take(5).forEach { word ->
                            Surface(color = ObsidianCanvas, shape = RoundedCornerShape(6.dp)) {
                                Text(word, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                    }
                }
            }
        }

        // Learned Brand Rules from Lab Post-Mortems
        state.activeBrand?.let { active ->
            item {
                StudioCard(containerColor = CarbonElevated) {
                    Text("LEARNED AI RULES · ${active.name.uppercase()}", style = MaterialTheme.typography.labelSmall, color = AcidLime)
                    Spacer(Modifier.height(6.dp))
                    if (active.learnedRules.isEmpty()) {
                        Text("No learned rules yet. Log a video in the Lab tab to auto-extract rules.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        active.learnedRules.forEach { rule ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("• $rule", style = MaterialTheme.typography.bodySmall, color = Color.White, modifier = Modifier.weight(1f))
                                IconButton(onClick = { onRemoveRule(active, rule) }) {
                                    Icon(Icons.Outlined.Close, "Remove rule", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newRuleText,
                            onValueChange = { newRuleText = it },
                            placeholder = { Text("Add a custom rule…") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        PrimaryActionButton(
                            text = "Add",
                            onClick = {
                                onAddRule(active, newRuleText)
                                newRuleText = ""
                            },
                            accentLime = false
                        )
                    }
                }
            }
        }

        // Offline Workspace Export
        item {
            OutlinedButton(
                onClick = {
                    val backup = ExportHelper.workspaceBackupJson(state.brands, state.projects)
                    ExportHelper.shareText(context, "ShortFlow_Backup.json", backup, "application/json")
                    onMessage("Workspace backup ready.")
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, StudioOutline),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("export_workspace_backup_button")
            ) {
                Icon(Icons.Outlined.FileDownload, null, tint = SoftViolet, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Export Workspace JSON Backup", color = Color.White)
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (isCreatingBrand || editingBrand != null) {
        val initial = editingBrand ?: BrandProfile(
            name = "",
            niche = "",
            subNiche = "",
            audiencePersona = "",
            painPoints = ""
        )
        BrandEditorDialog(
            initial = initial,
            isNew = isCreatingBrand,
            onDismiss = {
                isCreatingBrand = false
                editingBrand = null
            },
            onSave = {
                onSaveBrand(it)
                isCreatingBrand = false
                editingBrand = null
            }
        )
    }
}

@Composable
private fun BrandEditorDialog(
    initial: BrandProfile,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (BrandProfile) -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var niche by remember { mutableStateOf(initial.niche) }
    var subNiche by remember { mutableStateOf(initial.subNiche) }
    var audience by remember { mutableStateOf(initial.audiencePersona) }
    var painPoints by remember { mutableStateOf(initial.painPoints) }
    var language by remember { mutableStateOf(initial.languageContext) }
    var voice by remember { mutableStateOf(initial.voiceTone) }
    var cta by remember { mutableStateOf(initial.ctaStyle) }
    var bannedCsv by remember { mutableStateOf(initial.bannedWords.joinToString(", ")) }
    var platform by remember { mutableStateOf(initial.primaryPlatform) }
    var duration by remember { mutableIntStateOf(initial.targetDurationSec) }
    var editingStyle by remember { mutableStateOf(initial.editingStyle) }
    var pReach by remember { mutableFloatStateOf(initial.pillarViralReach.toFloat()) }
    var pAuth by remember { mutableFloatStateOf(initial.pillarAuthority.toFloat()) }
    var pRel by remember { mutableFloatStateOf(initial.pillarRelatability.toFloat()) }
    var pConv by remember { mutableFloatStateOf(initial.pillarConversion.toFloat()) }
    var avatarKey by remember { mutableStateOf(initial.avatarKey) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonElevated,
        title = { Text(if (isNew) "New Brand Profile" else "Edit Brand Profile", color = Color.White) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(name, { name = it }, label = { Text("Brand Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(niche, { niche = it }, label = { Text("Niche") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(subNiche, { subNiche = it }, label = { Text("Sub-niche") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(audience, { audience = it }, label = { Text("Target Audience Persona") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(painPoints, { painPoints = it }, label = { Text("Pain Points") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(language, { language = it }, label = { Text("Language / Cultural Context") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(voice, { voice = it }, label = { Text("Voice / Tone") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(cta, { cta = it }, label = { Text("CTA Style Preference") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(bannedCsv, { bannedCsv = it }, label = { Text("Banned Words (comma separated)") }, modifier = Modifier.fillMaxWidth())

                Text("Avatar Emblem", style = MaterialTheme.typography.labelSmall, color = SoftViolet)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("tech" to "Tech", "fitness" to "Fitness").forEach { (key, label) ->
                        FilterChip(
                            selected = avatarKey == key,
                            onClick = { avatarKey = key },
                            label = { Text(label) }
                        )
                    }
                }

                Text("Primary Platform", style = MaterialTheme.typography.labelSmall, color = SoftViolet)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PlatformType.entries.forEach { p ->
                        FilterChip(
                            selected = platform == p,
                            onClick = { platform = p },
                            label = { Text(p.shortLabel) }
                        )
                    }
                }

                Text("Target Duration", style = MaterialTheme.typography.labelSmall, color = SoftViolet)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(15, 30, 45, 60).forEach { s ->
                        FilterChip(
                            selected = duration == s,
                            onClick = { duration = s },
                            label = { Text("${s}s") }
                        )
                    }
                }

                Text("Editing Style", style = MaterialTheme.typography.labelSmall, color = SoftViolet)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EditingStyle.entries.forEach { st ->
                        FilterChip(
                            selected = editingStyle == st,
                            onClick = { editingStyle = st },
                            label = { Text(st.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Text("Content Pillar Weights (normalized on save)", style = MaterialTheme.typography.labelSmall, color = AcidLime)
                PillarSlider("Viral Reach", pReach) { pReach = it }
                PillarSlider("Authority/Value", pAuth) { pAuth = it }
                PillarSlider("Relatability", pRel) { pRel = it }
                PillarSlider("Conversion", pConv) { pConv = it }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val sum = (pReach + pAuth + pRel + pConv).coerceAtLeast(1f)
                val r = ((pReach / sum) * 100f).toInt()
                val a = ((pAuth / sum) * 100f).toInt()
                val rel = ((pRel / sum) * 100f).toInt()
                val c = (100 - r - a - rel).coerceAtLeast(0)
                val banned = bannedCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
                onSave(
                    initial.copy(
                        name = name.ifBlank { "My Brand" },
                        niche = niche.ifBlank { "Short-form Content" },
                        subNiche = subNiche,
                        audiencePersona = audience,
                        painPoints = painPoints,
                        languageContext = language,
                        voiceTone = voice,
                        ctaStyle = cta,
                        bannedWords = banned,
                        primaryPlatform = platform,
                        targetDurationSec = duration,
                        editingStyle = editingStyle,
                        pillarViralReach = r,
                        pillarAuthority = a,
                        pillarRelatability = rel,
                        pillarConversion = c,
                        avatarKey = avatarKey
                    )
                )
            }) {
                Text("Save Profile", color = AcidLime, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = SoftViolet) }
        }
    )
}

@Composable
private fun PillarSlider(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White)
            Text("${value.toInt()}%", style = MaterialTheme.typography.labelMedium, color = AcidLime)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..80f,
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(thumbColor = AcidLime, activeTrackColor = ElectricViolet)
        )
    }
}
