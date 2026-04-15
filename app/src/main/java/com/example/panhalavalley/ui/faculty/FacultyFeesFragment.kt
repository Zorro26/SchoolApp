package com.example.panhalavalley.ui.faculty

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.panhalavalley.databinding.FragmentFacultyFeesBinding
import com.example.panhalavalley.models.User
import com.example.panhalavalley.viewmodel.FeeViewModel

class FacultyFeesFragment : Fragment() {

    private var _binding: FragmentFacultyFeesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FeeViewModel by viewModels()
    private var selectedStudent: User? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFacultyFeesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSearch.setOnClickListener {
            val query = binding.etSearchName.text.toString().trim()
            if (query.isNotEmpty()) {
                viewModel.searchStudents(query)
            }
        }

        binding.btnUpdateFees.setOnClickListener {
            val total = binding.etTotalFees.text.toString().toDoubleOrNull() ?: 0.0
            val paid = binding.etPaidFees.text.toString().toDoubleOrNull() ?: 0.0
            selectedStudent?.let { student ->
                viewModel.updateFee(student, total, paid)
            }
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.searchResults.observe(viewLifecycleOwner) { students ->
            if (students.isNotEmpty()) {
                showStudentSelectionDialog(students)
            } else {
                Toast.makeText(context, "No students found", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.studentFee.observe(viewLifecycleOwner) { fee ->
            fee?.let {
                binding.etTotalFees.setText(it.totalFees.toString())
                binding.etPaidFees.setText(it.paidFees.toString())
            }
        }

        viewModel.updateStatus.observe(viewLifecycleOwner) { result ->
            when (result) {
                is com.example.panhalavalley.utils.Result.Success -> {
                    Toast.makeText(context, "Fees updated successfully", Toast.LENGTH_SHORT).show()
                    viewModel.resetStatus()
                }
                is com.example.panhalavalley.utils.Result.Failure -> {
                    Toast.makeText(context, "Error: ${result.exception.message}", Toast.LENGTH_LONG).show()
                    viewModel.resetStatus()
                }
                null -> {}
            }
        }
    }

    private fun showStudentSelectionDialog(students: List<User>) {
        val names = students.map { "${it.name} (${it.classId})" }.toTypedArray()
        AlertDialog.Builder(requireContext())
            .setTitle("Select Student")
            .setItems(names) { _, which ->
                val student = students[which]
                selectedStudent = student
                binding.tvSelectedStudent.text = "Selected: ${student.name}"
                binding.btnUpdateFees.isEnabled = true
                viewModel.fetchStudentFee(student.uid)
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
