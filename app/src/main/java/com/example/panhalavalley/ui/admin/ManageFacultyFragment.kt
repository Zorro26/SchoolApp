package com.example.panhalavalley.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.panhalavalley.adapters.FacultyStudentAdapter
import com.example.panhalavalley.databinding.FragmentManageFacultyBinding
import com.example.panhalavalley.models.User
import com.google.firebase.firestore.FirebaseFirestore

class ManageFacultyFragment : Fragment() {

    private var _binding: FragmentManageFacultyBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()
    private val facultyList = mutableListOf<User>()
    private lateinit var adapter: FacultyStudentAdapter // Reusing adapter since UI is similar

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentManageFacultyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = FacultyStudentAdapter(
            facultyList,
            onEditClick = { faculty -> editFaculty(faculty) },
            onDeleteClick = { faculty -> deleteFaculty(faculty) }
        )
        binding.rvFaculty.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFaculty.adapter = adapter

        fetchFaculty()

        binding.btnAddFaculty.setOnClickListener {
            Toast.makeText(context, "Add Faculty Dialog", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchFaculty() {
        db.collection("users")
            .whereEqualTo("role", "Faculty")
            .get()
            .addOnSuccessListener { documents ->
                facultyList.clear()
                for (doc in documents) {
                    val faculty = doc.toObject(User::class.java)
                    facultyList.add(faculty)
                }
                adapter.notifyDataSetChanged()
            }
    }

    private fun editFaculty(faculty: User) {
        Toast.makeText(context, "Edit ${faculty.name}", Toast.LENGTH_SHORT).show()
    }

    private fun deleteFaculty(faculty: User) {
        db.collection("users").document(faculty.uid).delete()
            .addOnSuccessListener {
                Toast.makeText(context, "Faculty removed", Toast.LENGTH_SHORT).show()
                fetchFaculty()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
