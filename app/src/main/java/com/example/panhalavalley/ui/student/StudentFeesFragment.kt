package com.example.panhalavalley.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.panhalavalley.databinding.FragmentStudentFeesBinding
import com.example.panhalavalley.viewmodel.FeeViewModel
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*

class StudentFeesFragment : Fragment() {

    private var _binding: FragmentStudentFeesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FeeViewModel by viewModels()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentFeesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth.currentUser?.uid?.let { uid ->
            viewModel.fetchStudentFee(uid)
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.studentFee.observe(viewLifecycleOwner) { fee ->
            fee?.let {
                binding.tvTotalFees.text = "$${String.format("%.2f", it.totalFees)}"
                binding.tvPaidFees.text = "$${String.format("%.2f", it.paidFees)}"
                binding.tvPendingFees.text = "$${String.format("%.2f", it.pendingFees)}"
                
                val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
                binding.tvLastUpdated.text = "Last updated: ${sdf.format(Date(it.lastUpdated))}"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
