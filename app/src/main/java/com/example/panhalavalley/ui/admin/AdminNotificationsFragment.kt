package com.example.panhalavalley.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.panhalavalley.databinding.FragmentAdminNotificationsBinding
import com.example.panhalavalley.models.Notification
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class AdminNotificationsFragment : Fragment() {

    private var _binding: FragmentAdminNotificationsBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminNotificationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val targets = arrayOf("All", "Student", "Faculty")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, targets)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerTarget.adapter = adapter

        binding.btnSendNotice.setOnClickListener {
            sendNotice()
        }
    }

    private fun sendNotice() {
        val title = binding.etNoticeTitle.text.toString().trim()
        val message = binding.etNoticeMessage.text.toString().trim()
        val target = binding.spinnerTarget.selectedItem.toString()

        if (title.isEmpty() || message.isEmpty()) {
            Toast.makeText(context, "Please enter all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val date = dateFormat.format(Date())

        val notification = Notification(title, message, target, date)

        db.collection("notifications").add(notification)
            .addOnSuccessListener {
                Toast.makeText(context, "Notification sent successfully", Toast.LENGTH_SHORT).show()
                binding.etNoticeTitle.text?.clear()
                binding.etNoticeMessage.text?.clear()
            }
            .addOnFailureListener {
                Toast.makeText(context, "Failed to send notification", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
