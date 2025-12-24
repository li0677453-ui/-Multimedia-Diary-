package com.example.mydiaryapp // ⚠️ 你的包名

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mydiaryapp.viewmodel.DiaryViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton

class DiaryListFragment : Fragment() {

    // 拿到 ViewModel，用于获取数据
    private val viewModel: DiaryViewModel by viewModels()
    private lateinit var diaryAdapter: DiaryAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // 加载我们之前画好的布局
        return inflater.inflate(R.layout.fragment_diary_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. 初始化列表 (RecyclerView)
        val recyclerView = view.findViewById<RecyclerView>(R.id.rvDiaryList)
        diaryAdapter = DiaryAdapter()
        recyclerView.adapter = diaryAdapter
        recyclerView.layoutManager = LinearLayoutManager(context)

        // 2. 观察数据变化 (一旦数据库有新日记，这里就会自动刷新)
        viewModel.allDiaries.observe(viewLifecycleOwner) { diaries ->
            diaries?.let { diaryAdapter.submitList(it) }
        }

        // 3. 【关键】设置 + 号按钮的点击跳转
        val fab = view.findViewById<FloatingActionButton>(R.id.fabAddDiary)
        fab.setOnClickListener {
            // 这里执行跳转动作，必须要和导航图里的连线 ID 一致
            findNavController().navigate(R.id.action_diaryListFragment_to_editDiaryFragment)
        }

        // 4. 设置搜索框 (暂时先放个空的监听器，防止报错)
        val searchView = view.findViewById<SearchView>(R.id.searchView)
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean = true
        })
    }
}