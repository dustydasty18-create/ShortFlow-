package com.example.data.local

import com.example.data.model.BrandProfile
import com.example.data.model.IdeaItem
import com.example.data.model.PostMortemLog
import com.example.data.model.VideoProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ShortFlowRepository(
    private val database: ShortFlowDatabase,
    private val preferences: AppPreferences
) {
    private val brandDao = database.brandProfileDao()
    private val ideaDao = database.ideaDao()
    private val projectDao = database.videoProjectDao()
    private val postMortemDao = database.postMortemDao()

    val brands: Flow<List<BrandProfile>> = brandDao.observeAll().map { list -> list.map { it.toDomain() } }
    val ideas: Flow<List<IdeaItem>> = ideaDao.observeAll().map { list -> list.map { it.toDomain() } }
    val projects: Flow<List<VideoProject>> = projectDao.observeAll().map { list -> list.map { it.toDomain() } }
    val postMortems: Flow<List<PostMortemLog>> = postMortemDao.observeAll().map { list -> list.map { it.toDomain() } }
    val userPrefs: Flow<UserPrefs> = preferences.prefs

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (brandDao.count() == 0) {
            brandDao.upsertAll(SeedData.brands().map { it.toEntity() })
            projectDao.upsertAll(SeedData.projects().map { it.toEntity() })
            ideaDao.upsertAll(SeedData.ideas().map { it.toEntity() })
            postMortemDao.upsertAll(SeedData.postMortems().map { it.toEntity() })
            preferences.setActiveBrandId(SeedData.TECH_BRAND_ID)
        }
    }

    suspend fun upsertBrand(brand: BrandProfile) = withContext(Dispatchers.IO) {
        brandDao.upsert(brand.copy(updatedAt = System.currentTimeMillis()).toEntity())
    }

    suspend fun deleteBrand(id: String) = withContext(Dispatchers.IO) {
        brandDao.deleteById(id)
    }

    suspend fun upsertIdea(idea: IdeaItem) = withContext(Dispatchers.IO) {
        ideaDao.upsert(idea.toEntity())
    }

    suspend fun upsertIdeas(ideas: List<IdeaItem>) = withContext(Dispatchers.IO) {
        ideaDao.upsertAll(ideas.map { it.toEntity() })
    }

    suspend fun deleteIdea(id: String) = withContext(Dispatchers.IO) {
        ideaDao.deleteById(id)
    }

    suspend fun upsertProject(project: VideoProject) = withContext(Dispatchers.IO) {
        projectDao.upsert(project.copy(updatedAt = System.currentTimeMillis()).toEntity())
    }

    suspend fun deleteProject(id: String) = withContext(Dispatchers.IO) {
        projectDao.deleteById(id)
    }

    suspend fun upsertPostMortem(log: PostMortemLog) = withContext(Dispatchers.IO) {
        postMortemDao.upsert(log.toEntity())
    }

    suspend fun deletePostMortem(id: String) = withContext(Dispatchers.IO) {
        postMortemDao.deleteById(id)
    }

    suspend fun setActiveBrandId(id: String) = preferences.setActiveBrandId(id)
    suspend fun setSelectedModel(option: com.example.data.model.AiModelOption) = preferences.setSelectedModel(option)
    suspend fun updateTeleprompter(speed: Float, fontSp: Float, mirror: Boolean) =
        preferences.updateTeleprompter(speed, fontSp, mirror)
}
