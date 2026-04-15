package com.example.panhalavalley.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.panhalavalley.databinding.FragmentStudentFeesBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class FeesFragment : Fragment() {

    private var _binding: FragmentStudentFeesBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()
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
        fetchFeesData()
    }

    private fun fetchFeesData() {
        val userId = auth.currentUser?.uid ?: return
        
        // Assuming a "fees" document for each student
        db.collection("students").document(userId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val total = document.getLong("totalFees") ?: 0L
                    val paid = document.getLong("paidFees") ?: 0L
                    val pending = total - paid

                    binding.tvTotalFees.text = "$$total"
                    binding.tvPaidFees.text = "$$paid"
                    binding.tvPendingFees.text = "$$pending"
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
