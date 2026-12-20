package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BrandProfileDao {
    @Query("SELECT * FROM brand_profiles ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<BrandProfileEntity>>

    @Query("SELECT COUNT(*) FROM brand_profiles")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: BrandProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<BrandProfileEntity>)

    @Query("DELETE FROM brand_profiles WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface IdeaDao {
    @Query("SELECT * FROM ideas ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<IdeaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: IdeaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<IdeaEntity>)

    @Query("DELETE FROM ideas WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface VideoProjectDao {
    @Query("SELECT * FROM video_projects ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<VideoProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: VideoProjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<VideoProjectEntity>)

    @Query("DELETE FROM video_projects WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface PostMortemDao {
    @Query("SELECT * FROM post_mortems ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<PostMortemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: PostMortemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<PostMortemEntity>)

    @Query("DELETE FROM post_mortems WHERE id = :id")
    suspend fun deleteById(id: String)
}
