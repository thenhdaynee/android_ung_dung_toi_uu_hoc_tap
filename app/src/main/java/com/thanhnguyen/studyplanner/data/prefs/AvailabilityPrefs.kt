package com.thanhnguyen.studyplanner.data.prefs

import android.content.Context
import com.thanhnguyen.studyplanner.data.model.ScheduleConstants

/**
 * Lưu/đọc ma trận giờ rảnh 7 ngày x 15 slot bằng SharedPreferences.
 * true = rảnh, false = bận.
 */
class AvailabilityPrefs(context: Context) {

    private val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    /** Đọc ma trận giờ rảnh. Mặc định tất cả là rảnh. */
    fun load(): Array<BooleanArray> {
        val matrix = Array(ScheduleConstants.DAYS) {
            BooleanArray(ScheduleConstants.SLOTS_PER_DAY) { true }
        }
        for (day in 0 until ScheduleConstants.DAYS) {
            for (slot in 0 until ScheduleConstants.SLOTS_PER_DAY) {
                matrix[day][slot] = prefs.getBoolean(key(day, slot), true)
            }
        }
        return matrix
    }

    /** Lưu toàn bộ ma trận giờ rảnh. */
    fun save(matrix: Array<BooleanArray>) {
        val editor = prefs.edit()
        for (day in 0 until ScheduleConstants.DAYS) {
            for (slot in 0 until ScheduleConstants.SLOTS_PER_DAY) {
                val value = matrix.getOrNull(day)?.getOrNull(slot) ?: true
                editor.putBoolean(key(day, slot), value)
            }
        }
        editor.apply()
    }

    /** Cập nhật một ô duy nhất (dùng khi người dùng chạm vào lưới). */
    fun setCell(day: Int, slot: Int, isFree: Boolean) {
        prefs.edit().putBoolean(key(day, slot), isFree).apply()
    }

    /** Đặt tất cả là rảnh. */
    fun setAllFree() {
        val matrix = Array(ScheduleConstants.DAYS) {
            BooleanArray(ScheduleConstants.SLOTS_PER_DAY) { true }
        }
        save(matrix)
    }

    /**
     * Đặt giờ hành chính (07:00-17:00 => slot 0..9) là rảnh, còn lại bận.
     * Phù hợp cho sinh viên muốn học ngoài giờ hành chính/đầu buổi tối.
     */
    fun setOfficeHours() {
        val matrix = Array(ScheduleConstants.DAYS) { day ->
            BooleanArray(ScheduleConstants.SLOTS_PER_DAY) { slot ->
                // Giờ hành chính coi là bận (ví dụ đi học/đi làm), ngoài giờ hành chính rảnh
                // slot 0 = 07:00, slot 9 = 16:00-17:00 là hành chính
                val hour = ScheduleConstants.START_HOUR + slot
                val isOfficeHour = hour in 8..17
                !isOfficeHour
            }
        }
        save(matrix)
    }

    private fun key(day: Int, slot: Int): String = "avail_${day}_$slot"

    companion object {
        private const val PREF_NAME = "availability_prefs"
    }
}
