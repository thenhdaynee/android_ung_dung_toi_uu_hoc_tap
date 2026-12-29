package com.thanhnguyen.studyplanner.ui.tasks

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.thanhnguyen.studyplanner.MainActivity
import com.thanhnguyen.studyplanner.R
import com.thanhnguyen.studyplanner.data.model.ScheduleConstants
import com.thanhnguyen.studyplanner.data.model.StudyTask
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Tab "Môn học": quản lý danh sách môn học/công việc cần lập lịch.
 * - Hiển thị danh sách bằng RecyclerView + CardView
 * - Thêm/Sửa qua Dialog
 * - Xóa bằng nút hoặc vuốt
 * - Tạo dữ liệu mẫu 5/10/15 môn
 */
class TasksFragment : Fragment() {

    private lateinit var adapter: TaskAdapter
    private lateinit var tvEmpty: TextView

    private val repo get() = (requireActivity() as MainActivity).repository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_tasks, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val toolbar = view.findViewById<MaterialToolbar>(R.id.toolbarTasks)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerTasks)
        val fab = view.findViewById<FloatingActionButton>(R.id.fabAddTask)
        tvEmpty = view.findViewById(R.id.tvEmptyTasks)

        adapter = TaskAdapter(
            onEdit = { task -> showTaskDialog(task) },
            onDelete = { task -> confirmDelete(task) }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // Vuốt trái/phải để xóa môn học
        val swipeCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val task = adapter.currentList.getOrNull(viewHolder.bindingAdapterPosition)
                if (task != null) {
                    deleteTask(task)
                }
            }
        }
        ItemTouchHelper(swipeCallback).attachToRecyclerView(recyclerView)

        fab.setOnClickListener { showTaskDialog(null) }

        // Menu tạo dữ liệu mẫu
        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_sample_5 -> {
                    createSampleData(5)
                    true
                }
                R.id.action_sample_10 -> {
                    createSampleData(10)
                    true
                }
                R.id.action_sample_15 -> {
                    createSampleData(15)
                    true
                }
                else -> false
            }
        }

        // Quan sát dữ liệu Room để tự cập nhật UI
        viewLifecycleOwner.lifecycleScope.launch {
            repo.observeTasks().collectLatest { tasks ->
                adapter.submitList(tasks)
                tvEmpty.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun createSampleData(count: Int) {
        viewLifecycleOwner.lifecycleScope.launch {
            repo.insertSampleTasks(count)
            Toast.makeText(requireContext(), "Đã tạo $count môn học mẫu", Toast.LENGTH_SHORT).show()
        }
    }

    private fun confirmDelete(task: StudyTask) {
        AlertDialog.Builder(requireContext())
            .setTitle("Xóa môn học")
            .setMessage("Bạn có chắc muốn xóa \"${task.name}\"?")
            .setPositiveButton("Xóa") { _, _ -> deleteTask(task) }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun deleteTask(task: StudyTask) {
        viewLifecycleOwner.lifecycleScope.launch {
            repo.deleteTask(task)
            Toast.makeText(requireContext(), "Đã xóa môn học", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Hiển thị dialog Thêm/Sửa môn học.
     * Nếu task == null thì là thêm mới, ngược lại là sửa.
     */
    private fun showTaskDialog(task: StudyTask?) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_task, null)
        val edtName = dialogView.findViewById<EditText>(R.id.edtTaskName)
        val edtDuration = dialogView.findViewById<EditText>(R.id.edtDuration)
        val spinnerDeadline = dialogView.findViewById<Spinner>(R.id.spinnerDeadline)
        val spinnerPriority = dialogView.findViewById<Spinner>(R.id.spinnerPriority)

        // Spinner deadline: Thứ 2..Chủ nhật
        val dayAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            ScheduleConstants.DAY_NAMES
        )
        spinnerDeadline.adapter = dayAdapter

        // Spinner priority
        val priorities = listOf("1 - Thấp", "2 - Trung bình", "3 - Cao")
        val priorityAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            priorities
        )
        spinnerPriority.adapter = priorityAdapter

        // Nếu là sửa, đổ dữ liệu cũ vào form
        if (task != null) {
            edtName.setText(task.name)
            edtDuration.setText(task.durationHours.toString())
            spinnerDeadline.setSelection(task.deadlineDay.coerceIn(0, 6))
            spinnerPriority.setSelection((task.priority - 1).coerceIn(0, 2))
        } else {
            spinnerDeadline.setSelection(2) // mặc định Thứ 4
            spinnerPriority.setSelection(1) // mặc định Trung bình
        }

        val title = if (task == null) "Thêm môn học" else "Sửa môn học"
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setView(dialogView)
            .setPositiveButton("Lưu", null) // gán sau để tự kiểm tra hợp lệ
            .setNegativeButton("Hủy", null)
            .create()
            .also { dialog ->
                dialog.setOnShowListener {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val name = edtName.text.toString().trim()
                        val duration = edtDuration.text.toString().toIntOrNull()
                        val deadlineDay = spinnerDeadline.selectedItemPosition
                        val priority = spinnerPriority.selectedItemPosition + 1

                        // Kiểm tra dữ liệu đầu vào
                        if (name.isEmpty()) {
                            edtName.error = "Vui lòng nhập tên môn học"
                            return@setOnClickListener
                        }
                        if (duration == null || duration !in 1..20) {
                            edtDuration.error = "Thời lượng phải từ 1 đến 20 giờ"
                            return@setOnClickListener
                        }

                        val newTask = StudyTask(
                            id = task?.id ?: 0,
                            name = name,
                            durationHours = duration,
                            deadlineDay = deadlineDay,
                            priority = priority
                        )

                        viewLifecycleOwner.lifecycleScope.launch {
                            if (task == null) {
                                repo.insertTask(newTask)
                                Toast.makeText(requireContext(), "Đã thêm môn học", Toast.LENGTH_SHORT).show()
                            } else {
                                repo.updateTask(newTask)
                                Toast.makeText(requireContext(), "Đã cập nhật môn học", Toast.LENGTH_SHORT).show()
                            }
                        }
                        dialog.dismiss()
                    }
                }
            }
            .show()
    }
}
