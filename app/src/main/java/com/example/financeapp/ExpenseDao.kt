package com.example.financeapp // ⚠️記得檢查這行

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    // 新增一筆
    @Insert
    suspend fun insert(expense: Expense)

    // 刪除一筆
    @Delete
    suspend fun delete(expense: Expense)

    // 抓取全部資料 (依照 ID 倒序排列，最新的在上面)
    // 使用 Flow 可以讓資料一變動，畫面就自動更新
    @Query("SELECT * FROM expense_table ORDER BY id DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    // ... 原本的 insert, delete ...

    // ⭐ 抓取特定月份 (輸入 "2024/01" 會自動變成 "2024/01%")
    @Query("SELECT * FROM expense_table WHERE date LIKE :yearMonth || '%' ORDER BY date DESC")
    fun getExpensesByMonth(yearMonth: String): Flow<List<Expense>>

    // ⭐ 修改總金額計算 (只算當月的)
    @Query("SELECT SUM(amount) FROM expense_table WHERE date LIKE :yearMonth || '%'")
    fun getTotalAmountByMonth(yearMonth: String): Flow<Int?>
}