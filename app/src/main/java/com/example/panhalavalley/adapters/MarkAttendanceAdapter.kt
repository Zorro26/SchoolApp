package com.example.panhalavalley.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.panhalavalley.databinding.ItemMarkAttendanceBinding
import com.example.panhalavalley.models.User

class MarkAttendanceAdapter(private val students: List<User>) :
    RecyclerView.Adapter<MarkAttendanceAdapter.ViewHolder>() {

    // Set to keep track of absent student IDs
    private val absentStudentIds = mutableSetOf<String>()

    inner class ViewHolder(private val binding: ItemMarkAttendanceBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(student: User) {
            binding.tvStudentName.text = student.name
            
            // Unbind listener before setting checked state to avoid recursion
            binding.cbAbsent.setOnCheckedChangeListener(null)
            binding.cbAbsent.isChecked = absentStudentIds.contains(student.uid)
            
            binding.cbAbsent.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) absentStudentIds.add(student.uid)
                else absentStudentIds.remove(student.uid)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMarkAttendanceBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(students[position])
    }

    override fun getItemCount() = students.size

    /**
     * Returns the list of IDs marked as absent.
     */
    fun getAbsentIds(): Set<String> = absentStudentIds
}
