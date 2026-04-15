package com.example.panhalavalley.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.panhalavalley.R
import com.example.panhalavalley.models.Result

class ResultAdapter(private val resultList: List<Result>) :
    RecyclerView.Adapter<ResultAdapter.ResultViewHolder>() {

    class ResultViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvSubject: TextView = view.findViewById(R.id.tvSubject)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvMarks: TextView = view.findViewById(R.id.tvMarks)
        val tvTotalMarks: TextView = view.findViewById(R.id.tvTotalMarks)
        val tvPercentage: TextView = view.findViewById(R.id.tvPercentage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResultViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_result, parent, false)
        return ResultViewHolder(view)
    }

    override fun onBindViewHolder(holder: ResultViewHolder, position: Int) {
        val result = resultList[position]
        holder.tvSubject.text = result.subject
        holder.tvDate.text = result.date
        holder.tvMarks.text = result.marksObtained.toString()
        holder.tvTotalMarks.text = result.totalMarks.toString()
        
        val percentage = (result.marksObtained.toFloat() / result.totalMarks.toFloat() * 100).toInt()
        holder.tvPercentage.text = "$percentage%"
    }

    override fun getItemCount() = resultList.size
}
