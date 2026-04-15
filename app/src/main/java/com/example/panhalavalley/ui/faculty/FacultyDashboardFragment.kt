package com.example.panhalavalley.ui.faculty

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.panhalavalley.R
import com.example.panhalavalley.databinding.FragmentFacultyDashboardBinding

class FacultyDashboardFragment : Fragment() {

    private var _binding: FragmentFacultyDashboardBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFacultyDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardManageStudents.setOnClickListener {
            findNavController().navigate(R.id.nav_manage_students)
        }

        binding.cardFacultyAttendance.setOnClickListener {
            findNavController().navigate(R.id.nav_take_attendance)
        }

        binding.cardFacultyResults.setOnClickListener {
            findNavController().navigate(R.id.nav_enter_results)
        }

        binding.cardSendNotice.setOnClickListener {
            // findNavController().navigate(R.id.nav_send_notice)
            Toast.makeText(context, "Notice module coming soon", Toast.LENGTH_SHORT).show()
        }

        binding.btnExportPDF.setOnClickListener {
            Toast.makeText(context, "PDF Generation feature coming soon", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
