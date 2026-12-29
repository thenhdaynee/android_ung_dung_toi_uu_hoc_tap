package com.thanhnguyen.studyplanner.ui.availability

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.thanhnguyen.studyplanner.MainActivity
import com.thanhnguyen.studyplanner.R
import com.thanhnguyen.studyplanner.data.model.ScheduleConstants

/**
 * Tab "Giờ rảnh": hiển thị lưới 7 cột (T2-CN) x 15 hàng (07:00-22:00).
 * - Chạm vào ô để đổi trạng thái Rảnh/Bận.
 * - Nút "Chọn tất cả" và "Đặt lại giờ hành chính".
 * - Lưu tự động vào SharedPreferences.
 */
class AvailabilityFragment : Fragment() {

    private lateinit var tableLayout: TableLayout
    private lateinit var availability: Array<BooleanArray>
    private val cellViews = Array(ScheduleConstants.DAYS) {
        arrayOfNulls<TextView>(ScheduleConstants.SLOTS_PER_DAY)
    }

    private val repo get() = (requireActivity() as MainActivity).repository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_availability, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tableLayout = view.findViewById(R.id.tableAvailability)
        val btnSelectAll = view.findViewById<Button>(R.id.btnSelectAll)
        val btnOfficeHours = view.findViewById<Button>(R.id.btnOfficeHours)

        availability = repo.loadAvailability()
        buildGrid()

        btnSelectAll.setOnClickListener {
            repo.setAllFree()
            availability = repo.loadAvailability()
            refreshAllCells()
            Toast.makeText(requireContext(), "Đã chọn tất cả là giờ rảnh", Toast.LENGTH_SHORT).show()
        }

        btnOfficeHours.setOnClickListener {
            repo.setOfficeHours()
            availability = repo.loadAvailability()
            refreshAllCells()
            Toast.makeText(requireContext(), "Đã đặt lại theo giờ hành chính", Toast.LENGTH_SHORT).show()
        }
    }

    /** Dựng lưới 7x15 gồm header cột và header hàng. */
    private fun buildGrid() {
        tableLayout.removeAllViews()

        // Hàng tiêu đề: góc trái + T2..CN
        val headerRow = TableRow(requireContext())
        headerRow.addView(createHeaderCell("Giờ", isCorner = true))
        for (day in 0 until ScheduleConstants.DAYS) {
            headerRow.addView(createHeaderCell(ScheduleConstants.DAY_SHORT_NAMES[day], isCorner = false))
        }
        tableLayout.addView(headerRow)

        // Các hàng dữ liệu: mỗi hàng là 1 slot giờ
        for (slot in 0 until ScheduleConstants.SLOTS_PER_DAY) {
            val row = TableRow(requireContext())

            // Cột đầu: nhãn giờ
            row.addView(createTimeCell(ScheduleConstants.slotLabel(slot)))

            // 7 cột ngày
            for (day in 0 until ScheduleConstants.DAYS) {
                val cell = createDataCell(day, slot)
                cellViews[day][slot] = cell
                row.addView(cell)
            }
            tableLayout.addView(row)
        }
    }

    private fun createHeaderCell(text: String, isCorner: Boolean): TextView {
        return TextView(requireContext()).apply {
            this.text = text
            setPadding(dp(6), dp(10), dp(6), dp(10))
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            textSize = 12f
            setBackgroundColor(Color.parseColor("#1E3A8A"))
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(dp(1), dp(1), dp(1), dp(1))
            }
            if (isCorner) {
                minWidth = dp(72)
            }
        }
    }

    private fun createTimeCell(text: String): TextView {
        return TextView(requireContext()).apply {
            this.text = text
            setPadding(dp(4), dp(10), dp(4), dp(10))
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#1E3A8A"))
            textSize = 10f
            setBackgroundColor(Color.parseColor("#E2E8F0"))
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1.2f).apply {
                setMargins(dp(1), dp(1), dp(1), dp(1))
            }
            minWidth = dp(72)
        }
    }

    private fun createDataCell(day: Int, slot: Int): TextView {
        return TextView(requireContext()).apply {
            tag = Pair(day, slot)
            gravity = Gravity.CENTER
            textSize = 11f
            setPadding(dp(4), dp(10), dp(4), dp(10))
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(dp(1), dp(1), dp(1), dp(1))
            }
            minWidth = dp(44)
            applyCellState(this, availability[day][slot])

            // Chạm để đổi trạng thái Rảnh/Bận và tự động lưu
            setOnClickListener {
                val newValue = !availability[day][slot]
                availability[day][slot] = newValue
                repo.setAvailabilityCell(day, slot, newValue)
                applyCellState(this, newValue)
            }
        }
    }

    /** Cập nhật màu sắc và nhãn ô theo trạng thái. */
    private fun applyCellState(cell: TextView, isFree: Boolean) {
        if (isFree) {
            cell.text = "Rảnh"
            cell.setTextColor(Color.parseColor("#166534"))
            cell.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_cell_free)
        } else {
            cell.text = "Bận"
            cell.setTextColor(Color.parseColor("#475569"))
            cell.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_cell_busy)
        }
    }

    private fun refreshAllCells() {
        for (day in 0 until ScheduleConstants.DAYS) {
            for (slot in 0 until ScheduleConstants.SLOTS_PER_DAY) {
                cellViews[day][slot]?.let { applyCellState(it, availability[day][slot]) }
            }
        }
    }

    private fun dp(value: Int): Int {
        val density = resources.displayMetrics.density
        return (value * density).toInt()
    }
}
