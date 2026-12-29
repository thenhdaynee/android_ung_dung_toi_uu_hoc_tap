package com.thanhnguyen.studyplanner.algorithm

import com.thanhnguyen.studyplanner.data.model.ScheduleConstants
import com.thanhnguyen.studyplanner.data.model.ScheduleResult
import com.thanhnguyen.studyplanner.data.model.StudyTask
import kotlin.math.max
import kotlin.random.Random
import kotlin.system.measureTimeMillis

/**
 * Thuật toán Di truyền (Genetic Algorithm - GA) để tối ưu lịch học.
 *
 * GA mô phỏng tiến hóa tự nhiên:
 * - Quần thể (population): tập nhiều lịch học ứng viên.
 * - Cá thể (chromosome): một lịch học cụ thể (ma trận 7x15).
 * - Gene: giá trị tại một ô (taskId hoặc -1).
 * - Fitness: điểm đánh giá chất lượng lịch (cao hơn là tốt hơn).
 *
 * Các bước chính:
 * 1. Khởi tạo quần thể ban đầu.
 * 2. Đánh giá fitness cho từng cá thể.
 * 3. Chọn lọc (Selection) - Tournament Selection.
 * 4. Lai ghép (Crossover) - lai ghép theo ngày.
 * 5. Đột biến (Mutation) - di chuyển/thêm/xóa ngẫu nhiên.
 * 6. Sửa chữa (Repair) - đảm bảo không vi phạm ràng buộc cứng cơ bản.
 * 7. Elitism - giữ lại cá thể tốt nhất qua từng thế hệ.
 * 8. Lặp lại đến khi đủ số thế hệ, trả về cá thể tốt nhất.
 */
