package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiAgentRepository
import com.example.data.local.AppPreferences
import com.example.data.local.ShortFlowDatabase
import com.example.data.local.ShortFlowRepository
import com.example.data.local.UserPrefs
import com.example.data.model.AiModelOption
import com.example.data.model.BrandProfile
import com.example.data.model.HookOption
import com.example.data.model.IdeaItem
import com.example.data.model.PackagingSeo
import com.example.data.model.PipelineStage
import com.example.data.model.PlatformType
import com.example.data.model.PostMortemLog
import com.example.data.model.ReferenceTeardown
import com.example.data.model.RewriteAction
import com.example.data.model.ScriptBeat
import com.example.data.model.VideoProject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "ShortFlowViewModel"

enum class NavTab(val label: String) {
    STUDIO("Studio"),
    IDEAS("Ideas"),
    PIPELINE("Pipeline"),
    LAB("Lab"),
    SETTINGS("Settings")
}

sealed interface AiStatus {
    data object Idle : AiStatus
    data class Loading(val label: String, val charsReceived: Int = 0) : AiStatus
    data class Error(val message: String) : AiStatus
}

data class ShortFlowUiState(
    val brands: List<BrandProfile> = emptyList(),
    val activeBrand: BrandProfile? = null,
    val ideas: List<IdeaItem> = emptyList(),
    val projects: List<VideoProject> = emptyList(),
    val selectedProjectId: String? = null,
    val postMortems: List<PostMortemLog> = emptyList(),
    val userPrefs: UserPrefs = UserPrefs(),
    val currentTab: NavTab = NavTab.STUDIO,
    val aiStatus: AiStatus = AiStatus.Idle,
    val latestTeardown: ReferenceTeardown? = null,
    val isTeleprompterOpen: Boolean = false,
    val isLoaded: Boolean = false
) {
    val selectedProject: VideoProject?
        get() = projects.firstOrNull { it.id == selectedProjectId }
            ?: projects.firstOrNull { it.brandId == activeBrand?.id }
            ?: projects.firstOrNull()

    val brandIdeas: List<IdeaItem>
        get() = activeBrand?.let { b -> ideas.filter { it.brandId == b.id } } ?: ideas
}

class ShortFlowViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ShortFlowRepository(
        database = ShortFlowDatabase.getInstance(application),
        preferences = AppPreferences(application)
    )
    private val aiRepository = AiAgentRepository()

    private val _currentTab = MutableStateFlow(NavTab.STUDIO)
    private val _selectedProjectId = MutableStateFlow<String?>(null)
    private val _aiStatus = MutableStateFlow<AiStatus>(AiStatus.Idle)
    private val _latestTeardown = MutableStateFlow<ReferenceTeardown?>(null)
    private val _isTeleprompterOpen = MutableStateFlow(false)
    private val _isLoaded = MutableStateFlow(false)

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<ShortFlowUiState> = combine(
        repository.brands,
        repository.ideas,
        repository.projects,
        repository.postMortems,
        repository.userPrefs
    ) { brands, ideas, projects, postMortems, prefs ->
        val activeBrand = brands.firstOrNull { it.id == prefs.activeBrandId } ?: brands.firstOrNull()
        DataSnapshot(brands, activeBrand, ideas, projects, postMortems, prefs)
    }.combine(_currentTab) { snap, tab ->
        snap to tab
    }.combine(_selectedProjectId) { (snap, tab), projId ->
        Triple(snap, tab, projId)
    }.combine(_aiStatus) { (snap, tab, projId), status ->
        Quad(snap, tab, projId, status)
    }.combine(_latestTeardown) { (snap, tab, projId, status), teardown ->
        Penta(snap, tab, projId, status, teardown)
    }.combine(_isTeleprompterOpen) { (snap, tab, projId, status, teardown), teleOpen ->
        ShortFlowUiState(
            brands = snap.brands,
            activeBrand = snap.activeBrand,
            ideas = snap.ideas,
            projects = snap.projects,
            selectedProjectId = projId,
            postMortems = snap.postMortems,
            userPrefs = snap.prefs,
            currentTab = tab,
            aiStatus = status,
            latestTeardown = teardown,
            isTeleprompterOpen = teleOpen,
            isLoaded = _isLoaded.value
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ShortFlowUiState()
    )

    private data class DataSnapshot(
        val brands: List<BrandProfile>,
        val activeBrand: BrandProfile?,
        val ideas: List<IdeaItem>,
        val projects: List<VideoProject>,
        val postMortems: List<PostMortemLog>,
        val prefs: UserPrefs
    )

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
    private data class Penta<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isLoaded.value = true
        }
    }

    fun selectTab(tab: NavTab) {
        _currentTab.value = tab
    }

    fun clearAiError() {
        if (_aiStatus.value is AiStatus.Error) {
            _aiStatus.value = AiStatus.Idle
        }
    }

    fun openProjectInStudio(projectId: String) {
        _selectedProjectId.value = projectId
        _currentTab.value = NavTab.STUDIO
    }

    fun selectProject(projectId: String) {
        _selectedProjectId.value = projectId
    }

    fun setTeleprompterOpen(open: Boolean) {
        _isTeleprompterOpen.value = open
    }

    fun updateTeleprompterSettings(speed: Float, fontSp: Float, mirror: Boolean) {
        viewModelScope.launch {
            repository.updateTeleprompter(speed, fontSp, mirror)
        }
    }

    fun switchBrand(brandId: String) {
        viewModelScope.launch {
            repository.setActiveBrandId(brandId)
            val firstMatch = uiState.value.projects.firstOrNull { it.brandId == brandId }
            if (firstMatch != null) {
                _selectedProjectId.value = firstMatch.id
            }
            val name = uiState.value.brands.firstOrNull { it.id == brandId }?.name ?: "Brand"
            emitMessage("Switched to $name")
        }
    }

    fun setSelectedModel(option: AiModelOption) {
        viewModelScope.launch {
            repository.setSelectedModel(option)
            emitMessage("AI model set to ${option.displayName}")
        }
    }

    fun saveBrand(brand: BrandProfile) {
        viewModelScope.launch {
            repository.upsertBrand(brand)
            repository.setActiveBrandId(brand.id)
            emitMessage("Saved brand profile: ${brand.name}")
        }
    }

    fun deleteBrand(brandId: String) {
        viewModelScope.launch {
            val remaining = uiState.value.brands.filterNot { it.id == brandId }
            if (remaining.isEmpty()) {
                emitMessage("Keep at least one brand profile active.")
                return@launch
            }
            repository.deleteBrand(brandId)
            if (uiState.value.activeBrand?.id == brandId) {
                repository.setActiveBrandId(remaining.first().id)
            }
            emitMessage("Deleted brand profile.")
        }
    }

    fun removeLearnedRule(brand: BrandProfile, rule: String) {
        viewModelScope.launch {
            repository.upsertBrand(brand.copy(learnedRules = brand.learnedRules - rule))
            emitMessage("Rule removed from ${brand.name}")
        }
    }

    fun addManualRule(brand: BrandProfile, rule: String) {
        val clean = rule.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            repository.upsertBrand(brand.copy(learnedRules = (brand.learnedRules + clean).distinct()))
            emitMessage("Added rule to ${brand.name}")
        }
    }

    fun emitMessage(msg: String) {
        viewModelScope.launch { _events.emit(msg) }
    }

    // --- Studio AI Actions ---

    fun quickGeneratePackage(topic: String, platform: PlatformType, durationSec: Int) {
        val brand = uiState.value.activeBrand ?: return
        val cleanTopic = topic.trim()
        if (cleanTopic.isBlank()) {
            emitMessage("Enter a topic or idea first.")
            return
        }
        val model = uiState.value.userPrefs.selectedModel
        viewModelScope.launch {
            _aiStatus.value = AiStatus.Loading("Generating viral package with ${model.displayName}…")
            try {
                val result = aiRepository.generateFullPackage(
                    model = model,
                    brand = brand,
                    topic = cleanTopic,
                    platform = platform,
                    durationSec = durationSec,
                    onProgressChars = { chars ->
                        _aiStatus.value = AiStatus.Loading(
                            "Streaming structured package (${model.displayName})…",
                            chars
                        )
                    }
                )
                val newProject = VideoProject(
                    brandId = brand.id,
                    title = result.title,
                    topicBrief = cleanTopic,
                    platform = platform,
                    stage = PipelineStage.SCRIPTING,
                    targetDurationSec = durationSec,
                    scheduledDateMillis = System.currentTimeMillis() + 86_400_000L,
                    videoPackage = result.videoPackage
                )
                repository.upsertProject(newProject)
                _selectedProjectId.value = newProject.id
                _aiStatus.value = AiStatus.Idle
                emitMessage("Video package ready!")
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quick generate timed out", e)
                _aiStatus.value = AiStatus.Error("Generation timed out. Please retry or switch to Flash-Lite in Settings.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quick generate failed", e)
                _aiStatus.value = AiStatus.Error(e.localizedMessage ?: "Failed to generate video package.")
            }
        }
    }

    fun regenerateHooks() {
        val brand = uiState.value.activeBrand ?: return
        val project = uiState.value.selectedProject ?: return
        val model = uiState.value.userPrefs.selectedModel
        viewModelScope.launch {
            _aiStatus.value = AiStatus.Loading("Forging 6 new 3-second hooks…")
            try {
                val hooks = aiRepository.regenerateHooks(model, brand, project)
                val updated = project.copy(
                    videoPackage = project.videoPackage.copy(hooks = hooks)
                )
                repository.upsertProject(updated)
                _aiStatus.value = AiStatus.Idle
                emitMessage("Hook Lab refreshed with ${hooks.size} hooks.")
            } catch (e: TimeoutCancellationException) {
                _aiStatus.value = AiStatus.Error("Hook generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Regenerate hooks failed", e)
                _aiStatus.value = AiStatus.Error(e.localizedMessage ?: "Failed to generate hooks.")
            }
        }
    }

    fun selectActiveHook(project: VideoProject, hookId: String) {
        val updatedHooks = project.videoPackage.hooks.map { it.copy(isSelected = it.id == hookId) }
        val chosen = updatedHooks.firstOrNull { it.isSelected }
        val updatedBeats = if (chosen != null && project.videoPackage.scriptBeats.isNotEmpty()) {
            project.videoPackage.scriptBeats.mapIndexed { idx, beat ->
                if (idx == 0) beat.copy(spokenLine = chosen.text) else beat
            }
        } else project.videoPackage.scriptBeats

        viewModelScope.launch {
            repository.upsertProject(
                project.copy(
                    videoPackage = project.videoPackage.copy(
                        hooks = updatedHooks,
                        scriptBeats = updatedBeats
                    )
                )
            )
            emitMessage("Active hook synced to Script opening.")
        }
    }

    fun updateScriptBeat(project: VideoProject, updatedBeat: ScriptBeat) {
        val beats = project.videoPackage.scriptBeats.map {
            if (it.id == updatedBeat.id) updatedBeat else it
        }
        viewModelScope.launch {
            repository.upsertProject(project.copy(videoPackage = project.videoPackage.copy(scriptBeats = beats)))
        }
    }

    fun addScriptBeat(project: VideoProject) {
        val newBeat = ScriptBeat(
            timeRange = "Next",
            beatLabel = "Pattern Interrupt",
            spokenLine = "",
            visualCue = "Quick zoom or B-roll cut",
            isPatternInterrupt = true
        )
        val beats = project.videoPackage.scriptBeats + newBeat
        viewModelScope.launch {
            repository.upsertProject(project.copy(videoPackage = project.videoPackage.copy(scriptBeats = beats)))
        }
    }

    fun deleteScriptBeat(project: VideoProject, beatId: String) {
        val beats = project.videoPackage.scriptBeats.filterNot { it.id == beatId }
        viewModelScope.launch {
            repository.upsertProject(project.copy(videoPackage = project.videoPackage.copy(scriptBeats = beats)))
        }
    }

    fun updatePackaging(project: VideoProject, packaging: PackagingSeo) {
        viewModelScope.launch {
            repository.upsertProject(project.copy(videoPackage = project.videoPackage.copy(packaging = packaging)))
        }
    }

    fun runRewrite(action: RewriteAction) {
        val brand = uiState.value.activeBrand ?: return
        val project = uiState.value.selectedProject ?: return
        val model = uiState.value.userPrefs.selectedModel
        viewModelScope.launch {
            _aiStatus.value = AiStatus.Loading("Applying \"${action.label}\"…")
            try {
                val res = aiRepository.rewriteScript(model, brand, project, action)
                val targetSec = if (action == RewriteAction.SHORTEN_30S) 30 else project.targetDurationSec
                repository.upsertProject(
                    project.copy(
                        targetDurationSec = targetSec,
                        videoPackage = project.videoPackage.copy(scriptBeats = res.beats)
                    )
                )
                _aiStatus.value = AiStatus.Idle
                emitMessage(res.summaryNote)
            } catch (e: TimeoutCancellationException) {
                _aiStatus.value = AiStatus.Error("Rewrite timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Rewrite failed", e)
                _aiStatus.value = AiStatus.Error(e.localizedMessage ?: "Failed to rewrite script.")
            }
        }
    }

    fun runViralityAudit() {
        val brand = uiState.value.activeBrand ?: return
        val project = uiState.value.selectedProject ?: return
        val model = uiState.value.userPrefs.selectedModel
        viewModelScope.launch {
            _aiStatus.value = AiStatus.Loading("Running Virality Audit & Policy Pre-Check…")
            try {
                val audit = aiRepository.runViralityAudit(model, brand, project)
                repository.upsertProject(
                    project.copy(videoPackage = project.videoPackage.copy(audit = audit))
                )
                _aiStatus.value = AiStatus.Idle
                emitMessage("Audit complete: ${audit.overallScore}/100")
            } catch (e: TimeoutCancellationException) {
                _aiStatus.value = AiStatus.Error("Audit timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Audit failed", e)
                _aiStatus.value = AiStatus.Error(e.localizedMessage ?: "Failed to run virality audit.")
            }
        }
    }

    // --- Ideas Engine ---

    fun generateIdeas(count: Int, focusTopic: String) {
        val brand = uiState.value.activeBrand ?: return
        val model = uiState.value.userPrefs.selectedModel
        viewModelScope.launch {
            _aiStatus.value = AiStatus.Loading("Generating $count pillar-mapped ideas…")
            try {
                val generated = aiRepository.generateIdeasBatch(model, brand, count, focusTopic)
                repository.upsertIdeas(generated)
                _aiStatus.value = AiStatus.Idle
                emitMessage("Added ${generated.size} fresh ideas.")
            } catch (e: TimeoutCancellationException) {
                _aiStatus.value = AiStatus.Error("Idea generation timed out. Try a smaller batch or retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Generate ideas failed", e)
                _aiStatus.value = AiStatus.Error(e.localizedMessage ?: "Failed to generate ideas.")
            }
        }
    }

    fun reverseEngineerReference(referenceText: String) {
        val brand = uiState.value.activeBrand ?: return
        val clean = referenceText.trim()
        if (clean.length < 15) {
            emitMessage("Paste a fuller viral transcript or summary.")
            return
        }
        val model = uiState.value.userPrefs.selectedModel
        viewModelScope.launch {
            _aiStatus.value = AiStatus.Loading("Reverse-engineering viral mechanics…")
            try {
                val teardown = aiRepository.reverseEngineerReference(model, brand, clean)
                _latestTeardown.value = teardown
                repository.upsertIdeas(teardown.variations)
                _aiStatus.value = AiStatus.Idle
                emitMessage("Teardown complete — ${teardown.variations.size} variations saved.")
            } catch (e: TimeoutCancellationException) {
                _aiStatus.value = AiStatus.Error("Teardown timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Reverse engineer failed", e)
                _aiStatus.value = AiStatus.Error(e.localizedMessage ?: "Failed to analyze reference.")
            }
        }
    }

    fun sendIdeaToPipeline(idea: IdeaItem, openInStudio: Boolean = true) {
        val existingId = idea.linkedProjectId
        if (existingId != null && uiState.value.projects.any { it.id == existingId }) {
            _selectedProjectId.value = existingId
            if (openInStudio) _currentTab.value = NavTab.STUDIO
            emitMessage("Opened \"${idea.title}\" in Studio.")
            return
        }
        val brand = uiState.value.activeBrand
        viewModelScope.launch {
            val newProject = VideoProject(
                brandId = idea.brandId,
                title = idea.title,
                topicBrief = "${idea.angle} (${idea.pillar} · ${idea.hookArchetype})",
                platform = brand?.primaryPlatform ?: PlatformType.REELS,
                stage = PipelineStage.IDEA,
                targetDurationSec = brand?.targetDurationSec ?: 45,
                scheduledDateMillis = System.currentTimeMillis() + 86_400_000L * 2
            )
            repository.upsertProject(newProject)
            repository.upsertIdea(idea.copy(linkedProjectId = newProject.id))
            _selectedProjectId.value = newProject.id
            if (openInStudio) _currentTab.value = NavTab.STUDIO
            emitMessage("Sent \"${idea.title}\" to Pipeline.")
        }
    }

    fun deleteIdea(id: String) {
        viewModelScope.launch { repository.deleteIdea(id) }
    }

    // --- Pipeline Actions ---

    fun moveProjectStage(project: VideoProject, targetStage: PipelineStage) {
        viewModelScope.launch {
            val posted = targetStage == PipelineStage.PUBLISHED || project.isPostedComplete
            repository.upsertProject(project.copy(stage = targetStage, isPostedComplete = posted))
            emitMessage("Moved to ${targetStage.label}")
        }
    }

    fun toggleProjectPosted(project: VideoProject) {
        viewModelScope.launch {
            val next = !project.isPostedComplete
            repository.upsertProject(
                project.copy(
                    isPostedComplete = next,
                    stage = if (next) PipelineStage.PUBLISHED else project.stage
                )
            )
        }
    }

    fun updateProjectSchedule(project: VideoProject, dateMillis: Long) {
        viewModelScope.launch {
            val nextStage = if (project.stage == PipelineStage.IDEA) PipelineStage.SCHEDULED else project.stage
            repository.upsertProject(project.copy(scheduledDateMillis = dateMillis, stage = nextStage))
            emitMessage("Schedule updated.")
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
            if (_selectedProjectId.value == projectId) _selectedProjectId.value = null
            emitMessage("Project deleted.")
        }
    }

    // --- Lab Post-Mortem Actions ---

    fun logAndDiagnosePostMortem(
        projectId: String?,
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
    ) {
        val brand = uiState.value.activeBrand ?: return
        val model = uiState.value.userPrefs.selectedModel
        viewModelScope.launch {
            _aiStatus.value = AiStatus.Loading("Diagnosing retention & share bottlenecks…")
            try {
                val diag = aiRepository.diagnosePostMortem(
                    model = model,
                    brand = brand,
                    projectTitle = projectTitle,
                    platform = platform,
                    views = views,
                    avgWatchTimeSec = avgWatchTimeSec,
                    percentViewed = percentViewed,
                    threeSecHoldPercent = threeSecHoldPercent,
                    likes = likes,
                    comments = comments,
                    saves = saves,
                    shares = shares
                )
                val log = PostMortemLog(
                    projectId = projectId,
                    projectTitle = projectTitle.ifBlank { "Published Short" },
                    brandId = brand.id,
                    platform = platform,
                    views = views,
                    avgWatchTimeSec = avgWatchTimeSec,
                    percentViewed = percentViewed,
                    threeSecHoldPercent = threeSecHoldPercent,
                    likes = likes,
                    comments = comments,
                    saves = saves,
                    shares = shares,
                    primaryBottleneck = diag.primaryBottleneck,
                    diagnosisSummary = diag.diagnosisSummary,
                    actionSteps = diag.actionSteps,
                    extractedBrandRule = diag.extractedBrandRule
                )
                repository.upsertPostMortem(log)
                _aiStatus.value = AiStatus.Idle
                emitMessage("Post-mortem diagnosed! Save the rule to upgrade future scripts.")
            } catch (e: TimeoutCancellationException) {
                _aiStatus.value = AiStatus.Error("Diagnosis timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Post-mortem diagnosis failed", e)
                _aiStatus.value = AiStatus.Error(e.localizedMessage ?: "Failed to diagnose post-mortem.")
            }
        }
    }

    fun applyRuleToBrand(log: PostMortemLog) {
        val brand = uiState.value.brands.firstOrNull { it.id == log.brandId } ?: uiState.value.activeBrand ?: return
        if (log.extractedBrandRule.isBlank()) return
        viewModelScope.launch {
            val updatedRules = (brand.learnedRules + log.extractedBrandRule).distinct()
            repository.upsertBrand(brand.copy(learnedRules = updatedRules))
            repository.upsertPostMortem(log.copy(ruleSavedToProfile = true))
            emitMessage("Rule saved to ${brand.name} Creator Brain!")
        }
    }

    fun deletePostMortem(id: String) {
        viewModelScope.launch { repository.deletePostMortem(id) }
    }
}
