package com.example.panhalavalley.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.panhalavalley.adapters.AttendanceAdapter
import com.example.panhalavalley.databinding.FragmentStudentAttendanceBinding
import com.example.panhalavalley.utils.AbsentDecorator
import com.example.panhalavalley.viewmodel.AttendanceViewModel
import com.google.firebase.auth.FirebaseAuth
import com.prolificinteractive.materialcalendarview.CalendarDay
import java.text.SimpleDateFormat
import java.util.*

class AttendanceFragment : Fragment() {

    private var _binding: FragmentStudentAttendanceBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: AttendanceViewModel by viewModels()
    private val auth = FirebaseAuth.getInstance()
    
    private lateinit var adapter: AttendanceAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentAttendanceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()
        
        val userId = auth.currentUser?.uid
        if (userId != null) {
            viewModel.fetchStudentAttendance(userId)
        }
    }

    private fun setupRecyclerView() {
        binding.rvAttendance.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun observeViewModel() {
        viewModel.attendanceRecords.observe(viewLifecycleOwner) { records ->
            adapter = AttendanceAdapter(records.sortedByDescending { it.date })
            binding.rvAttendance.adapter = adapter
            
            highlightAbsentDates(records)
        }

        viewModel.attendanceStats.observe(viewLifecycleOwner) { stats ->
            binding.tvTotalDays.text = stats["total"].toString()
            binding.tvPresentDays.text = stats["present"].toString()
            binding.tvAbsentDays.text = stats["absent"].toString()
        }
    }

    private fun highlightAbsentDates(records: List<com.example.panhalavalley.models.Attendance>) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val absentDays = mutableSetOf<CalendarDay>()

        records.filter { it.status == "Absent" }.forEach { record ->
            try {
                val date = sdf.parse(record.date)
                if (date != null) {
                    val calendar = Calendar.getInstance()
                    calendar.time = date
                    val day = CalendarDay.from(
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH) + 1, // MaterialCalendarView uses 1-based months
                        calendar.get(Calendar.DAY_OF_MONTH)
                    )
                    absentDays.add(day)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        binding.calendarView.addDecorator(AbsentDecorator(absentDays))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
