package com.example.campusfinder.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.campusfinder.R
import com.example.campusfinder.db.DatabaseHelper

class DetailActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var itemId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)
        findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.detailToolbar)
            .setNavigationOnClickListener { finish() }
        supportActionBar?.title = "物品详情"

        dbHelper = DatabaseHelper(this)
        itemId = intent.getLongExtra("ITEM_ID", -1L)

        if (itemId == -1L) {
            Toast.makeText(this, "数据加载异常", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadDetail()
    }

    private fun loadDetail() {
        val item = dbHelper.getItemById(itemId)
        if (item == null) {
            Toast.makeText(this, "该记录不存在或已被删除", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val tvType = findViewById<TextView>(R.id.tvDetailType)
        val tvTitle = findViewById<TextView>(R.id.tvDetailTitle)
        val tvCategory = findViewById<TextView>(R.id.tvDetailCategory)
        val tvLocation = findViewById<TextView>(R.id.tvDetailLocation)
        val tvTime = findViewById<TextView>(R.id.tvDetailTime)
        val tvContact = findViewById<TextView>(R.id.tvDetailContact)
        val tvDesc = findViewById<TextView>(R.id.tvDetailDesc)
        val btnResolve = findViewById<Button>(R.id.btnMarkResolved)
        val btnDelete = findViewById<Button>(R.id.btnDelete)

        val typeLabel = if (item.type == "LOST") "【寻物启事】" else "【失物招领】"
        val statusLabel = if (item.isResolved) "（已完结）" else "（进行中）"

        tvType.text = "$typeLabel $statusLabel"
        tvTitle.text = item.title
        tvCategory.text = "物品分类：${item.category}"
        tvLocation.text = "相关地点：${item.location}"
        tvTime.text = "发布时间：${item.timestamp}"
        tvContact.text = "联系方式：${item.contact}"
        tvDesc.text = "详细描述：\n${item.description}"

        if (item.isResolved) {
            btnResolve.visibility = View.GONE
        } else {
            btnResolve.visibility = View.VISIBLE
            btnResolve.setOnClickListener {
                dbHelper.markAsResolved(itemId)
                Toast.makeText(this, "状态已更新为“已完结”", Toast.LENGTH_SHORT).show()
                loadDetail()
            }
        }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("删除确认")
                .setMessage("确定要删除这条记录吗？此操作无法撤销。")
                .setPositiveButton("删除") { _, _ ->
                    dbHelper.deleteItem(itemId)
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("取消", null)
                .show()
        }
    }
}