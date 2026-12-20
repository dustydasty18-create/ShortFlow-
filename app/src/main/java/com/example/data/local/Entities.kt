package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.BrandProfile
import com.example.data.model.EditingStyle
import com.example.data.model.IdeaItem
import com.example.data.model.PipelineStage
import com.example.data.model.PlatformType
import com.example.data.model.PostMortemLog
import com.example.data.model.VideoProject

@Entity(tableName = "brand_profiles")
data class BrandProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val niche: String,
    val subNiche: String,
    val audiencePersona: String,
    val painPoints: String,
    val languageContext: String,
    val voiceTone: String,
    val primaryPlatform: String,
    val targetDurationSec: Int,
    val pillarViralReach: Int,
    val pillarAuthority: Int,
    val pillarRelatability: Int,
    val pillarConversion: Int,
    val editingStyle: String,
    val bannedWordsJson: String,
    val ctaStyle: String,
    val learnedRulesJson: String,
    val avatarKey: String,
    val updatedAt: Long
)

@Entity(tableName = "ideas")
data class IdeaEntity(
    @PrimaryKey val id: String,
    val brandId: String,
    val title: String,
    val angle: String,
    val pillar: String,
    val hookArchetype: String,
    val trendReason: String,
    val sourceReference: String?,
    val linkedProjectId: String?,
    val createdAt: Long
)

@Entity(tableName = "video_projects")
data class VideoProjectEntity(
    @PrimaryKey val id: String,
    val brandId: String,
    val title: String,
    val topicBrief: String,
    val platform: String,
    val stage: String,
    val targetDurationSec: Int,
    val scheduledDateMillis: Long?,
    val isPostedComplete: Boolean,
    val packageJson: String,
    val updatedAt: Long
)

@Entity(tableName = "post_mortems")
data class PostMortemEntity(
    @PrimaryKey val id: String,
    val projectId: String?,
    val projectTitle: String,
    val brandId: String,
    val platform: String,
    val views: Long,
    val avgWatchTimeSec: Float,
    val percentViewed: Float,
    val threeSecHoldPercent: Float,
    val likes: Long,
    val comments: Long,
    val saves: Long,
    val shares: Long,
    val primaryBottleneck: String,
    val diagnosisSummary: String,
    val actionStepsJson: String,
    val extractedBrandRule: String,
    val ruleSavedToProfile: Boolean,
    val createdAt: Long
)

fun BrandProfileEntity.toDomain(): BrandProfile = BrandProfile(
    id = id,
    name = name,
    niche = niche,
    subNiche = subNiche,
    audiencePersona = audiencePersona,
    painPoints = painPoints,
    languageContext = languageContext,
    voiceTone = voiceTone,
    primaryPlatform = runCatching { PlatformType.valueOf(primaryPlatform) }.getOrDefault(PlatformType.REELS),
    targetDurationSec = targetDurationSec,
    pillarViralReach = pillarViralReach,
    pillarAuthority = pillarAuthority,
    pillarRelatability = pillarRelatability,
    pillarConversion = pillarConversion,
    editingStyle = runCatching { EditingStyle.valueOf(editingStyle) }.getOrDefault(EditingStyle.TALKING_HEAD),
    bannedWords = JsonCodec.jsonToStringList(bannedWordsJson),
    ctaStyle = ctaStyle,
    learnedRules = JsonCodec.jsonToStringList(learnedRulesJson),
    avatarKey = avatarKey,
    updatedAt = updatedAt
)

fun BrandProfile.toEntity(): BrandProfileEntity = BrandProfileEntity(
    id = id,
    name = name,
    niche = niche,
    subNiche = subNiche,
    audiencePersona = audiencePersona,
    painPoints = painPoints,
    languageContext = languageContext,
    voiceTone = voiceTone,
    primaryPlatform = primaryPlatform.name,
    targetDurationSec = targetDurationSec,
    pillarViralReach = pillarViralReach,
    pillarAuthority = pillarAuthority,
    pillarRelatability = pillarRelatability,
    pillarConversion = pillarConversion,
    editingStyle = editingStyle.name,
    bannedWordsJson = JsonCodec.stringListToJson(bannedWords),
    ctaStyle = ctaStyle,
    learnedRulesJson = JsonCodec.stringListToJson(learnedRules),
    avatarKey = avatarKey,
    updatedAt = updatedAt
)

