package com.example.panhalavalley.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.panhalavalley.databinding.ItemAttendanceBinding
import com.example.panhalavalley.models.Attendance

/**
 * AttendanceAdapter for Students to view their attendance records.
 */
class AttendanceAdapter(private val attendanceList: List<Attendance>) :
    RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder>() {

    inner class AttendanceViewHolder(private val binding: ItemAttendanceBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(record: Attendance) {
            binding.tvDate.text = record.date
            binding.tvStatus.text = record.status
            
            val context = binding.root.context
            val color = if (record.status == "Present") {
                android.R.color.holo_green_dark
            } else {
                android.R.color.holo_red_dark
            }
            binding.tvStatus.setTextColor(context.getColor(color))
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AttendanceViewHolder {
        val binding = ItemAttendanceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AttendanceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AttendanceViewHolder, position: Int) {
        holder.bind(attendanceList[position])
    }

    override fun getItemCount(): Int = attendanceList.size
}