class GeneticScheduler(
    private val populationSize: Int = 60,      // Kích thước quần thể
    private val generations: Int = 120,         // Số thế hệ tiến hóa
    private val crossoverRate: Double = 0.85,   // Xác suất lai ghép
    private val mutationRate: Double = 0.20,    // Xác suất đột biến
    private val tournamentSize: Int = 4,        // Kích thước tournament selection
    private val eliteCount: Int = 2             // Số cá thể ưu tú giữ lại mỗi thế hệ
) {
    private val random = Random(System.currentTimeMillis())

    fun generate(tasks: List<StudyTask>, availability: Array<BooleanArray>): ScheduleResult {
        val empty = ScheduleEvaluator.emptySchedule()
        if (tasks.isEmpty()) {
            return ScheduleEvaluator.toResult(empty, tasks, availability, 0L, "Genetic Algorithm")
        }

        lateinit var best: Array<IntArray>
        var runtimeMs = 0L

        runtimeMs = measureTimeMillis {
            // ============================================================
            // BƯỚC 1: KHỞI TẠO QUẦN THỂ
            // - Tạo populationSize cá thể ngẫu nhiên.
            // - Mỗi cá thể là một lịch hợp lệ cơ bản (không đặt vào ô bận, không trùng ô).
            // - Cách tạo: xáo trộn danh sách môn và rải giờ vào các slot rảnh ngẫu nhiên.
            // ============================================================
            val population = MutableList(populationSize) {
                createRandomIndividual(tasks, availability)
            }

            // Đánh giá fitness ban đầu cho quần thể
            val fitnesses = MutableList(populationSize) { index ->
                ScheduleEvaluator.evaluate(population[index], tasks, availability).fitness
            }

            // Theo dõi cá thể tốt nhất toàn cục
            var bestIndex = fitnesses.indices.maxByOrNull { fitnesses[it] } ?: 0
            best = ScheduleEvaluator.deepCopy(population[bestIndex])
            var bestFitness = fitnesses[bestIndex]

            // ============================================================
            // VÒNG LẶP TIẾN HÓA QUA NHIỀU THẾ HỆ
            // Mỗi thế hệ: chọn lọc -> lai ghép -> đột biến -> sửa chữa -> đánh giá
            // ============================================================
            repeat(generations) {
                val newPopulation = mutableListOf<Array<IntArray>>()
                val newFitnesses = mutableListOf<Double>()

                // ============================================================
                // BƯỚC 7: ELITISM
                // - Giữ lại eliteCount cá thể tốt nhất từ thế hệ hiện tại.
                // - Mục đích: không làm mất nghiệm tốt đã tìm được.
                // ============================================================
                val eliteIndices = population.indices.sortedByDescending { fitnesses[it] }.take(eliteCount)
                for (idx in eliteIndices) {
                    newPopulation.add(ScheduleEvaluator.deepCopy(population[idx]))
                    newFitnesses.add(fitnesses[idx])
                }

                // Sinh các cá thể còn lại cho đến khi đủ kích thước quần thể
                while (newPopulation.size < populationSize) {
                    // ============================================================
                    // BƯỚC 3: CHỌN LỌC (SELECTION) - Tournament Selection
                    // - Chọn ngẫu nhiên tournamentSize cá thể, lấy cá thể có fitness cao nhất.
                    // - Thực hiện 2 lần để có 2 cha mẹ (parent1, parent2).
                    // ============================================================
                    val parent1 = tournamentSelect(population, fitnesses)
                    val parent2 = tournamentSelect(population, fitnesses)

                    // ============================================================
                    // BƯỚC 4: LAI GHÉP (CROSSOVER)
                    // - Với xác suất crossoverRate, kết hợp 2 cha mẹ tạo con.
                    // - Lai ghép theo ngày: mỗi ngày của con lấy từ parent1 hoặc parent2.
                    // - Nếu không lai ghép, con sẽ sao chép từ parent1.
                    // ============================================================
                    val child = if (random.nextDouble() < crossoverRate) {
                        crossover(parent1, parent2)
                    } else {
                        ScheduleEvaluator.deepCopy(parent1)
                    }

                    // ============================================================
                    // BƯỚC 5: ĐỘT BIẾN (MUTATION)
                    // - Với xác suất mutationRate, thực hiện một đột biến ngẫu nhiên:
                    //   + Di chuyển 1 giờ học sang vị trí rảnh khác.
                    //   + Thêm 1 giờ học cho môn còn thiếu.
                    //   + Xóa 1 giờ học bị đặt sai (quá deadline / dư giờ).
                    // - Mục đích: tạo đa dạng, thoát khỏi cực trị địa phương.
                    // ============================================================
                    mutate(child, tasks, availability)

                    // ============================================================
                    // BƯỚC 6: SỬA CHỮA (REPAIR)
                    // - Loại bỏ giờ học đặt vào ô bận.
                    // - Loại bỏ giờ học dư so với durationHours.
                    // - Bổ sung giờ còn thiếu vào slot rảnh hợp lệ (nếu có).
                    // - Đảm bảo cá thể sau biến đổi vẫn "hợp lệ" về ràng buộc cứng cơ bản.
                    // ============================================================
                    repair(child, tasks, availability)

                    // Đánh giá fitness cá thể con
                    val childFitness = ScheduleEvaluator.evaluate(child, tasks, availability).fitness
                    newPopulation.add(child)
                    newFitnesses.add(childFitness)
                }

                // Cập nhật quần thể sang thế hệ mới
                population.clear()
                population.addAll(newPopulation)
                for (i in fitnesses.indices) {
                    fitnesses[i] = newFitnesses[i]
                }

                // Cập nhật cá thể tốt nhất toàn cục
                val genBestIndex = fitnesses.indices.maxByOrNull { fitnesses[it] } ?: 0
                if (fitnesses[genBestIndex] > bestFitness) {
                    bestFitness = fitnesses[genBestIndex]
                    best = ScheduleEvaluator.deepCopy(population[genBestIndex])
                }
            }
        }

        // Trả về lịch tốt nhất tìm được sau toàn bộ vòng lặp tiến hóa
        return ScheduleEvaluator.toResult(
            assignments = best,
            tasks = tasks,
            availability = availability,
            runtimeMs = runtimeMs,
            algorithmName = "Genetic Algorithm"
        )
    }

    /**
     * BƯỚC 1 (chi tiết): Tạo một cá thể ngẫu nhiên.
     * - Duyệt các môn theo thứ tự ngẫu nhiên.
     * - Với mỗi môn, chọn ngẫu nhiên các slot rảnh để đặt đủ durationHours (nếu có thể).
     */
    private fun createRandomIndividual(
        tasks: List<StudyTask>,
        availability: Array<BooleanArray>
    ): Array<IntArray> {
        val schedule = ScheduleEvaluator.emptySchedule()
        val shuffledTasks = tasks.shuffled(random)

        for (task in shuffledTasks) {
            val freeSlots = mutableListOf<Pair<Int, Int>>() // (day, slot)
            for (day in 0 until ScheduleConstants.DAYS) {
                for (slot in 0 until ScheduleConstants.SLOTS_PER_DAY) {
                    if (ScheduleEvaluator.canPlace(schedule, availability, day, slot)) {
                        freeSlots.add(day to slot)
                    }
                }
            }
            // Xáo trộn slot để tạo đa dạng quần thể ban đầu
            freeSlots.shuffle(random)

            // Ưu tiên nhẹ các slot trước deadline để cá thể ban đầu có chất lượng tốt hơn
            val sortedSlots = freeSlots.sortedWith(
                compareBy<Pair<Int, Int>> { (day, _) -> if (day <= task.deadlineDay) 0 else 1 }
                    .thenBy { (day, _) -> kotlin.math.abs(day - max(0, task.deadlineDay - 1)) }
                    .thenBy { (_, slot) -> slot }
            )

            var placed = 0
            for ((day, slot) in sortedSlots) {
                if (placed >= task.durationHours) break
                if (ScheduleEvaluator.canPlace(schedule, availability, day, slot)) {
                    schedule[day][slot] = task.id
                    placed++
                }
            }
        }

        // Sửa chữa để đảm bảo không dư/thiếu bất thường
        repair(schedule, tasks, availability)
        return schedule
    }

    /**
     * BƯỚC 3 (chi tiết): Tournament Selection.
     * - Lấy ngẫu nhiên k cá thể, chọn cá thể có fitness cao nhất trong nhóm.
     */
    private fun tournamentSelect(
        population: List<Array<IntArray>>,
        fitnesses: List<Double>
    ): Array<IntArray> {
        var bestIndex = random.nextInt(population.size)
        var bestFitness = fitnesses[bestIndex]
        repeat(tournamentSize - 1) {
            val idx = random.nextInt(population.size)
            if (fitnesses[idx] > bestFitness) {
                bestIndex = idx
                bestFitness = fitnesses[idx]
            }
        }
        return population[bestIndex]
    }

    /**
     * BƯỚC 4 (chi tiết): Lai ghép theo ngày (day-wise crossover).
     * - Với mỗi ngày, chọn nguyên hàng lịch từ parent1 hoặc parent2.
     * - Cách này giữ được cấu trúc lịch theo ngày, dễ sửa chữa hơn lai ghép từng ô.
     */
    private fun crossover(parent1: Array<IntArray>, parent2: Array<IntArray>): Array<IntArray> {
        val child = ScheduleEvaluator.emptySchedule()
        for (day in 0 until ScheduleConstants.DAYS) {
            val source = if (random.nextBoolean()) parent1 else parent2
            child[day] = source[day].clone()
        }
        return child
    }

    /**
     * BƯỚC 5 (chi tiết): Đột biến.
     * Chọn ngẫu nhiên 1 trong các kiểu đột biến:
     * - MOVE: di chuyển một giờ học sang ô rảnh khác.
     * - ADD: thêm một giờ học cho môn đang thiếu.
     * - REMOVE: xóa một giờ học (hữu ích khi bị trễ hạn/dư giờ).
     * - SWAP: hoán đổi hai ô.
     */
    private fun mutate(
        schedule: Array<IntArray>,
        tasks: List<StudyTask>,
        availability: Array<BooleanArray>
    ) {
        if (random.nextDouble() > mutationRate) return

        val action = random.nextInt(4)
        when (action) {
            0 -> mutateMove(schedule, availability)
            1 -> mutateAdd(schedule, tasks, availability)
            2 -> mutateRemove(schedule, tasks)
            else -> mutateSwap(schedule, availability)
        }

        // Đôi khi thực hiện đột biến lần 2 để tăng khả năng khám phá
        if (random.nextDouble() < 0.15) {
            mutateMove(schedule, availability)
        }
    }

    /** Di chuyển một giờ học sang một ô rảnh ngẫu nhiên. */
    private fun mutateMove(schedule: Array<IntArray>, availability: Array<BooleanArray>) {
        val filled = collectFilledSlots(schedule)
        val empty = collectEmptyFreeSlots(schedule, availability)
        if (filled.isEmpty() || empty.isEmpty()) return

        val from = filled[random.nextInt(filled.size)]
        val to = empty[random.nextInt(empty.size)]
        schedule[to.first][to.second] = schedule[from.first][from.second]
        schedule[from.first][from.second] = -1
    }

    /** Thêm một giờ cho môn còn thiếu (nếu còn slot rảnh). */
    private fun mutateAdd(
        schedule: Array<IntArray>,
        tasks: List<StudyTask>,
        availability: Array<BooleanArray>
    ) {
        val missingTasks = tasks.filter { task -> countPlacedHours(schedule, task.id) < task.durationHours }
        if (missingTasks.isEmpty()) return

        val task = missingTasks[random.nextInt(missingTasks.size)]
        val empty = collectEmptyFreeSlots(schedule, availability)
        if (empty.isEmpty()) return

        // Ưu tiên đặt vào ngày trước deadline
        val preferred = empty.filter { (day, _) -> day <= task.deadlineDay }
        val target = if (preferred.isNotEmpty() && random.nextDouble() < 0.8) {
            preferred[random.nextInt(preferred.size)]
        } else {
            empty[random.nextInt(empty.size)]
        }
        schedule[target.first][target.second] = task.id
    }

    /** Xóa một giờ học của môn đang dư hoặc đang bị trễ hạn để giảm phạt. */
    private fun mutateRemove(schedule: Array<IntArray>, tasks: List<StudyTask>) {
        val taskMap = tasks.associateBy { it.id }
        val removable = mutableListOf<Pair<Int, Int>>()

        for (day in 0 until ScheduleConstants.DAYS) {
            for (slot in 0 until ScheduleConstants.SLOTS_PER_DAY) {
                val taskId = schedule[day][slot]
                if (taskId == -1) continue
                val task = taskMap[taskId] ?: continue
                val placed = countPlacedHours(schedule, taskId)
                val isExtra = placed > task.durationHours
                val isLate = day > task.deadlineDay
                if (isExtra || isLate) {
                    removable.add(day to slot)
                }
            }
        }

        // Nếu không có ô "xấu", xóa ngẫu nhiên một ô bất kỳ
        val candidates = if (removable.isNotEmpty()) removable else collectFilledSlots(schedule)
        if (candidates.isEmpty()) return
        val target = candidates[random.nextInt(candidates.size)]
        schedule[target.first][target.second] = -1
    }

    /** Hoán đổi hai ô bất kỳ (có thể là ô trống và ô có môn). */
    private fun mutateSwap(schedule: Array<IntArray>, availability: Array<BooleanArray>) {
        val day1 = random.nextInt(ScheduleConstants.DAYS)
        val slot1 = random.nextInt(ScheduleConstants.SLOTS_PER_DAY)
        val day2 = random.nextInt(ScheduleConstants.DAYS)
        val slot2 = random.nextInt(ScheduleConstants.SLOTS_PER_DAY)

        // Chỉ hoán đổi nếu không tạo vi phạm ô bận
        val val1 = schedule[day1][slot1]
        val val2 = schedule[day2][slot2]
        val canPutVal1To2 = (val1 == -1) || availability[day2][slot2]
        val canPutVal2To1 = (val2 == -1) || availability[day1][slot1]
        if (canPutVal1To2 && canPutVal2To1) {
            schedule[day1][slot1] = val2
            schedule[day2][slot2] = val1
        }
    }

    /**
     * BƯỚC 6 (chi tiết): Sửa chữa cá thể.
     * 1. Xóa các ô nằm trên slot bận (vi phạm ràng buộc cứng).
     * 2. Xóa giờ dư nếu một môn bị xếp quá durationHours.
     * 3. Bổ sung giờ thiếu cho môn chưa đủ durationHours vào slot rảnh.
     */
    private fun repair(
        schedule: Array<IntArray>,
        tasks: List<StudyTask>,
        availability: Array<BooleanArray>
    ) {
        val taskMap = tasks.associateBy { it.id }

        // 1) Loại bỏ ô vi phạm ràng buộc cứng (đặt vào slot bận) hoặc task không tồn tại
        for (day in 0 until ScheduleConstants.DAYS) {
            for (slot in 0 until ScheduleConstants.SLOTS_PER_DAY) {
                val taskId = schedule[day][slot]
                if (taskId == -1) continue
                val isBusy = !availability[day][slot]
                val unknownTask = !taskMap.containsKey(taskId)
                if (isBusy || unknownTask) {
                    schedule[day][slot] = -1
                }
            }
        }

        // 2) Cắt bớt giờ dư (ưu tiên cắt các giờ bị trễ hạn trước)
        for (task in tasks) {
            var placed = countPlacedHours(schedule, task.id)
            if (placed <= task.durationHours) continue

            // Thu thập các vị trí của môn này, ưu tiên xóa giờ trễ hạn và giờ muộn
            val positions = mutableListOf<Pair<Int, Int>>()
            for (day in 0 until ScheduleConstants.DAYS) {
                for (slot in 0 until ScheduleConstants.SLOTS_PER_DAY) {
                    if (schedule[day][slot] == task.id) positions.add(day to slot)
                }
            }
            val toRemove = positions.sortedWith(
                compareByDescending<Pair<Int, Int>> { (day, _) -> if (day > task.deadlineDay) 1 else 0 }
                    .thenByDescending { (day, _) -> day }
                    .thenByDescending { (_, slot) -> slot }
            )
            var idx = 0
            while (placed > task.durationHours && idx < toRemove.size) {
                val (day, slot) = toRemove[idx]
                if (schedule[day][slot] == task.id) {
                    schedule[day][slot] = -1
                    placed--
                }
                idx++
            }
        }

        // 3) Bổ sung giờ thiếu vào slot rảnh (ưu tiên trước deadline)
        for (task in tasks) {
            var placed = countPlacedHours(schedule, task.id)
            if (placed >= task.durationHours) continue

            val freeSlots = collectEmptyFreeSlots(schedule, availability)
            val sorted = freeSlots.sortedWith(
                compareBy<Pair<Int, Int>> { (day, _) -> if (day <= task.deadlineDay) 0 else 1 }
                    .thenBy { (day, _) -> day }
                    .thenBy { (_, slot) -> slot }
            )
            for ((day, slot) in sorted) {
                if (placed >= task.durationHours) break
                if (ScheduleEvaluator.canPlace(schedule, availability, day, slot)) {
                    schedule[day][slot] = task.id
                    placed++
                }
            }
        }
    }

    /** Đếm số giờ đã xếp cho một môn trong lịch. */
    private fun countPlacedHours(schedule: Array<IntArray>, taskId: Int): Int {
        var count = 0
        for (day in 0 until ScheduleConstants.DAYS) {
            for (slot in 0 until ScheduleConstants.SLOTS_PER_DAY) {
                if (schedule[day][slot] == taskId) count++
            }
        }
        return count
    }

    /** Lấy danh sách các ô đang có môn học. */
    private fun collectFilledSlots(schedule: Array<IntArray>): MutableList<Pair<Int, Int>> {
        val list = mutableListOf<Pair<Int, Int>>()
        for (day in 0 until ScheduleConstants.DAYS) {
            for (slot in 0 until ScheduleConstants.SLOTS_PER_DAY) {
                if (schedule[day][slot] != -1) list.add(day to slot)
            }
        }
        return list
    }

    /** Lấy danh sách các ô trống và đang rảnh. */
    private fun collectEmptyFreeSlots(
        schedule: Array<IntArray>,
        availability: Array<BooleanArray>
    ): MutableList<Pair<Int, Int>> {
        val list = mutableListOf<Pair<Int, Int>>()
        for (day in 0 until ScheduleConstants.DAYS) {
            for (slot in 0 until ScheduleConstants.SLOTS_PER_DAY) {
                if (schedule[day][slot] == -1 && availability[day][slot]) {
                    list.add(day to slot)
                }
            }
        }
        return list
    }
}
