package com.thanhnguyen.studyplanner.algorithm

import com.thanhnguyen.studyplanner.data.model.ScheduleConstants
import com.thanhnguyen.studyplanner.data.model.ScheduleResult
import com.thanhnguyen.studyplanner.data.model.StudyTask
import kotlin.system.measureTimeMillis

/**
 * Thuật toán tham lam (Greedy) - dùng làm đối chứng.
 *
 * Ý tưởng:
 * - Sắp xếp môn theo ưu tiên cao trước, deadline sớm trước, thời lượng lớn trước.
 * - Với mỗi môn, duyệt tuần từ sớm đến muộn và chọn slot rảnh đầu tiên để đặt.
 * - Không quay lui, không tối ưu toàn cục -> nhanh nhưng dễ vi phạm deadline / kém điểm.
 */
class GreedyScheduler {

    fun generate(tasks: List<StudyTask>, availability: Array<BooleanArray>): ScheduleResult {
        val assignments = ScheduleEvaluator.emptySchedule()
        var runtimeMs = 0L

        runtimeMs = measureTimeMillis {
            if (tasks.isEmpty()) return@measureTimeMillis

            // Sắp xếp danh sách môn theo heuristic tham lam
            val orderedTasks = tasks.sortedWith(
                compareByDescending<StudyTask> { it.priority }
                    .thenBy { it.deadlineDay }
                    .thenByDescending { it.durationHours }
            )

            for (task in orderedTasks) {
                var remaining = task.durationHours

                // Ưu tiên quét các ngày từ sớm đến muộn để cố gắng hoàn thành sớm
                for (day in 0 until ScheduleConstants.DAYS) {
                    if (remaining <= 0) break
                    for (slot in 0 until ScheduleConstants.SLOTS_PER_DAY) {
                        if (remaining <= 0) break
                        if (ScheduleEvaluator.canPlace(assignments, availability, day, slot)) {
                            assignments[day][slot] = task.id
                            remaining--
                        }
                    }
                }
                // Nếu vẫn còn thiếu giờ (không đủ slot rảnh), Greedy bỏ qua vì không quay lui.
            }
        }

        return ScheduleEvaluator.toResult(
            assignments = assignments,
            tasks = tasks,
            availability = availability,
            runtimeMs = runtimeMs,
            algorithmName = "Greedy"
        )
    }
}
