package com.example.campusfinder.model

import java.io.Serializable

data class LostItem(
    val id: Long = 0,
    val type: String,          // "LOST" (寻物) 或 "FOUND" (招领)
    val title: String,         // 物品名称
    val category: String,      // 分类：证件/电子产品/生活用品/书籍/其他
    val location: String,      // 地点：如 E2 图书馆、S4 宿舍楼下
    val description: String,   // 详细描述
    val contact: String,       // 联系方式（微信号/电话/邮箱）
    val timestamp: String,     // 发布时间
    val isResolved: Boolean = false // 是否已解决
) : Serializable