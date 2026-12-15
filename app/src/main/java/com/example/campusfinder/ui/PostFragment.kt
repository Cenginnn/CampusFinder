package com.example.campusfinder.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.campusfinder.MainActivity
import com.example.campusfinder.R
import com.example.campusfinder.db.DatabaseHelper
import com.example.campusfinder.model.LostItem

class PostFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_post, container, false)
        dbHelper = DatabaseHelper(requireContext())

        val rgType = view.findViewById<RadioGroup>(R.id.rgPostType)
        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val spinnerCategory = view.findViewById<Spinner>(R.id.spinnerCategory)
        val etLocation = view.findViewById<EditText>(R.id.etLocation)
        val etContact = view.findViewById<EditText>(R.id.etContact)
        val etDescription = view.findViewById<EditText>(R.id.etDescription)
        val btnSubmit = view.findViewById<Button>(R.id.btnSubmit)

        val categories = arrayOf("证件", "电子产品", "生活用品", "书籍文具", "其他")
        spinnerCategory.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            categories
        )

        btnSubmit.setOnClickListener {
            val type = if (rgType.checkedRadioButtonId == R.id.rbPostLost) "LOST" else "FOUND"
            val title = etTitle.text.toString().trim()
            val category = spinnerCategory.selectedItem.toString()
            val location = etLocation.text.toString().trim()
            val contact = etContact.text.toString().trim()
            val description = etDescription.text.toString().trim()

            // 输入验证与错误处理
            if (title.isEmpty()) {
                etTitle.error = "请输入物品名称"
                etTitle.requestFocus()
                return@setOnClickListener
            }
            if (location.isEmpty()) {
                etLocation.error = "请输入丢失或拾获地点"
                etLocation.requestFocus()
                return@setOnClickListener
            }
            if (contact.isEmpty() || contact.length < 4) {
                etContact.error = "请输入有效的联系方式（微信/电话/邮箱）"
                etContact.requestFocus()
                return@setOnClickListener
            }

            val newItem = LostItem(
                type = type,
                title = title,
                category = category,
                location = location,
                description = if (description.isEmpty()) "暂无额外补充描述" else description,
                contact = contact,
                timestamp = ""
            )

            val rowId = dbHelper.insertItem(newItem)
            if (rowId != -1L) {
                Toast.makeText(requireContext(), "发布成功！", Toast.LENGTH_SHORT).show()
                (activity as? MainActivity)?.switchToHomeTab()
            } else {
                Toast.makeText(requireContext(), "保存失败，请重试", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }
}