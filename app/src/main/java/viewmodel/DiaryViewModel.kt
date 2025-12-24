package com.example.mydiaryapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.mydiaryapp.data.AppDatabase
import com.example.mydiaryapp.data.DiaryEntry
import kotlinx.coroutines.launch

class DiaryViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).diaryDao()

    // 默认显示所有日记
    val allDiaries: LiveData<List<DiaryEntry>> = dao.getAllDiaries().asLiveData()

    fun insert(diary: DiaryEntry) = viewModelScope.launch { dao.insert(diary) }
    fun update(diary: DiaryEntry) = viewModelScope.launch { dao.update(diary) }
    fun delete(diary: DiaryEntry) = viewModelScope.launch { dao.delete(diary) }

    // ✅ 新增：搜索功能
    // 根据关键词搜索，返回 LiveData
    fun searchDiaries(query: String): LiveData<List<DiaryEntry>> {
        // 模糊搜索：前后加 %
        val searchQuery = "%$query%"
        return dao.searchDiaries(searchQuery).asLiveData()
    }
}