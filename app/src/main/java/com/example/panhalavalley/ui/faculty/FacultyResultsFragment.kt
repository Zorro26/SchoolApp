package com.example.panhalavalley.ui.faculty

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.panhalavalley.adapters.EnterResultAdapter
import com.example.panhalavalley.databinding.FragmentFacultyResultsBinding
import com.example.panhalavalley.viewmodel.ResultViewModel

class FacultyResultsFragment : Fragment() {

    private var _binding: FragmentFacultyResultsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ResultViewModel by viewModels()
    private lateinit var adapter: EnterResultAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFacultyResultsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()

        // Fetch students for a specific class - in real app, get from faculty profile or dropdown
        viewModel.fetchStudents("Class_10") 

        binding.btnSubmitResults.setOnClickListener {
            val subject = binding.etSubjectName.text.toString().trim()
            val totalMarks = binding.etTotalMarks.text.toString().toIntOrNull() ?: 100
            val marksMap = adapter.getMarksMap()
            val students = viewModel.students.value ?: emptyList()

            if (subject.isEmpty()) {
                Toast.makeText(context, "Please enter subject name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.submitResults(subject, totalMarks, marksMap, students)
        }
    }

    private fun setupRecyclerView() {
        adapter = EnterResultAdapter()
        binding.rvStudentResults.layoutManager = LinearLayoutManager(requireContext())
        binding.rvStudentResults.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.students.observe(viewLifecycleOwner) { students ->
            adapter.setStudents(students)
        }

        viewModel.submitStatus.observe(viewLifecycleOwner) { result ->
            when (result) {
                is com.example.panhalavalley.utils.Result.Success -> {
                    Toast.makeText(context, "Results uploaded successfully", Toast.LENGTH_SHORT).show()
                    binding.etSubjectName.text?.clear()
                    viewModel.resetStatus()
                }
                is com.example.panhalavalley.utils.Result.Failure -> {
                    Toast.makeText(context, "Error: ${result.exception.message}", Toast.LENGTH_LONG).show()
                }
                null -> {}
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
