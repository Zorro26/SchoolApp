package com.example.panhalavalley.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.panhalavalley.adapters.ResultAdapter
import com.example.panhalavalley.databinding.FragmentStudentResultsBinding
import com.example.panhalavalley.models.Result
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ResultsFragment : Fragment() {

    private var _binding: FragmentStudentResultsBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val resultList = mutableListOf<Result>()
    private lateinit var adapter: ResultAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentResultsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = ResultAdapter(resultList)
        binding.rvResults.layoutManager = LinearLayoutManager(requireContext())
        binding.rvResults.adapter = adapter

        fetchResults()
    }

    private fun fetchResults() {
        val userId = auth.currentUser?.uid ?: return

        db.collection("results")
            .whereEqualTo("studentId", userId)
            .get()
            .addOnSuccessListener { documents ->
                resultList.clear()
                for (doc in documents) {
                    val result = doc.toObject(Result::class.java)
                    resultList.add(result)
                }
                resultList.sortByDescending { it.date }
                adapter.notifyDataSetChanged()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
