package com.example.panhalavalley.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.panhalavalley.R
import com.example.panhalavalley.models.User

class TakeAttendanceAdapter(
    private val students: List<User>
) : RecyclerView.Adapter<TakeAttendanceAdapter.AttendanceViewHolder>() {

    private val absentStudentIds = mutableSetOf<String>()

    class AttendanceViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvStudentNameMark)
        val cbAbsent: CheckBox = view.findViewById(R.id.cbAbsent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AttendanceViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_attendance_mark, parent, false)
        return AttendanceViewHolder(view)
    }

    override fun onBindViewHolder(holder: AttendanceViewHolder, position: Int) {
        val student = students[position]
        holder.tvName.text = student.name
        
        // Reset state
        holder.cbAbsent.setOnCheckedChangeListener(null)
        holder.cbAbsent.isChecked = absentStudentIds.contains(student.uid)
        
        holder.cbAbsent.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                absentStudentIds.add(student.uid)
            } else {
                absentStudentIds.remove(student.uid)
            }
        }
    }

    override fun getItemCount() = students.size

    fun getAbsentIds(): Set<String> = absentStudentIds
}
