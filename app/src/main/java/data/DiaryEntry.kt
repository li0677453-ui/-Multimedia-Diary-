package com.example.mydiaryapp.data // ⚠️ 确保包名正确

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diaries")
data class DiaryEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val imagePath: String?, // 图片文件路径
    val audioPath: String?, // 音频文件路径
    val videoPath: String?, // 视频文件路径
    val timestamp: Long
)