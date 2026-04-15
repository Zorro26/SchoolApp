package com.example.panhalavalley.ui.faculty

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.panhalavalley.adapters.FacultyStudentAdapter
import com.example.panhalavalley.databinding.FragmentManageStudentsBinding
import com.example.panhalavalley.models.User
import com.google.firebase.firestore.FirebaseFirestore

class ManageStudentsFragment : Fragment() {

    private var _binding: FragmentManageStudentsBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()
    private val studentList = mutableListOf<User>()
    private lateinit var adapter: FacultyStudentAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentManageStudentsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = FacultyStudentAdapter(
            studentList,
            onEditClick = { student -> editStudent(student) },
            onDeleteClick = { student -> deleteStudent(student) }
        )
        binding.rvStudents.layoutManager = LinearLayoutManager(requireContext())
        binding.rvStudents.adapter = adapter

        fetchStudents()

        binding.btnAddStudent.setOnClickListener {
            // In a real app, open a dialog or new fragment to add student
            Toast.makeText(context, "Add Student Dialog would open here", Toast.LENGTH_SHORT).show()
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

    private fun editStudent(student: User) {
        Toast.makeText(context, "Edit ${student.name}", Toast.LENGTH_SHORT).show()
    }

    private fun deleteStudent(student: User) {
        db.collection("users").document(student.uid).delete()
            .addOnSuccessListener {
                Toast.makeText(context, "Student deleted", Toast.LENGTH_SHORT).show()
                fetchStudents()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
