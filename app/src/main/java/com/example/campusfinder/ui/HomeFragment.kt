package com.example.campusfinder.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.campusfinder.R
import com.example.campusfinder.adapter.LostItemAdapter
import com.example.campusfinder.db.DatabaseHelper

class HomeFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: LostItemAdapter
    private lateinit var tvEmpty: TextView
    private var currentType = "ALL"
    private var currentKeyword = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.fragment_home, container, false)
        dbHelper = DatabaseHelper(requireContext())

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)
        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val rgFilter = view.findViewById<RadioGroup>(R.id.rgFilter)
        tvEmpty = view.findViewById(R.id.tvEmpty)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = LostItemAdapter(emptyList()) { selectedItem ->
            val intent = Intent(requireContext(), DetailActivity::class.java)
            intent.putExtra("ITEM_ID", selectedItem.id)
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        rgFilter.setOnCheckedChangeListener { _, checkedId ->
            currentType = when (checkedId) {
                R.id.rbLost -> "LOST"
                R.id.rbFound -> "FOUND"
                else -> "ALL"
            }
            refreshList()
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentKeyword = s?.toString() ?: ""
                refreshList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })


        return view
    }

    override fun onResume() {
        super.onResume()
        refreshList()
    }

    private fun refreshList() {
        val data = dbHelper.getAllItems(currentType, currentKeyword)
        adapter.updateData(data)
        tvEmpty.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE
        view?.findViewById<NestedScrollView>(R.id.nestedScrollHome)?.scrollTo(0, 0)
    }
}