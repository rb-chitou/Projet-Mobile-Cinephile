package com.example.cinephile.ui.quiz

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cinephile.R
import com.example.cinephile.data.database.entities.QuizEntity

class QuizAdapter(
    private var quizzes: List<QuizEntity>,
    private val onClick: (QuizEntity) -> Unit,
    private val onDelete: (QuizEntity) -> Unit
) : RecyclerView.Adapter<QuizAdapter.QuizViewHolder>() {

    inner class QuizViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTv: TextView = itemView.findViewById(R.id.quiz_name_tv)
        val deleteBtn: ImageButton = itemView.findViewById(R.id.delete_btn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuizViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_quiz, parent, false)
        return QuizViewHolder(view)
    }

    override fun onBindViewHolder(holder: QuizViewHolder, position: Int) {
        val quiz = quizzes[position]
        holder.nameTv.text = quiz.name
        holder.itemView.setOnClickListener { onClick(quiz) }
        holder.deleteBtn.setOnClickListener { onDelete(quiz) }
    }

    override fun getItemCount() = quizzes.size

    fun updateList(newList: List<QuizEntity>) {
        quizzes = newList
        notifyDataSetChanged()
    }
}