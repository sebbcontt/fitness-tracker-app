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
    private val onDelete: (Int) -> Unit,
    private val onChecked: (Int) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val taskText: TextView = view.findViewById(R.id.taskText)
        val checkBox: CheckBox = view.findViewById(R.id.taskCheckBox)
        val deleteBtn: ImageButton = view.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.row_layout, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.taskText.text = items[position]

        holder.checkBox.setOnCheckedChangeListener(null)
        holder.checkBox.isChecked = checkedStates[position]

        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            checkedStates[position] = isChecked
            onChecked(position)
        }

        holder.deleteBtn.setOnClickListener {
            onDelete(position)
        }
    }

    override fun getItemCount(): Int = items.size
}
