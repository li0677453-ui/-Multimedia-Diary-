package com.example.mydiaryapp

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaRecorder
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
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.mydiaryapp.data.DiaryEntry
import com.example.mydiaryapp.viewmodel.DiaryViewModel
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class EditDiaryFragment : Fragment() {

    private val viewModel: DiaryViewModel by viewModels()

    private var currentImagePath: String? = null
    private var currentAudioPath: String? = null
    private var currentVideoPath: String? = null

    private var mediaRecorder: MediaRecorder? = null
    private var isRecording = false

    private lateinit var ivPreview: ImageView
    private lateinit var btnAddAudio: ImageButton

    // 相册回调
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageUri = result.data?.data
            if (imageUri != null) {
                val newPath = copyFileToInternalStorage(imageUri, "images", "IMG")
                if (newPath != null) {
                    currentImagePath = newPath
                    showPreview(newPath)
                    Toast.makeText(context, "图片已添加", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // 视频回调
    private val takeVideoLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val videoUri = result.data?.data
            if (videoUri != null) {
                val newPath = copyFileToInternalStorage(videoUri, "video", "VID")
                if (newPath != null) {
                    currentVideoPath = newPath
                    showPreview(newPath)
                    Toast.makeText(context, "视频已添加", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private val requestAudioPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) toggleRecording() else Toast.makeText(context, "需要录音权限", Toast.LENGTH_SHORT).show()
    }

    private val requestCameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) openCameraForVideo() else Toast.makeText(context, "需要相机权限", Toast.LENGTH_SHORT).show()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_edit_diary, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val etContent = view.findViewById<EditText>(R.id.etContent)
        val tvDate = view.findViewById<TextView>(R.id.tvDate)
        val btnSave = view.findViewById<Button>(R.id.btnSave)

        val btnAddImage = view.findViewById<ImageButton>(R.id.btnAddImage)
        btnAddAudio = view.findViewById<ImageButton>(R.id.btnAddAudio)
        val btnAddVideo = view.findViewById<ImageButton>(R.id.btnAddVideo)

        ivPreview = view.findViewById(R.id.ivPreview)

        val currentTime = System.currentTimeMillis()
        tvDate.text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(currentTime))

        btnAddImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            pickImageLauncher.launch(intent)
        }

        btnAddAudio.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                toggleRecording()
            } else {
                requestAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }

        btnAddVideo.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                openCameraForVideo()
            } else {
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val content = etContent.text.toString().trim()

            if (title.isEmpty()) {
                Toast.makeText(context, "请输入标题", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isRecording) stopRecording()

            val newDiary = DiaryEntry(
                title = title,
                content = content,
                imagePath = currentImagePath,
                audioPath = currentAudioPath,
                videoPath = currentVideoPath,
                timestamp = currentTime
            )

            viewModel.insert(newDiary)
            Toast.makeText(context, "保存成功", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }
    }

    private fun openCameraForVideo() {
        val intent = Intent(MediaStore.ACTION_VIDEO_CAPTURE)
        try { takeVideoLauncher.launch(intent) } catch (e: Exception) { Toast.makeText(context, "无法打开相机", Toast.LENGTH_SHORT).show() }
    }

    private fun showPreview(path: String) {
        ivPreview.visibility = View.VISIBLE
        Glide.with(this).load(path).into(ivPreview)
    }

    private fun toggleRecording() {
        if (isRecording) stopRecording() else startRecording()
    }

    private fun startRecording() {
        val fileName = "AUDIO_${UUID.randomUUID()}.3gp"
        val file = File(requireContext().getExternalFilesDir("audio"), fileName)
        currentAudioPath = file.absolutePath

        mediaRecorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            setOutputFile(currentAudioPath)
            try {
                prepare()
                start()
                isRecording = true
                btnAddAudio.setColorFilter(android.graphics.Color.RED)
                Toast.makeText(context, "开始录音...", Toast.LENGTH_SHORT).show()
            } catch (e: IOException) { e.printStackTrace() }
        }
    }

    private fun stopRecording() {
        mediaRecorder?.apply { try { stop(); release() } catch (e: Exception) { e.printStackTrace() } }
        mediaRecorder = null
        isRecording = false
        btnAddAudio.clearColorFilter()
        Toast.makeText(context, "录音已保存", Toast.LENGTH_SHORT).show()
    }

    private fun copyFileToInternalStorage(uri: Uri, folderName: String, prefix: String): String? {
        return try {
            val fileName = "${prefix}_${UUID.randomUUID()}" + if (prefix == "IMG") ".jpg" else ".mp4"
            val file = File(requireContext().getExternalFilesDir(folderName), fileName)
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val outputStream = FileOutputStream(file)
            inputStream?.use { input -> outputStream.use { output -> input.copyTo(output) } }
            file.absolutePath
        } catch (e: Exception) { null }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (isRecording) stopRecording()
    }
}