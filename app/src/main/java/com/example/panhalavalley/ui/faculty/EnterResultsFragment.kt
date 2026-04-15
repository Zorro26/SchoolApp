package com.example.panhalavalley.ui.faculty

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.panhalavalley.adapters.EnterResultAdapter
import com.example.panhalavalley.databinding.FragmentEnterResultsBinding
import com.example.panhalavalley.models.Result
import com.example.panhalavalley.models.User
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class EnterResultsFragment : Fragment() {

    private var _binding: FragmentEnterResultsBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()
    private val studentList = mutableListOf<User>()
    private lateinit var adapter: EnterResultAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEnterResultsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = EnterResultAdapter()
        binding.rvStudentResults.layoutManager = LinearLayoutManager(requireContext())
        binding.rvStudentResults.adapter = adapter

        adapter.setStudents(studentList)

        fetchStudents()

        binding.btnSubmitResults.setOnClickListener {
            submitResults()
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

    private fun submitResults() {
        val subject = binding.etSubjectName.text.toString().trim()
        val totalMarksStr = binding.etTotalMarks.text.toString().trim()
        
        if (subject.isEmpty() || totalMarksStr.isEmpty()) {
            Toast.makeText(context, "Please enter subject and total marks", Toast.LENGTH_SHORT).show()
            return
        }

        val totalMarks = totalMarksStr.toIntOrNull() ?: 100
        val marksMap = adapter.getMarksMap()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val currentDate = dateFormat.format(Date())

        val batch = db.batch()
        
        studentList.forEach { student ->
            val marks = marksMap[student.uid] ?: 0
            val result = Result(
                studentId = student.uid,
                subject = subject,
                marksObtained = marks,
                totalMarks = totalMarks,
                date = currentDate
            )
            val docRef = db.collection("results").document("${student.uid}_${subject}_${currentDate}")
            batch.set(docRef, result)
        }

        batch.commit().addOnSuccessListener {
            Toast.makeText(context, "Results submitted successfully", Toast.LENGTH_SHORT).show()
            binding.etSubjectName.text?.clear()
        }.addOnFailureListener {
            Toast.makeText(context, "Failed to submit results", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
