package com.example.financeapp // ⚠️注意：這行要改成你自己的 package 名稱 (通常檔案最上面那行就是了)

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expense_table")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,         // 自動產生的編號 (不用自己填)

    val name: String,        // 消費項目 (例如：午餐)
    val amount: Int,         // 金額 (例如：100)
    val type: String,        // 類別 (例如：飲食、交通)
    val date: String         // 日期 (例如：2024/01/01)
)