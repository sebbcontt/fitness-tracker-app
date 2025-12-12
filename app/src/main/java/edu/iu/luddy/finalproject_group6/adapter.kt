package edu.iu.luddy.finalproject_group6

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(
    private val items: MutableList<String>,
    private val checkedStates: MutableList<Boolean>,
    private val onDelete: (Int) -> Unit
) : RecyclerView.Adapter<TaskAdapter.VH>() {

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val text: TextView = itemView.findViewById(R.id.rootLayoutTextView)
        val deleteBtn: ImageButton = itemView.findViewById(R.id.deleteButton)
        val checkBox: CheckBox = itemView.findViewById(R.id.taskCheckBox)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.row_layout, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.text.text = items[position]
        holder.checkBox.isChecked = checkedStates[position]

        // Update checked state when checkbox is toggled
        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            checkedStates[position] = isChecked
        }

        // Delete task
        holder.deleteBtn.setOnClickListener {
            items.removeAt(position)
            checkedStates.removeAt(position)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, items.size - position)
            onDelete(position)
        }
    }

    override fun getItemCount(): Int = items.size
}
