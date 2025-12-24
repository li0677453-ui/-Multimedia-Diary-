package com.example.mydiaryapp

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

    private val viewModel: DiaryViewModel by viewModels()
    private lateinit var diaryAdapter: DiaryAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_diary_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.rvDiaryList)
        diaryAdapter = DiaryAdapter()
        recyclerView.adapter = diaryAdapter
        recyclerView.layoutManager = LinearLayoutManager(context)

        // 默认显示所有日记
        viewModel.allDiaries.observe(viewLifecycleOwner) { diaries ->
            // 这里加个判断，只有当搜索框为空时才更新，防止冲突
            val searchView = view.findViewById<SearchView>(R.id.searchView)
            if (searchView.query.isNullOrEmpty()) {
                diaryAdapter.submitList(diaries)
            }
        }

        val fab = view.findViewById<FloatingActionButton>(R.id.fabAddDiary)
        fab.setOnClickListener {
            findNavController().navigate(R.id.action_diaryListFragment_to_editDiaryFragment)
        }

        val searchView = view.findViewById<SearchView>(R.id.searchView)
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrBlank()) {
                    // 1. 如果搜索框为空，重新观察所有数据
                    viewModel.allDiaries.observe(viewLifecycleOwner) { diaries ->
                        diaryAdapter.submitList(diaries)
                    }
                } else {
                    // 2. 如果有搜索内容，调用 ViewModel 的搜索方法
                    viewModel.searchDiaries(newText).observe(viewLifecycleOwner) { diaries ->
                        diaryAdapter.submitList(diaries)
                    }
                }
                return true
            }
        })
    }
}