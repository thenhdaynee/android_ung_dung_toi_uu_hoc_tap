package com.thanhnguyen.studyplanner.algorithm

import com.thanhnguyen.studyplanner.data.model.ScheduleConstants
import com.thanhnguyen.studyplanner.data.model.ScheduleResult
import com.thanhnguyen.studyplanner.data.model.StudyTask
import kotlin.math.max

/**
 * Bộ đánh giá lịch học dùng chung cho cả Greedy và Genetic Algorithm.
 *
 * Quy ước ma trận lịch:
 * - assignments[day][slot] = taskId nếu có môn được xếp, -1 nếu trống.
 * - day: 0..6 (Thứ 2..Chủ nhật), slot: 0..14 (07:00..21:00).
 */
object ScheduleEvaluator {

    data class Evaluation(
        val fitness: Double,
        val hardViolations: Int,
        val missingHours: Int,
        val deadlineViolations: Int
    )

    /** Tạo ma trận lịch trống (7 ngày x 15 slot), tất cả = -1. */
    fun emptySchedule(): Array<IntArray> {
        return Array(ScheduleConstants.DAYS) {
            IntArray(ScheduleConstants.SLOTS_PER_DAY) { -1 }
        }
    }

    /** Sao chép sâu ma trận lịch để tránh sửa nhầm quần thể/cha mẹ trong GA. */
    fun deepCopy(schedule: Array<IntArray>): Array<IntArray> {
        return Array(schedule.size) { day -> schedule[day].clone() }
    }

    /**
     * Tính điểm Fitness và số vi phạm ràng buộc cứng.
     *
     * Ràng buộc cứng:
     * 1. Không xếp vào slot bận (availability = false) -> vi phạm.
     * 2. Không xếp trùng 2 môn vào cùng 1 slot -> cấu trúc ma trận đã đảm bảo.
     * 3. Cố gắng xếp đủ durationHours -> mỗi giờ thiếu tính là 1 vi phạm cứng.
     *
     * Ràng buộc mềm (Fitness):
     * - Thưởng khi xếp được giờ học, ưu tiên môn priority cao và xếp sớm.
     * - Phạt nặng khi xếp vượt deadline.
     * - Phạt nhẹ khi một môn học liên tục quá 3 giờ trong cùng một ngày.
     */
    fun evaluate(
        assignments: Array<IntArray>,
        tasks: List<StudyTask>,
        availability: Array<BooleanArray>
    ): Evaluation {
        var fitness = 0.0
        var hardViolations = 0
        var missingHours = 0
        var deadlineViolations = 0

        val taskMap = tasks.associateBy { it.id }
        val placedHoursByTask = mutableMapOf<Int, Int>()
        tasks.forEach { placedHoursByTask[it.id] = 0 }

        // Duyệt từng ô lịch để tính thưởng/phạt theo slot
        for (day in 0 until ScheduleConstants.DAYS) {
            for (slot in 0 until ScheduleConstants.SLOTS_PER_DAY) {
                val taskId = assignments[day][slot]
                if (taskId == -1) continue

                val task = taskMap[taskId]
                if (task == null) {
                    // Dữ liệu không hợp lệ (task không tồn tại) -> phạt nặng
                    hardViolations++
                    fitness -= 1000
                    continue
                }

                // Ràng buộc cứng 1: Không xếp vào slot bận
                val isFree = availability.getOrNull(day)?.getOrNull(slot) == true
                if (!isFree) {
                    hardViolations++
                    fitness -= 1000
                }

                // Thưởng cơ bản cho mỗi giờ được xếp
                fitness += 10

                // Thưởng môn ưu tiên cao và xếp sớm (ngày càng sớm điểm càng cao)
                // priority cao (3) được nhân trọng số lớn hơn.
                fitness += task.priority * 4
                fitness += (ScheduleConstants.DAYS - day) * task.priority * 2

                // Ràng buộc mềm: Phạt nặng nếu vượt deadline
                if (day > task.deadlineDay) {
                    deadlineViolations++
                    fitness -= 30
                } else {
                    // Thưởng nhẹ nếu hoàn thành trước hoặc đúng hạn
                    fitness += 5
                }

                placedHoursByTask[taskId] = (placedHoursByTask[taskId] ?: 0) + 1
            }
        }

        // Ràng buộc cứng 3: Thiếu giờ học so với durationHours
        for (task in tasks) {
            val placed = placedHoursByTask[task.id] ?: 0
            val missing = max(0, task.durationHours - placed)
            if (missing > 0) {
                missingHours += missing
                hardViolations += missing
                fitness -= missing * 20.0
            }
            // Phạt nhẹ nếu xếp dư giờ (không mong muốn)
            val extra = max(0, placed - task.durationHours)
            if (extra > 0) {
                fitness -= extra * 15.0
                hardViolations += extra
            }
        }

        // Ràng buộc mềm: Phạt nhẹ nếu một môn học liên tục quá 3 giờ trong cùng ngày
        for (day in 0 until ScheduleConstants.DAYS) {
            var currentTask = -1
            var streak = 0
            for (slot in 0 until ScheduleConstants.SLOTS_PER_DAY) {
                val taskId = assignments[day][slot]
                if (taskId != -1 && taskId == currentTask) {
                    streak++
                } else {
                    if (currentTask != -1 && streak > 3) {
                        // Mỗi giờ vượt quá 3 giờ liên tục bị phạt nhẹ
                        fitness -= (streak - 3) * 5
                    }
                    currentTask = taskId
                    streak = if (taskId == -1) 0 else 1
                }
            }
            // Kiểm tra chuỗi cuối ngày
            if (currentTask != -1 && streak > 3) {
                fitness -= (streak - 3) * 5
            }
        }

        return Evaluation(
            fitness = fitness,
            hardViolations = hardViolations,
            missingHours = missingHours,
            deadlineViolations = deadlineViolations
        )
    }

    /** Đóng gói kết quả đánh giá thành ScheduleResult. */
    fun toResult(
        assignments: Array<IntArray>,
        tasks: List<StudyTask>,
        availability: Array<BooleanArray>,
        runtimeMs: Long,
        algorithmName: String
    ): ScheduleResult {
        val eval = evaluate(assignments, tasks, availability)
        return ScheduleResult(
            assignments = assignments,
            fitnessScore = eval.fitness,
            hardViolationCount = eval.hardViolations,
            runtimeMs = runtimeMs,
            algorithmName = algorithmName
        )
    }

    /** Kiểm tra slot có thể đặt môn hay không (rảnh và chưa có môn khác). */
    fun canPlace(
        assignments: Array<IntArray>,
        availability: Array<BooleanArray>,
        day: Int,
        slot: Int
    ): Boolean {
        if (day !in 0 until ScheduleConstants.DAYS) return false
        if (slot !in 0 until ScheduleConstants.SLOTS_PER_DAY) return false
        val isFree = availability[day][slot]
        val isEmpty = assignments[day][slot] == -1
        return isFree && isEmpty
    }
}
