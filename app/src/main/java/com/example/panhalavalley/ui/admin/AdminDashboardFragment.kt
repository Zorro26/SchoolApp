package com.example.panhalavalley.ui.admin

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.panhalavalley.databinding.FragmentAdminDashboardBinding
import com.example.panhalavalley.models.AdminStats
import com.example.panhalavalley.viewmodel.AdminDashboardViewModel
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.utils.ColorTemplate

class AdminDashboardFragment : Fragment() {

    private var _binding: FragmentAdminDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AdminDashboardViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.stats.observe(viewLifecycleOwner) { stats ->
            updateUI(stats)
        }

        viewModel.fetchStats()
    }

    private fun updateUI(stats: AdminStats) {
        binding.tvTotalStudents.text = stats.totalStudents.toString()
        binding.tvTotalFaculty.text = stats.totalFaculty.toString()

        setupFeePieChart(stats)
        setupAttendanceBarChart(stats)
    }

    private fun setupFeePieChart(stats: AdminStats) {
        val entries = ArrayList<PieEntry>()
        entries.add(PieEntry(stats.totalFeesCollected.toFloat(), "Collected"))
        entries.add(PieEntry(stats.totalPendingFees.toFloat(), "Pending"))

        val dataSet = PieDataSet(entries, "Fees")
        dataSet.colors = listOf(Color.parseColor("#FFD700"), Color.parseColor("#E63946"))
        dataSet.valueTextColor = Color.WHITE
        dataSet.valueTextSize = 14f

        val data = PieData(dataSet)
        binding.feePieChart.data = data
        binding.feePieChart.description.isEnabled = false
        binding.feePieChart.centerText = "Fees Summary"
        binding.feePieChart.setCenterTextColor(Color.WHITE)
        binding.feePieChart.setHoleColor(Color.TRANSPARENT)
        binding.feePieChart.legend.textColor = Color.WHITE
        binding.feePieChart.animateY(1000)
        binding.feePieChart.invalidate()
    }

    private fun setupAttendanceBarChart(stats: AdminStats) {
        val entries = ArrayList<BarEntry>()
        // Mock data for illustration: Average attendance over 5 days
        entries.add(BarEntry(1f, 80f))
        entries.add(BarEntry(2f, 85f))
        entries.add(BarEntry(3f, stats.attendanceRate))
        entries.add(BarEntry(4f, 90f))
        entries.add(BarEntry(5f, 88f))

        val dataSet = BarDataSet(entries, "Daily Attendance %")
        dataSet.color = Color.parseColor("#FFD700")
        dataSet.valueTextColor = Color.WHITE

        val data = BarData(dataSet)
        binding.attendanceBarChart.data = data
        binding.attendanceBarChart.description.isEnabled = false
        binding.attendanceBarChart.xAxis.textColor = Color.WHITE
        binding.attendanceBarChart.axisLeft.textColor = Color.WHITE
        binding.attendanceBarChart.axisRight.isEnabled = false
        binding.attendanceBarChart.legend.textColor = Color.WHITE
        binding.attendanceBarChart.animateY(1000)
        binding.attendanceBarChart.invalidate()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
