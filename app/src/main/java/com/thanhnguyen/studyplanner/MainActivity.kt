package com.thanhnguyen.studyplanner

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.thanhnguyen.studyplanner.repository.PlannerRepository
import com.thanhnguyen.studyplanner.ui.availability.AvailabilityFragment
import com.thanhnguyen.studyplanner.ui.benchmark.BenchmarkFragment
import com.thanhnguyen.studyplanner.ui.schedule.ScheduleFragment
import com.thanhnguyen.studyplanner.ui.tasks.TasksFragment

/**
 * Activity chính chứa BottomNavigationView và 4 Fragment.
 * Ứng dụng chạy offline 100%, không cần kết nối mạng.
 */
class MainActivity : AppCompatActivity() {

    // Repository dùng chung cho toàn ứng dụng
    lateinit var repository: PlannerRepository
        private set

    private val tasksFragment = TasksFragment()
    private val availabilityFragment = AvailabilityFragment()
    private val scheduleFragment = ScheduleFragment()
    private val benchmarkFragment = BenchmarkFragment()
    private var activeFragment: Fragment = tasksFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repository = PlannerRepository(this)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        // Khởi tạo 4 fragment, ẩn các fragment chưa chọn để giữ trạng thái khi chuyển tab
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragmentContainer, benchmarkFragment, TAG_BENCHMARK).hide(benchmarkFragment)
                .add(R.id.fragmentContainer, scheduleFragment, TAG_SCHEDULE).hide(scheduleFragment)
                .add(R.id.fragmentContainer, availabilityFragment, TAG_AVAILABILITY).hide(availabilityFragment)
                .add(R.id.fragmentContainer, tasksFragment, TAG_TASKS)
                .commit()
            activeFragment = tasksFragment
        } else {
            // Khôi phục fragment sau khi xoay màn hình / recreate
            val fm = supportFragmentManager
            val restoredTasks = fm.findFragmentByTag(TAG_TASKS) as? TasksFragment ?: tasksFragment
            val restoredAvail = fm.findFragmentByTag(TAG_AVAILABILITY) as? AvailabilityFragment ?: availabilityFragment
            val restoredSchedule = fm.findFragmentByTag(TAG_SCHEDULE) as? ScheduleFragment ?: scheduleFragment
            val restoredBench = fm.findFragmentByTag(TAG_BENCHMARK) as? BenchmarkFragment ?: benchmarkFragment
            // Gán lại tham chiếu (trường hợp recreate)
            activeFragment = when (bottomNav.selectedItemId) {
                R.id.nav_availability -> restoredAvail
                R.id.nav_schedule -> restoredSchedule
                R.id.nav_benchmark -> restoredBench
                else -> restoredTasks
            }
        }

        bottomNav.setOnItemSelectedListener { item ->
            val target = when (item.itemId) {
                R.id.nav_tasks -> supportFragmentManager.findFragmentByTag(TAG_TASKS) ?: tasksFragment
                R.id.nav_availability -> supportFragmentManager.findFragmentByTag(TAG_AVAILABILITY) ?: availabilityFragment
                R.id.nav_schedule -> supportFragmentManager.findFragmentByTag(TAG_SCHEDULE) ?: scheduleFragment
                R.id.nav_benchmark -> supportFragmentManager.findFragmentByTag(TAG_BENCHMARK) ?: benchmarkFragment
                else -> null
            }
            if (target != null && target != activeFragment) {
                supportFragmentManager.beginTransaction()
                    .hide(activeFragment)
                    .show(target)
                    .commit()
                activeFragment = target

                // Khi chuyển sang tab lịch/so sánh, tự làm mới dữ liệu
                if (target is ScheduleFragment) target.refreshFromRepository()
                if (target is BenchmarkFragment) target.refreshSummary()
            }
            true
        }

        // Mặc định chọn tab Môn học
        if (savedInstanceState == null) {
            bottomNav.selectedItemId = R.id.nav_tasks
        }
    }

    fun navigateToScheduleTab() {
        findViewById<BottomNavigationView>(R.id.bottomNav).selectedItemId = R.id.nav_schedule
    }

    companion object {
        private const val TAG_TASKS = "tab_tasks"
        private const val TAG_AVAILABILITY = "tab_availability"
        private const val TAG_SCHEDULE = "tab_schedule"
        private const val TAG_BENCHMARK = "tab_benchmark"
    }
}
