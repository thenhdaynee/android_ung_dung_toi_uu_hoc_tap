package com.thanhnguyen.studyplanner.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Thực thể học phần/công việc cần xếp lịch.
 * Lưu trong Room Database để dùng offline.
 */
@Entity(tableName = "study_tasks")
data class StudyTask(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,          // Tên môn học/công việc
    val durationHours: Int,    // Thời lượng cần học (1..20 giờ)
    val deadlineDay: Int,      // Hạn chót: 0=Thứ 2 ... 6=Chủ nhật
    val priority: Int          // 1=Thấp, 2=Trung bình, 3=Cao
) {
    fun priorityLabel(): String = when (priority) {
        3 -> "Cao"
        2 -> "Trung bình"
        else -> "Thấp"
    }

    fun deadlineLabel(): String = ScheduleConstants.DAY_NAMES.getOrElse(deadlineDay) { "?" }
}

/** Hằng số dùng chung cho bài toán lập lịch. */
object ScheduleConstants {
    const val DAYS = 7
    const val SLOTS_PER_DAY = 15 // 07:00 -> 22:00 (15 slot, mỗi slot 1 giờ)
    const val START_HOUR = 7
    const val END_HOUR = 22

    val DAY_NAMES = listOf("Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7", "Chủ nhật")
    val DAY_SHORT_NAMES = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")

    /** Trả về nhãn giờ cho slot, ví dụ slot 0 -> "07:00 - 08:00". */
    fun slotLabel(slot: Int): String {
        val start = START_HOUR + slot
        val end = start + 1
        return "%02d:00 - %02d:00".format(start, end)
    }
}
