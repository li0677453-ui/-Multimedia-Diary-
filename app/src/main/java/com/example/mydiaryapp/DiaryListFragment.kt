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

        viewModel.allDiaries.observe(viewLifecycleOwner) { diaries ->
            diaries?.let { diaryAdapter.submitList(it) }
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
                    viewModel.allDiaries.observe(viewLifecycleOwner) { diaries ->
                        diaries?.let { diaryAdapter.submitList(it) }
                    }
                }
                // 搜索逻辑预留
                return true
            }
        })
    }
}