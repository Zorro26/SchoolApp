package com.example.panhalavalley.adapters

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.panhalavalley.databinding.ItemEnterMarksBinding
import com.example.panhalavalley.models.User

class EnterResultAdapter : RecyclerView.Adapter<EnterResultAdapter.ResultViewHolder>() {

    private val students = mutableListOf<User>()
    private val marksMap = mutableMapOf<String, Int>()

    fun setStudents(newStudents: List<User>) {
        students.clear()
        students.addAll(newStudents)
        notifyDataSetChanged()
    }

    fun getMarksMap(): Map<String, Int> = marksMap

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResultViewHolder {
        val binding = ItemEnterMarksBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ResultViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ResultViewHolder, position: Int) {
        holder.bind(students[position])
    }

    override fun getItemCount(): Int = students.size

    inner class ResultViewHolder(private val binding: ItemEnterMarksBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(student: User) {
            binding.tvStudentName.text = student.name
            
            // Handle marks input
            binding.etMarks.setText(marksMap[student.uid]?.toString() ?: "")
            
            binding.etMarks.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    val marks = s.toString().toIntOrNull() ?: 0
                    marksMap[student.uid] = marks
                }
                override fun afterTextChanged(s: Editable?) {}
            })
        }
    }
}
