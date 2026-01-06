package com.example.financeapp // ⚠️ 請確認 package

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private lateinit var adapter: ExpenseAdapter
    private lateinit var tvTotal: TextView
    private lateinit var tvCurrentMonth: TextView

    // 用來記錄目前選到的月份 (Calendar物件)
    private var currentCalendar = Calendar.getInstance()
    // 用來記錄目前正在觀察資料庫的任務 (方便切換月份時取消舊的任務)
    private var dataJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        database = AppDatabase.getDatabase(this)
        tvTotal = findViewById(R.id.tvTotalBalance)
        tvCurrentMonth = findViewById(R.id.tvCurrentMonth)

        // 1. 設定 RecyclerView (包含刪除功能)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)

        // ⭐ 這裡傳入刪除的邏輯：當 User 按垃圾桶 -> 顯示確認視窗 -> 刪除
        adapter = ExpenseAdapter { expense ->
            showDeleteDialog(expense)
        }

        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 2. 設定按鈕事件
        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener { showAddDialog() }

        // ⭐ 月份切換按鈕
        findViewById<ImageButton>(R.id.btnPrevMonth).setOnClickListener {
            currentCalendar.add(Calendar.MONTH, -1) // 上個月
            loadExpensesForMonth()
        }
        findViewById<ImageButton>(R.id.btnNextMonth).setOnClickListener {
            currentCalendar.add(Calendar.MONTH, 1) // 下個月
            loadExpensesForMonth()
        }

        // 3. 一開始先載入當月資料
        loadExpensesForMonth()
    }

    // ⭐ 核心功能：載入該月份的資料
    private fun loadExpensesForMonth() {
        // 先格式化月份字串，例如 "2024/01"
        val dateFormat = SimpleDateFormat("yyyy/MM", Locale.getDefault())
        val monthString = dateFormat.format(currentCalendar.time)

        // 更新畫面上的月份文字
        tvCurrentMonth.text = monthString

        // 取消舊的監聽任務 (避免同時監聽兩個月份)
        dataJob?.cancel()

        // 開始新的監聽任務
        dataJob = lifecycleScope.launch {
            // 監聽列表
            launch {
                database.expenseDao().getExpensesByMonth(monthString).collect { list ->
                    adapter.submitList(list)
                }
            }
            // 監聽總金額
            launch {
                database.expenseDao().getTotalAmountByMonth(monthString).collect { total ->
                    tvTotal.text = "$${total ?: 0}" // 如果是 null 就顯示 0
                }
            }
        }
    }

    private fun showAddDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_expense, null)
        val etName = dialogView.findViewById<EditText>(R.id.etName)
        val etAmount = dialogView.findViewById<EditText>(R.id.etAmount)

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("新增") { _, _ ->
                val name = etName.text.toString()
                val amountText = etAmount.text.toString()
                if (name.isNotEmpty() && amountText.isNotEmpty()) {
                    val amount = amountText.toInt()
                    // 儲存時，我們使用目前選中的月份日期，還是當下真實日期？
                    // 通常記帳是記「當下」，所以這裡用真實日期 Date()
                    // 但如果你想讓使用者補記舊帳，可以用 currentCalendar.time
                    saveExpense(name, amount)
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun saveExpense(name: String, amount: Int) {
        lifecycleScope.launch(Dispatchers.IO) {
            // 這裡我設定為：新增時，日期預設為「目前選中的月份的今天」
            // 這樣你切換到 2月，新增的資料就會在 2月，比較方便測試
            // 如果你想改成永遠是「今天」，就把 currentCalendar.time 改成 Date()
            val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
            val dateStr = dateFormat.format(currentCalendar.time)

            val newExpense = Expense(name = name, amount = amount, type = "一般", date = dateStr)
            database.expenseDao().insert(newExpense)
        }
    }

    // ⭐ 顯示確認刪除視窗
    private fun showDeleteDialog(expense: Expense) {
        AlertDialog.Builder(this)
            .setTitle("刪除確認")
            .setMessage("確定要刪除「${expense.name}」這筆資料嗎？")
            .setPositiveButton("刪除") { _, _ ->
                lifecycleScope.launch(Dispatchers.IO) {
                    database.expenseDao().delete(expense)
                }
                Toast.makeText(this, "已刪除", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消", null)
            .show()
    }
}