fun IdeaEntity.toDomain(): IdeaItem = IdeaItem(
    id = id,
    brandId = brandId,
    title = title,
    angle = angle,
    pillar = pillar,
    hookArchetype = hookArchetype,
    trendReason = trendReason,
    sourceReference = sourceReference,
    linkedProjectId = linkedProjectId,
    createdAt = createdAt
)

fun IdeaItem.toEntity(): IdeaEntity = IdeaEntity(
    id = id,
    brandId = brandId,
    title = title,
    angle = angle,
    pillar = pillar,
    hookArchetype = hookArchetype,
    trendReason = trendReason,
    sourceReference = sourceReference,
    linkedProjectId = linkedProjectId,
    createdAt = createdAt
)

fun VideoProjectEntity.toDomain(): VideoProject = VideoProject(
    id = id,
    brandId = brandId,
    title = title,
    topicBrief = topicBrief,
    platform = runCatching { PlatformType.valueOf(platform) }.getOrDefault(PlatformType.REELS),
    stage = runCatching { PipelineStage.valueOf(stage) }.getOrDefault(PipelineStage.SCRIPTING),
    targetDurationSec = targetDurationSec,
    scheduledDateMillis = scheduledDateMillis,
    isPostedComplete = isPostedComplete,
    videoPackage = JsonCodec.jsonToPackage(packageJson),
    updatedAt = updatedAt
)

fun VideoProject.toEntity(): VideoProjectEntity = VideoProjectEntity(
    id = id,
    brandId = brandId,
    title = title,
    topicBrief = topicBrief,
    platform = platform.name,
    stage = stage.name,
    targetDurationSec = targetDurationSec,
    scheduledDateMillis = scheduledDateMillis,
    isPostedComplete = isPostedComplete,
    packageJson = JsonCodec.packageToJson(videoPackage),
    updatedAt = updatedAt
)

fun PostMortemEntity.toDomain(): PostMortemLog = PostMortemLog(
    id = id,
    projectId = projectId,
    projectTitle = projectTitle,
    brandId = brandId,
    platform = runCatching { PlatformType.valueOf(platform) }.getOrDefault(PlatformType.REELS),
    views = views,
    avgWatchTimeSec = avgWatchTimeSec,
    percentViewed = percentViewed,
    threeSecHoldPercent = threeSecHoldPercent,
    likes = likes,
    comments = comments,
    saves = saves,
    shares = shares,
    primaryBottleneck = primaryBottleneck,
    diagnosisSummary = diagnosisSummary,
    actionSteps = JsonCodec.jsonToStringList(actionStepsJson),
    extractedBrandRule = extractedBrandRule,
    ruleSavedToProfile = ruleSavedToProfile,
    createdAt = createdAt
)

fun PostMortemLog.toEntity(): PostMortemEntity = PostMortemEntity(
    id = id,
    projectId = projectId,
    projectTitle = projectTitle,
    brandId = brandId,
    platform = platform.name,
    views = views,
    avgWatchTimeSec = avgWatchTimeSec,
    percentViewed = percentViewed,
    threeSecHoldPercent = threeSecHoldPercent,
    likes = likes,
    comments = comments,
    saves = saves,
    shares = shares,
    primaryBottleneck = primaryBottleneck,
    diagnosisSummary = diagnosisSummary,
    actionStepsJson = JsonCodec.stringListToJson(actionSteps),
    extractedBrandRule = extractedBrandRule,
    ruleSavedToProfile = ruleSavedToProfile,
    createdAt = createdAt
)
