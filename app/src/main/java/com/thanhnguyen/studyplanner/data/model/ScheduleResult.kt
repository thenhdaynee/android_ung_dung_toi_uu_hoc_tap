package com.thanhnguyen.studyplanner.data.model

/**
 * Kết quả trả về từ thuật toán lập lịch.
 * assignments[day][slot] = taskId hoặc -1 nếu trống.
 */
data class ScheduleResult(
    val assignments: Array<IntArray>,
    val fitnessScore: Double,
    val hardViolationCount: Int,
    val runtimeMs: Long,
    val algorithmName: String
) {
    /** Chuyển ma trận assignments thành danh sách slot cho một ngày cụ thể (đã sắp xếp theo giờ). */
    fun slotsForDay(day: Int, tasks: List<StudyTask>): List<ScheduleSlot> {
        val taskMap = tasks.associateBy { it.id }
        val result = mutableListOf<ScheduleSlot>()
        val row = assignments.getOrNull(day) ?: return emptyList()
        for (slot in row.indices) {
            val taskId = row[slot]
            if (taskId != -1) {
                val task = taskMap[taskId]
                if (task != null) {
                    result.add(
                        ScheduleSlot(
                            day = day,
                            hourSlot = slot,
                            taskId = task.id,
                            taskName = task.name,
                            priority = task.priority,
                            deadlineDay = task.deadlineDay
                        )
                    )
                }
            }
        }
        return result.sortedBy { it.hourSlot }
    }

    /** Tổng số slot đã được xếp. */
    fun totalPlacedSlots(): Int = assignments.sumOf { dayRow -> dayRow.count { it != -1 } }
}
