package com.example.campusfinder.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.campusfinder.R
import com.example.campusfinder.db.DatabaseHelper

class ProfileFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var tvStats: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)
        dbHelper = DatabaseHelper(requireContext())
        tvStats = view.findViewById(R.id.tvStats)
        val btnReset = view.findViewById<Button>(R.id.btnResetData)

        btnReset.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("重置演示数据")
                .setMessage("确定要清空当前所有记录并恢复校园默认示例数据吗？")
                .setPositiveButton("确定") { _, _ ->
                    dbHelper.resetDemoData()
                    updateStats()
                    Toast.makeText(requireContext(), "已恢复示例数据", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("取消", null)
                .show()
        }

        return view
    }

    override fun onResume() {
        super.onResume()
        updateStats()
    }

    private fun updateStats() {
        val all = dbHelper.getAllItems()
        val resolvedCount = all.count { it.isResolved }
        val activeCount = all.size - resolvedCount
        val lostCount = all.count { it.type == "LOST" }
        val foundCount = all.count { it.type == "FOUND" }

        tvStats.text = """
            当前平台互助数据总览：
            
            • 总信息条数：${all.size} 条
            • 正在进行中：$activeCount 条
            • 已成功解决：$resolvedCount 条
            • 寻物启事：$lostCount 条 | 失物招领：$foundCount 条
        """.trimIndent()
    }
}