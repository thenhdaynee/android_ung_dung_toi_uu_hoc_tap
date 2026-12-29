package com.thanhnguyen.studyplanner.repository

import android.content.Context
import com.thanhnguyen.studyplanner.data.db.AppDatabase
import com.thanhnguyen.studyplanner.data.model.ScheduleResult
import com.thanhnguyen.studyplanner.data.model.StudyTask
import com.thanhnguyen.studyplanner.data.prefs.AvailabilityPrefs
import kotlinx.coroutines.flow.Flow

/**
 * Repository gom điểm truy cập dữ liệu (Room + SharedPreferences).
 * Giữ kết quả lịch gần nhất trong bộ nhớ để các tab dùng chung.
 */
class PlannerRepository(context: Context) {

    private val dao = AppDatabase.getInstance(context).studyTaskDao()
    private val availabilityPrefs = AvailabilityPrefs(context)

    // Lưu lịch mới nhất để Tab "Lịch học" và "So sánh" truy cập
    var lastScheduleResult: ScheduleResult? = null
    var lastTasksSnapshot: List<StudyTask> = emptyList()

    fun observeTasks(): Flow<List<StudyTask>> = dao.observeAll()

    suspend fun getTasks(): List<StudyTask> = dao.getAll()

    suspend fun insertTask(task: StudyTask) {
        dao.insert(task)
    }

    suspend fun updateTask(task: StudyTask) {
        dao.update(task)
    }

    suspend fun deleteTask(task: StudyTask) {
        dao.delete(task)
    }

    suspend fun clearTasks() {
        dao.clearAll()
    }

    suspend fun insertSampleTasks(count: Int) {
        val samples = sampleTasks().take(count)
        // Xóa dữ liệu cũ để bộ mẫu rõ ràng, dễ demo
        dao.clearAll()
        dao.insertAll(samples)
    }

    fun loadAvailability(): Array<BooleanArray> = availabilityPrefs.load()

    fun saveAvailability(matrix: Array<BooleanArray>) = availabilityPrefs.save(matrix)

    fun setAvailabilityCell(day: Int, slot: Int, isFree: Boolean) =
        availabilityPrefs.setCell(day, slot, isFree)

    fun setAllFree() = availabilityPrefs.setAllFree()

    fun setOfficeHours() = availabilityPrefs.setOfficeHours()

    companion object {
        /** Bộ dữ liệu mẫu phục vụ test nhanh (tối đa 15 môn). */
        fun sampleTasks(): List<StudyTask> = listOf(
            StudyTask(name = "Lập trình Android", durationHours = 4, deadlineDay = 2, priority = 3),
            StudyTask(name = "Cấu trúc dữ liệu", durationHours = 3, deadlineDay = 1, priority = 3),
            StudyTask(name = "Cơ sở dữ liệu", durationHours = 3, deadlineDay = 3, priority = 2),
            StudyTask(name = "Mạng máy tính", durationHours = 2, deadlineDay = 4, priority = 2),
            StudyTask(name = "Tiếng Anh chuyên ngành", durationHours = 2, deadlineDay = 5, priority = 1),
            StudyTask(name = "Xác suất thống kê", durationHours = 3, deadlineDay = 2, priority = 2),
            StudyTask(name = "Trí tuệ nhân tạo", durationHours = 4, deadlineDay = 4, priority = 3),
            StudyTask(name = "Phân tích thiết kế hệ thống", durationHours = 2, deadlineDay = 3, priority = 2),
            StudyTask(name = "Hệ điều hành", durationHours = 3, deadlineDay = 5, priority = 1),
            StudyTask(name = "Nhập môn an toàn thông tin", durationHours = 2, deadlineDay = 6, priority = 1),
            StudyTask(name = "Kỹ năng mềm", durationHours = 1, deadlineDay = 6, priority = 1),
            StudyTask(name = "Toán rời rạc", durationHours = 3, deadlineDay = 1, priority = 3),
            StudyTask(name = "Lập trình Web", durationHours = 3, deadlineDay = 4, priority = 2),
            StudyTask(name = "Quản lý dự án CNTT", durationHours = 2, deadlineDay = 5, priority = 2),
            StudyTask(name = "Ôn thi chứng chỉ", durationHours = 2, deadlineDay = 0, priority = 3)
        )
    }
}
