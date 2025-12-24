package com.example.mydiaryapp // ✅ 包名正确

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.mydiaryapp.data.DiaryEntry        // ✅ 引用正确
import com.example.mydiaryapp.viewmodel.DiaryViewModel // ✅ 引用正确
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EditDiaryFragment : Fragment() {

    private val viewModel: DiaryViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // 加载布局
        return inflater.inflate(R.layout.fragment_edit_diary, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. 绑定控件
        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val etContent = view.findViewById<EditText>(R.id.etContent)
        val tvDate = view.findViewById<TextView>(R.id.tvDate)
        val btnSave = view.findViewById<Button>(R.id.btnSave)

        // 2. 设置当前时间
        val currentTime = System.currentTimeMillis()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        tvDate.text = dateFormat.format(Date(currentTime))

        // 3. 保存按钮点击事件
        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val content = etContent.text.toString().trim()

            // 非空校验
            if (title.isEmpty()) {
                Toast.makeText(context, "请输入标题", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (content.isEmpty()) {
                Toast.makeText(context, "写点内容吧", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 创建日记对象 (多媒体路径暂时留空 null)
            val newDiary = DiaryEntry(
                title = title,
                content = content,
                imagePath = null,
                audioPath = null,
                videoPath = null,
                timestamp = currentTime
            )

            // 存入数据库
            viewModel.insert(newDiary)

            // 提示并返回列表页
            Toast.makeText(context, "保存成功", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }
    }
}