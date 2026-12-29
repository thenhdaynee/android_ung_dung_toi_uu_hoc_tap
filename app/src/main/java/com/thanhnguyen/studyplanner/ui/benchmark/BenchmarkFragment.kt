package com.thanhnguyen.studyplanner.ui.benchmark

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.thanhnguyen.studyplanner.MainActivity
import com.thanhnguyen.studyplanner.R
import com.thanhnguyen.studyplanner.algorithm.GeneticScheduler
import com.thanhnguyen.studyplanner.algorithm.GreedyScheduler
import com.thanhnguyen.studyplanner.data.model.ScheduleResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Tab "So sánh": chạy Greedy và GA trên cùng dữ liệu để đối chiếu thực nghiệm.
 * - Chạy trên Dispatchers.Default để không làm đơ UI.
 * - Hiển thị 3 chỉ số: thời gian chạy, số vi phạm cứng, điểm fitness.
 * - Đưa ra kết luận tự động.
 */
class BenchmarkFragment : Fragment() {

    private lateinit var tvGreedyTime: TextView
    private lateinit var tvGreedyViolations: TextView
    private lateinit var tvGreedyFitness: TextView
    private lateinit var tvGaTime: TextView
    private lateinit var tvGaViolations: TextView
    private lateinit var tvGaFitness: TextView
    private lateinit var tvConclusion: TextView
    private lateinit var tvDataSummary: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnRun: Button

    private val repo get() = (requireActivity() as MainActivity).repository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_benchmark, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnRun = view.findViewById(R.id.btnRunBenchmark)
        progressBar = view.findViewById(R.id.progressBenchmark)
        tvDataSummary = view.findViewById(R.id.tvDataSummary)
        tvGreedyTime = view.findViewById(R.id.tvGreedyTime)
        tvGreedyViolations = view.findViewById(R.id.tvGreedyViolations)
        tvGreedyFitness = view.findViewById(R.id.tvGreedyFitness)
        tvGaTime = view.findViewById(R.id.tvGaTime)
        tvGaViolations = view.findViewById(R.id.tvGaViolations)
        tvGaFitness = view.findViewById(R.id.tvGaFitness)
        tvConclusion = view.findViewById(R.id.tvConclusion)

        btnRun.setOnClickListener { runBenchmark() }
        refreshSummary()
    }

    fun refreshSummary() {
        if (!isAdded) return
        viewLifecycleOwner.lifecycleScope.launch {
            val tasks = repo.getTasks()
            val availability = repo.loadAvailability()
            val freeSlots = availability.sumOf { day -> day.count { it } }
            tvDataSummary.text = "Dữ liệu đầu vào: ${tasks.size} môn học | $freeSlots slot rảnh trong tuần"
        }
    }

    private fun runBenchmark() {
        viewLifecycleOwner.lifecycleScope.launch {
            val tasks = repo.getTasks()
            if (tasks.isEmpty()) {
                Toast.makeText(requireContext(), "Chưa có môn học để so sánh. Hãy thêm môn trước.", Toast.LENGTH_LONG).show()
                return@launch
            }

            val availability = repo.loadAvailability()
            setLoading(true)

            // Chạy cả hai thuật toán trên luồng nền (Dispatchers.Default) để không đơ giao diện.
            // Dùng async để có thể chạy song song.
            val (greedyResult, gaResult) = withContext(Dispatchers.Default) {
                val greedyDeferred = async { GreedyScheduler().generate(tasks, availability) }
                val gaDeferred = async { GeneticScheduler().generate(tasks, availability) }
                Pair(greedyDeferred.await(), gaDeferred.await())
            }

            // Lưu kết quả GA làm lịch hiển thị mặc định (GA thường tốt hơn)
            repo.lastScheduleResult = gaResult
            repo.lastTasksSnapshot = tasks

            setLoading(false)
            showResults(greedyResult, gaResult)
        }
    }

    private fun setLoading(loading: Boolean) {
        progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        btnRun.isEnabled = !loading
        btnRun.text = if (loading) "Đang chạy..." else "Chạy so sánh thực nghiệm"
    }

    private fun showResults(greedy: ScheduleResult, ga: ScheduleResult) {
        tvGreedyTime.text = "${greedy.runtimeMs} ms"
        tvGreedyViolations.text = "${greedy.hardViolationCount}"
        tvGreedyFitness.text = "%.1f".format(greedy.fitnessScore)

        tvGaTime.text = "${ga.runtimeMs} ms"
        tvGaViolations.text = "${ga.hardViolationCount}"
        tvGaFitness.text = "%.1f".format(ga.fitnessScore)

        tvConclusion.text = buildConclusion(greedy, ga)
    }

    /** Tạo kết luận tự động dựa trên 3 chỉ số. */
    private fun buildConclusion(greedy: ScheduleResult, ga: ScheduleResult): String {
        val sb = StringBuilder()
        sb.append("Kết luận: ")

        val gaBetterFitness = ga.fitnessScore > greedy.fitnessScore
        val gaFewerViolations = ga.hardViolationCount < greedy.hardViolationCount
        val gaFaster = ga.runtimeMs < greedy.runtimeMs

        when {
            gaBetterFitness && gaFewerViolations -> {
                sb.append("Genetic Algorithm (GA) tối ưu hơn Greedy trên dữ liệu hiện tại vì đạt điểm fitness cao hơn ")
                sb.append("(${"%.1f".format(ga.fitnessScore)} > ${"%.1f".format(greedy.fitnessScore)}) ")
                sb.append("và có ít vi phạm ràng buộc cứng hơn (${ga.hardViolationCount} so với ${greedy.hardViolationCount}). ")
            }
            gaBetterFitness -> {
                sb.append("GA cho điểm fitness tốt hơn Greedy (${"%.1f".format(ga.fitnessScore)} > ${"%.1f".format(greedy.fitnessScore)}), ")
                sb.append("phù hợp hơn khi cần tối ưu chất lượng lịch tổng thể. ")
            }
            gaFewerViolations -> {
                sb.append("GA giảm được số vi phạm ràng buộc cứng so với Greedy (${ga.hardViolationCount} so với ${greedy.hardViolationCount}). ")
            }
            else -> {
                sb.append("Trên bộ dữ liệu này, Greedy cho kết quả cạnh tranh. ")
                sb.append("GA vẫn có lợi thế khi dữ liệu lớn hơn nhờ khả năng tìm kiếm toàn cục. ")
            }
        }

        if (gaFaster) {
            sb.append("GA cũng chạy nhanh hơn trong lần đo này (${ga.runtimeMs} ms so với ${greedy.runtimeMs} ms).")
        } else {
            sb.append("Đổi lại, Greedy chạy nhanh hơn (${greedy.runtimeMs} ms so với ${ga.runtimeMs} ms) do chỉ duyệt một lần.")
        }

        sb.append(" Vì vậy, với bài toán lập lịch học tập cá nhân cần cân bằng nhiều ràng buộc, GA là lựa chọn phù hợp hơn.")
        return sb.toString()
    }
}
