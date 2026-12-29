package com.thanhnguyen.studyplanner.ui.schedule

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.thanhnguyen.studyplanner.R
import com.thanhnguyen.studyplanner.data.model.ScheduleSlot

/**
 * Adapter hiển thị danh sách slot học trong một ngày.
 */
class ScheduleAdapter : RecyclerView.Adapter<ScheduleAdapter.SlotViewHolder>() {

    private val items = mutableListOf<ScheduleSlot>()

    fun submitList(newItems: List<ScheduleSlot>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlotViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_schedule, parent, false)
        return SlotViewHolder(view)
    }

    override fun onBindViewHolder(holder: SlotViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class SlotViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val viewPriority: View = itemView.findViewById(R.id.viewSchedulePriority)
        private val tvTime: TextView = itemView.findViewById(R.id.tvScheduleTime)
        private val tvName: TextView = itemView.findViewById(R.id.tvScheduleTaskName)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvScheduleStatus)
        private val tvDeadline: TextView = itemView.findViewById(R.id.tvScheduleDeadline)

        fun bind(slot: ScheduleSlot) {
            tvTime.text = slot.timeLabel
            tvName.text = slot.taskName
            tvDeadline.text = "Hạn: ${slot.deadlineLabel}"

            // Nhãn trạng thái đạt hạn / trễ hạn
            if (slot.isOnTime) {
                tvStatus.text = "Đạt hạn"
                tvStatus.setTextColor(Color.parseColor("#16A34A"))
            } else {
                tvStatus.text = "Trễ hạn"
                tvStatus.setTextColor(Color.parseColor("#DC2626"))
            }

            val color = when (slot.priority) {
                3 -> Color.parseColor("#DC2626")
                2 -> Color.parseColor("#EA580C")
                else -> Color.parseColor("#16A34A")
            }
            viewPriority.setBackgroundColor(color)
        }
    }
}
