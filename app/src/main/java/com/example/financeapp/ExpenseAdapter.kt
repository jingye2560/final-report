package com.example.financeapp // ⚠️確認 package

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

// ⭐ 注意這裡多了一個參數：onDeleteClick
class ExpenseAdapter(
    private val onDeleteClick: (Expense) -> Unit
) : ListAdapter<Expense, ExpenseAdapter.ExpenseViewHolder>(WordsComparator()) {

    class ExpenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvName)
        val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete) // ⭐ 抓取刪除按鈕
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_expense, parent, false)
        return ExpenseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val current = getItem(position)
        holder.tvName.text = current.name
        holder.tvDate.text = current.date
        holder.tvAmount.text = "$${current.amount}"

        // ⭐ 當按下刪除鈕時，呼叫 MainActivity 傳進來的函式
        holder.btnDelete.setOnClickListener {
            onDeleteClick(current)
        }
    }

    class WordsComparator : DiffUtil.ItemCallback<Expense>() {
        override fun areItemsTheSame(oldItem: Expense, newItem: Expense): Boolean = oldItem === newItem
        override fun areContentsTheSame(oldItem: Expense, newItem: Expense): Boolean = oldItem.id == newItem.id
    }
}