package com.example.panhalavalley.ui.faculty

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.panhalavalley.adapters.TakeAttendanceAdapter
import com.example.panhalavalley.databinding.FragmentTakeAttendanceBinding
import com.example.panhalavalley.models.Attendance
import com.example.panhalavalley.models.User
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class TakeAttendanceFragment : Fragment() {

    private var _binding: FragmentTakeAttendanceBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()
    private val studentList = mutableListOf<User>()
    private lateinit var adapter: TakeAttendanceAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTakeAttendanceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val currentDate = dateFormat.format(Date())
        binding.tvCurrentDate.text = "Date: $currentDate"

        adapter = TakeAttendanceAdapter(studentList)
        binding.rvAttendanceList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAttendanceList.adapter = adapter

        fetchStudents()

        binding.btnSubmitAttendance.setOnClickListener {
            submitAttendance(currentDate)
        }
    }

    private fun fetchStudents() {
        db.collection("users")
            .whereEqualTo("role", "Student")
            .get()
            .addOnSuccessListener { documents ->
                studentList.clear()
                for (doc in documents) {
                    val student = doc.toObject(User::class.java)
                    studentList.add(student)
                }
                adapter.notifyDataSetChanged()
            }
    }

    private fun submitAttendance(date: String) {
        val batch = db.batch()
        val absentIds = adapter.getAbsentIds()

        studentList.forEach { student ->
            val status = if (absentIds.contains(student.uid)) "Absent" else "Present"
            val attendance = Attendance(student.uid, date, status)
            
            // Generate a unique ID for attendance (studentId_date)
            val docRef = db.collection("attendance").document("${student.uid}_$date")
            batch.set(docRef, attendance)
        }

        batch.commit().addOnSuccessListener {
            Toast.makeText(context, "Attendance submitted successfully", Toast.LENGTH_SHORT).show()
        }.addOnFailureListener {
            Toast.makeText(context, "Failed to submit attendance", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
