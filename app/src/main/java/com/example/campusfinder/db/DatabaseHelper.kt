package com.example.campusfinder.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.campusfinder.model.LostItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "campus_finder.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_ITEMS = "lost_items"
        private const val COL_ID = "id"
        private const val COL_TYPE = "type"
        private const val COL_TITLE = "title"
        private const val COL_CATEGORY = "category"
        private const val COL_LOCATION = "location"
        private const val COL_DESC = "description"
        private const val COL_CONTACT = "contact"
        private const val COL_TIME = "timestamp"
        private const val COL_RESOLVED = "is_resolved"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_ITEMS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TYPE TEXT NOT NULL,
                $COL_TITLE TEXT NOT NULL,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_LOCATION TEXT NOT NULL,
                $COL_DESC TEXT,
                $COL_CONTACT TEXT NOT NULL,
                $COL_TIME TEXT NOT NULL,
                $COL_RESOLVED INTEGER DEFAULT 0
            )
        """.trimIndent()
        db.execSQL(createTable)
        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ITEMS")
        onCreate(db)
    }

    // 预置校园真实场景示例数据，方便演示与测试
    private fun seedInitialData(db: SQLiteDatabase) {
        val samples = listOf(
            LostItem(
                type = "FOUND",
                title = "黑色 AirPods Pro 耳机盒",
                category = "电子产品",
                location = "E2 图书馆 3 楼自习区",
                description = "下午 4 点在靠窗座位发现，外壳贴有蓝色贴纸，已交至二楼服务台。",
                contact = "WeChat: um_helper01",
                timestamp = "2026-12-14 16:20",
                isResolved = false
            ),
            LostItem(
                type = "LOST",
                title = "学生证（姓名：陈同学）",
                category = "证件",
                location = "E4 教学楼 102 教室至巴士站沿途",
                description = "装在透明卡套里，里面还有一张澳门通，急用！捡到请务必联系。",
                contact = "Tel: 66881234",
                timestamp = "2026-12-15 09:45",
                isResolved = false
            ),
            LostItem(
                type = "FOUND",
                title = "深蓝色折叠雨伞",
                category = "生活用品",
                location = "N21 科研大楼一楼大厅伞架",
                description = "木质手柄，昨天雨停后遗留在门口伞架旁。",
                contact = "Email: dc22015@um.edu.mo",
                timestamp = "2026-12-13 18:10",
                isResolved = true
            )
        )
        for (item in samples) {
            val values = ContentValues().apply {
                put(COL_TYPE, item.type)
                put(COL_TITLE, item.title)
                put(COL_CATEGORY, item.category)
                put(COL_LOCATION, item.location)
                put(COL_DESC, item.description)
                put(COL_CONTACT, item.contact)
                put(COL_TIME, item.timestamp)
                put(COL_RESOLVED, if (item.isResolved) 1 else 0)
            }
            db.insert(TABLE_ITEMS, null, values)
        }
    }

    fun insertItem(item: LostItem): Long {
        val db = writableDatabase
        val currentTime = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        val values = ContentValues().apply {
            put(COL_TYPE, item.type)
            put(COL_TITLE, item.title)
            put(COL_CATEGORY, item.category)
            put(COL_LOCATION, item.location)
            put(COL_DESC, item.description)
            put(COL_CONTACT, item.contact)
            put(COL_TIME, currentTime)
            put(COL_RESOLVED, 0)
        }
        return db.insert(TABLE_ITEMS, null, values)
    }

    fun getAllItems(typeFilter: String = "ALL", keyword: String = ""): List<LostItem> {
        val list = mutableListOf<LostItem>()
        val db = readableDatabase

        val selectionParts = mutableListOf<String>()
        val selectionArgs = mutableListOf<String>()

        if (typeFilter != "ALL") {
            selectionParts.add("$COL_TYPE = ?")
            selectionArgs.add(typeFilter)
        }
        if (keyword.isNotBlank()) {
            selectionParts.add("($COL_TITLE LIKE ? OR $COL_LOCATION LIKE ? OR $COL_DESC LIKE ?)")
            val pattern = "%${keyword.trim()}%"
            selectionArgs.add(pattern)
            selectionArgs.add(pattern)
            selectionArgs.add(pattern)
        }

        val selection = if (selectionParts.isEmpty()) null else selectionParts.joinToString(" AND ")
        val args = if (selectionArgs.isEmpty()) null else selectionArgs.toTypedArray()

        val cursor = db.query(
            TABLE_ITEMS,
            null,
            selection,
            args,
            null,
            null,
            "$COL_RESOLVED ASC, $COL_ID DESC"
        )

        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    LostItem(
                        id = it.getLong(it.getColumnIndexOrThrow(COL_ID)),
                        type = it.getString(it.getColumnIndexOrThrow(COL_TYPE)),
                        title = it.getString(it.getColumnIndexOrThrow(COL_TITLE)),
                        category = it.getString(it.getColumnIndexOrThrow(COL_CATEGORY)),
                        location = it.getString(it.getColumnIndexOrThrow(COL_LOCATION)),
                        description = it.getString(it.getColumnIndexOrThrow(COL_DESC)) ?: "",
                        contact = it.getString(it.getColumnIndexOrThrow(COL_CONTACT)),
                        timestamp = it.getString(it.getColumnIndexOrThrow(COL_TIME)),
                        isResolved = it.getInt(it.getColumnIndexOrThrow(COL_RESOLVED)) == 1
                    )
                )
            }
        }
        return list
    }

    fun getItemById(id: Long): LostItem? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_ITEMS,
            null,
            "$COL_ID = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )
        cursor.use {
            if (it.moveToFirst()) {
                return LostItem(
                    id = it.getLong(it.getColumnIndexOrThrow(COL_ID)),
                    type = it.getString(it.getColumnIndexOrThrow(COL_TYPE)),
                    title = it.getString(it.getColumnIndexOrThrow(COL_TITLE)),
                    category = it.getString(it.getColumnIndexOrThrow(COL_CATEGORY)),
                    location = it.getString(it.getColumnIndexOrThrow(COL_LOCATION)),
                    description = it.getString(it.getColumnIndexOrThrow(COL_DESC)) ?: "",
                    contact = it.getString(it.getColumnIndexOrThrow(COL_CONTACT)),
                    timestamp = it.getString(it.getColumnIndexOrThrow(COL_TIME)),
                    isResolved = it.getInt(it.getColumnIndexOrThrow(COL_RESOLVED)) == 1
                )
            }
        }
        return null
    }

    fun markAsResolved(id: Long): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_RESOLVED, 1)
        }
        return db.update(TABLE_ITEMS, values, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun deleteItem(id: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_ITEMS, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun resetDemoData() {
        val db = writableDatabase
        db.execSQL("DELETE FROM $TABLE_ITEMS")
        seedInitialData(db)
    }
}