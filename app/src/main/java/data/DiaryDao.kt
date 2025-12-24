package com.example.mydiaryapp.data // 确保包名正确

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaryDao {
    @Insert
    suspend fun insert(diary: DiaryEntry)

    @Update
    suspend fun update(diary: DiaryEntry)

    @Delete
    suspend fun delete(diary: DiaryEntry)

    @Query("SELECT * FROM diaries ORDER BY timestamp DESC")
    fun getAllDiaries(): Flow<List<DiaryEntry>>

    // 用于搜索功能
    @Query("SELECT * FROM diaries WHERE title LIKE :query OR content LIKE :query ORDER BY timestamp DESC")
    fun searchDiaries(query: String): Flow<List<DiaryEntry>>
}