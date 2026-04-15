package com.example.panhalavalley.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.panhalavalley.adapters.StudentResultAdapter
import com.example.panhalavalley.databinding.FragmentStudentResultsBinding
import com.example.panhalavalley.viewmodel.ResultViewModel
import com.google.firebase.auth.FirebaseAuth

class StudentResultsFragment : Fragment() {

    private var _binding: FragmentStudentResultsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ResultViewModel by viewModels()
    private val auth = FirebaseAuth.getInstance()
    private lateinit var adapter: StudentResultAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentResultsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()

        auth.currentUser?.uid?.let { uid ->
            viewModel.fetchStudentResults(uid)
        }
    }

    private fun setupRecyclerView() {
        adapter = StudentResultAdapter()
        binding.rvResults.layoutManager = LinearLayoutManager(requireContext())
        binding.rvResults.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.results.observe(viewLifecycleOwner) { results ->
            adapter.setResults(results)
            calculateAndShowStats(results)
            
            // Add download button click listener
            binding.cardStats.setOnClickListener {
                generateAndDownloadPdf(results)
            }
        }
    }

    private fun generateAndDownloadPdf(results: List<com.example.panhalavalley.models.Result>) {
        val userName = auth.currentUser?.displayName ?: "Student"
        val path = com.example.panhalavalley.utils.PdfGenerator.generateResultPdf(requireContext(), userName, results)
        
        if (path != null) {
            android.widget.Toast.makeText(context, "PDF saved to: $path", android.widget.Toast.LENGTH_LONG).show()
            openPdf(path)
        } else {
            android.widget.Toast.makeText(context, "Failed to generate PDF", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun openPdf(path: String) {
        val file = java.io.File(path)
        val uri = androidx.core.content.FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.provider",
            file
        )
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW)
        intent.setDataAndType(uri, "application/pdf")
        intent.flags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
        startActivity(android.content.Intent.createChooser(intent, "Open PDF"))
    }

    private fun calculateAndShowStats(results: List<com.example.panhalavalley.models.Result>) {
        if (results.isEmpty()) return

        var totalObtained = 0
        var totalPossible = 0

        results.forEach {
            totalObtained += it.marksObtained
            totalPossible += it.totalMarks
        }

        val overallPercentage = (totalObtained.toDouble() / totalPossible.toDouble()) * 100
        binding.tvTotalPercentage.text = String.format("%.1f%%", overallPercentage)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
