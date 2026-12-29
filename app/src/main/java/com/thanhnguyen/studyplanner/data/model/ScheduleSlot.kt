package com.thanhnguyen.studyplanner.data.model

/**
 * Một ô lịch đã được gán cho hiển thị trên UI.
 */
data class ScheduleSlot(
    val day: Int,          // 0..6
    val hourSlot: Int,     // 0..14
    val taskId: Int,
    val taskName: String,
    val priority: Int,
    val deadlineDay: Int
) {
    val isOnTime: Boolean get() = day <= deadlineDay
    val timeLabel: String get() = ScheduleConstants.slotLabel(hourSlot)
    val deadlineLabel: String get() = ScheduleConstants.DAY_NAMES.getOrElse(deadlineDay) { "?" }
}
