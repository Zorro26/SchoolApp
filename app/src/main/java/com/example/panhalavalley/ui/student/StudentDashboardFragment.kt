package com.example.panhalavalley.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.panhalavalley.R
import com.example.panhalavalley.databinding.FragmentStudentDashboardBinding
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.example.panhalavalley.models.Notification

class StudentDashboardFragment : Fragment() {

    private var _binding: FragmentStudentDashboardBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupClickListeners()
        fetchLatestNotification()
    }

    private fun setupClickListeners() {
        binding.cardAttendance.setOnClickListener {
            findNavController().navigate(R.id.nav_attendance)
        }
        binding.cardResult.setOnClickListener {
            findNavController().navigate(R.id.nav_results)
        }
        binding.cardMessages.setOnClickListener {
            findNavController().navigate(R.id.nav_messages)
        }
        binding.cardFees.setOnClickListener {
            findNavController().navigate(R.id.nav_fees)
        }
    }

    private fun fetchLatestNotification() {
        db.collection("notifications")
            .orderBy("date", Query.Direction.DESCENDING)
            .limit(1)
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    val notification = documents.documents[0].toObject(Notification::class.java)
                    binding.tvNotificationTitle.text = notification?.title
                    binding.tvNotificationBody.text = notification?.message
                } else {
                    binding.tvNotificationTitle.text = "No Notifications"
                    binding.tvNotificationBody.text = "You're all caught up!"
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
