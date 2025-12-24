package com.example.mydiaryapp

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.mydiaryapp.data.DiaryEntry
import com.example.mydiaryapp.viewmodel.DiaryViewModel
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class EditDiaryFragment : Fragment() {

    private val viewModel: DiaryViewModel by viewModels()

    // 用来暂存当前选择的图片路径
    private var currentImagePath: String? = null

    // 绑定控件变量
    private lateinit var ivPreview: ImageView

    // 定义相册选择器的回调
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageUri = result.data?.data
            if (imageUri != null) {
                // 1. 把选中的图片复制到 App 私有目录
                val newPath = copyImageToInternalStorage(imageUri)

                if (newPath != null) {
                    currentImagePath = newPath
                    // 2. 用 Glide 显示预览图
                    ivPreview.visibility = View.VISIBLE
                    Glide.with(this).load(newPath).into(ivPreview)
                    Toast.makeText(context, "图片添加成功", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "图片处理失败", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_edit_diary, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val etContent = view.findViewById<EditText>(R.id.etContent)
        val tvDate = view.findViewById<TextView>(R.id.tvDate)
        val btnSave = view.findViewById<Button>(R.id.btnSave)

        val btnAddImage = view.findViewById<ImageButton>(R.id.btnAddImage)
        val btnAddAudio = view.findViewById<ImageButton>(R.id.btnAddAudio)
        val btnAddVideo = view.findViewById<ImageButton>(R.id.btnAddVideo)

        ivPreview = view.findViewById(R.id.ivPreview)

        // 1. 设置时间
        val currentTime = System.currentTimeMillis()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        tvDate.text = dateFormat.format(Date(currentTime))

        // 2. 图片按钮点击事件
        btnAddImage.setOnClickListener {
            // 打开系统相册
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            pickImageLauncher.launch(intent)
        }

        // 音频和视频按钮暂时提示未开发
        btnAddAudio.setOnClickListener { Toast.makeText(context, "录音功能开发中...", Toast.LENGTH_SHORT).show() }
        btnAddVideo.setOnClickListener { Toast.makeText(context, "视频功能开发中...", Toast.LENGTH_SHORT).show() }

        // 3. 保存逻辑
        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val content = etContent.text.toString().trim()

            if (title.isEmpty()) {
                Toast.makeText(context, "请输入标题", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newDiary = DiaryEntry(
                title = title,
                content = content,
                imagePath = currentImagePath, // ✅ 保存图片路径
                audioPath = null,
                videoPath = null,
                timestamp = currentTime
            )

            viewModel.insert(newDiary)
            Toast.makeText(context, "保存成功", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }
    }

    // 辅助方法：将 Uri 复制到 App 私有目录，并返回文件路径
    private fun copyImageToInternalStorage(uri: Uri): String? {
        return try {
            // 创建一个唯一的文件名
            val fileName = "IMG_${UUID.randomUUID()}.jpg"
            // 在 App 图片目录下创建文件
            val file = File(requireContext().getExternalFilesDir("images"), fileName)

            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val outputStream = FileOutputStream(file)

            inputStream?.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath // 返回绝对路径
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}