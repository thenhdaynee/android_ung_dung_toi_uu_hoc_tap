package com.thanhnguyen.studyplanner.ui.tasks

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.thanhnguyen.studyplanner.R
import com.thanhnguyen.studyplanner.data.model.StudyTask

/**
 * Adapter hiển thị danh sách môn học dạng CardView.
 * Có vạch màu ưu tiên bên trái và nút xóa.
 */
class TaskAdapter(
    private val onEdit: (StudyTask) -> Unit,
    private val onDelete: (StudyTask) -> Unit
) : ListAdapter<StudyTask, TaskAdapter.TaskViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val viewPriority: View = itemView.findViewById(R.id.viewPriority)
        private val tvName: TextView = itemView.findViewById(R.id.tvTaskName)
        private val tvDetails: TextView = itemView.findViewById(R.id.tvTaskDetails)
        private val tvDeadline: TextView = itemView.findViewById(R.id.tvTaskDeadline)
        private val tvPriority: TextView = itemView.findViewById(R.id.tvTaskPriority)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteTask)

        fun bind(task: StudyTask) {
            tvName.text = task.name
            tvDetails.text = "Thời lượng: ${task.durationHours} giờ"
            tvDeadline.text = "Hạn: ${task.deadlineLabel()}"
            tvPriority.text = "Ưu tiên: ${task.priorityLabel()}"

            // Vạch màu theo độ ưu tiên: Cao=Đỏ, TB=Cam, Thấp=Xanh lá
            val color = when (task.priority) {
                3 -> Color.parseColor("#DC2626")
                2 -> Color.parseColor("#EA580C")
                else -> Color.parseColor("#16A34A")
            }
            viewPriority.setBackgroundColor(color)

            // Màu chữ nhãn ưu tiên đồng bộ với vạch màu
            tvPriority.setTextColor(color)

            itemView.setOnClickListener { onEdit(task) }
            btnDelete.setOnClickListener { onDelete(task) }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<StudyTask>() {
            override fun areItemsTheSame(oldItem: StudyTask, newItem: StudyTask): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: StudyTask, newItem: StudyTask): Boolean =
                oldItem == newItem
        }
    }
}
