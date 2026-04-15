package com.example.panhalavalley.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.panhalavalley.databinding.ItemStudentResultBinding
import com.example.panhalavalley.models.Result

class StudentResultAdapter : RecyclerView.Adapter<StudentResultAdapter.ResultViewHolder>() {

    private val results = mutableListOf<Result>()

    fun setResults(newResults: List<Result>) {
        results.clear()
        results.addAll(newResults)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResultViewHolder {
        val binding = ItemStudentResultBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ResultViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ResultViewHolder, position: Int) {
        holder.bind(results[position])
    }

    override fun getItemCount(): Int = results.size

    inner class ResultViewHolder(private val binding: ItemStudentResultBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(result: Result) {
            binding.tvSubject.text = result.subject
            binding.tvDate.text = "Date: ${result.date}"
            binding.tvMarks.text = "${result.marksObtained}/${result.totalMarks}"
            
            val percentage = (result.marksObtained.toDouble() / result.totalMarks.toDouble()) * 100
            binding.tvPercentage.text = String.format("%.1f%%", percentage)
        }
    }
}
