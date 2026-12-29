package com.thanhnguyen.studyplanner.ui.schedule

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout
import com.thanhnguyen.studyplanner.MainActivity
import com.thanhnguyen.studyplanner.R
import com.thanhnguyen.studyplanner.algorithm.GeneticScheduler
import com.thanhnguyen.studyplanner.algorithm.GreedyScheduler
import com.thanhnguyen.studyplanner.data.model.ScheduleConstants
import com.thanhnguyen.studyplanner.data.model.ScheduleResult
import com.thanhnguyen.studyplanner.data.model.StudyTask
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Tab "Lịch học": sinh lịch bằng Greedy hoặc GA và hiển thị theo từng ngày.
 * - 2 nút: "Sinh lịch (GA)" và "Sinh lịch (Greedy)"
 * - TabLayout chọn ngày (T2-CN)
 * - RecyclerView hiển thị lịch ngày đang chọn
 * - Trạng thái trống thân thiện khi chưa có lịch
 */
class ScheduleFragment : Fragment() {

    private lateinit var tabDays: TabLayout
    private lateinit var recyclerSchedule: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var tvSummary: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var contentLayout: LinearLayout
    private lateinit var adapter: ScheduleAdapter

    private var currentDay: Int = 0

    private val repo get() = (requireActivity() as MainActivity).repository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_schedule, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnGreedy = view.findViewById<Button>(R.id.btnGenerateGreedy)
        val btnGA = view.findViewById<Button>(R.id.btnGenerateGA)
        tabDays = view.findViewById(R.id.tabDays)
        recyclerSchedule = view.findViewById(R.id.recyclerSchedule)
        tvEmpty = view.findViewById(R.id.tvEmptySchedule)
        tvSummary = view.findViewById(R.id.tvScheduleSummary)
        progressBar = view.findViewById(R.id.progressSchedule)
        contentLayout = view.findViewById(R.id.layoutScheduleContent)

        adapter = ScheduleAdapter()
        recyclerSchedule.layoutManager = LinearLayoutManager(requireContext())
        recyclerSchedule.adapter = adapter

        setupDayTabs()

        btnGreedy.setOnClickListener { generateSchedule(useGA = false) }
        btnGA.setOnClickListener { generateSchedule(useGA = true) }

        // Hiển thị lại kết quả gần nhất nếu có
        refreshFromRepository()
    }

    private fun setupDayTabs() {
        tabDays.removeAllTabs()
        for (name in ScheduleConstants.DAY_NAMES) {
            tabDays.addTab(tabDays.newTab().setText(name))
        }
        tabDays.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentDay = tab?.position ?: 0
                showDay(currentDay)
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
        // Chọn tab mặc định
        tabDays.getTabAt(currentDay)?.select()
    }

    /** Gọi thuật toán để sinh lịch (chạy trên luồng nền để không đơ UI). */
    private fun generateSchedule(useGA: Boolean) {
        viewLifecycleOwner.lifecycleScope.launch {
            val tasks = repo.getTasks()
            if (tasks.isEmpty()) {
                Toast.makeText(requireContext(), "Chưa có môn học. Hãy thêm môn ở tab Môn học.", Toast.LENGTH_LONG).show()
                return@launch
            }

            val availability = repo.loadAvailability()
            setLoading(true)

            // Chạy thuật toán trên Dispatchers.Default (luồng nền) để tránh ANR
            val result: ScheduleResult = withContext(Dispatchers.Default) {
                if (useGA) {
                    GeneticScheduler().generate(tasks, availability)
                } else {
                    GreedyScheduler().generate(tasks, availability)
                }
            }

            // Lưu kết quả để các tab khác dùng
            repo.lastScheduleResult = result
            repo.lastTasksSnapshot = tasks

            setLoading(false)
            renderResult(result, tasks)

            val msg = if (useGA) "Đã sinh lịch bằng Genetic Algorithm" else "Đã sinh lịch bằng Greedy"
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun setLoading(loading: Boolean) {
        progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        contentLayout.alpha = if (loading) 0.4f else 1f
    }

    /** Hiển thị lại lịch từ repository (khi quay lại tab). */
    fun refreshFromRepository() {
        val result = repo.lastScheduleResult
        val tasks = repo.lastTasksSnapshot
        if (result != null && tasks.isNotEmpty()) {
            renderResult(result, tasks)
        } else {
            showEmptyState("Chưa có lịch học.\nHãy thêm môn học, chọn giờ rảnh rồi bấm \"Sinh lịch (GA)\" hoặc \"Sinh lịch (Greedy)\".")
        }
    }

    private fun renderResult(result: ScheduleResult, tasks: List<StudyTask>) {
        tvSummary.text = "Thuật toán: ${result.algorithmName} | Điểm fitness: ${"%.1f".format(result.fitnessScore)} | " +
                "Vi phạm cứng: ${result.hardViolationCount} | Thời gian: ${result.runtimeMs} ms"
        tvSummary.visibility = View.VISIBLE
        showDay(currentDay)
    }

    /** Hiển thị danh sách lịch của một ngày. */
    private fun showDay(day: Int) {
        val result = repo.lastScheduleResult
        val tasks = repo.lastTasksSnapshot
        if (result == null || tasks.isEmpty()) {
            showEmptyState("Chưa có lịch học.\nHãy bấm \"Sinh lịch (GA)\" hoặc \"Sinh lịch (Greedy)\" để tạo lịch.")
            return
        }

        val slots = result.slotsForDay(day, tasks)
        adapter.submitList(slots)

        if (slots.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            tvEmpty.text = "Không có môn nào được xếp vào ${ScheduleConstants.DAY_NAMES[day]}.\nBạn có thể thử thuật toán khác hoặc điều chỉnh giờ rảnh/môn học."
            recyclerSchedule.visibility = View.GONE
        } else {
            tvEmpty.visibility = View.GONE
            recyclerSchedule.visibility = View.VISIBLE
        }
    }

    private fun showEmptyState(message: String) {
        tvSummary.visibility = View.GONE
        tvEmpty.visibility = View.VISIBLE
        tvEmpty.text = message
        recyclerSchedule.visibility = View.GONE
        adapter.submitList(emptyList())
    }
}
