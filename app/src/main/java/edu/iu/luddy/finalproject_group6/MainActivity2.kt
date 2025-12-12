package edu.iu.luddy.finalproject_group6

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity2 : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var taskCounter: TextView
    private val items = mutableListOf<String>()
    private val checkedStates = mutableListOf<Boolean>()
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main2)

        prefs = getSharedPreferences("todo_prefs", Context.MODE_PRIVATE)

        val input = findViewById<EditText>(R.id.addTask)
        val addBtn = findViewById<Button>(R.id.addButton)
        val emptyMsg = findViewById<TextView>(R.id.emptyMessage)
        taskCounter = findViewById(R.id.taskCounter)

        val rv = findViewById<RecyclerView>(R.id.recyclerView)
        rv.layoutManager = LinearLayoutManager(this)

        // Load tasks and checkbox states
        val loaded = loadItems()
        items.clear()
        items.addAll(loaded.first)
        checkedStates.clear()
        checkedStates.addAll(loaded.second)

        updateEmpty(emptyMsg)

        adapter = TaskAdapter(items, checkedStates) { position ->
            saveItems(items, checkedStates)
            updateEmpty(emptyMsg)
        }

        rv.adapter = adapter

        // Add new task
        addBtn.setOnClickListener {
            val newItem = input.text.toString().trim()
            if (items.size == 10) {
                addBtn.isEnabled = false
                Toast.makeText(this, "Reached max size of list", Toast.LENGTH_SHORT).show()
            }
            if (newItem.isNotEmpty()) {
                items.add(newItem)
                checkedStates.add(false) // default unchecked
                adapter.notifyItemInserted(items.size - 1)
                saveItems(items, checkedStates)
                input.text.clear()
                updateEmpty(emptyMsg)
            } else {
                Toast.makeText(this, "Please enter a task", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Shows or hides the empty message and task counter
    private fun updateEmpty(emptyMsg: TextView) {
        emptyMsg.visibility = if (items.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        taskCounter.visibility = if (items.isNotEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        taskCounter.text =
            if (items.size == 1) "${items.size} task" else "${items.size} tasks"
    }

    // Save tasks and checked states
    private fun saveItems(items: List<String>, checkedStates: List<Boolean>) {
        val prefs = getSharedPreferences("todo_prefs", Context.MODE_PRIVATE)
        val itemsCsv = items.joinToString("|||")
        val checkedCsv = checkedStates.joinToString("|||") { it.toString() }
        prefs.edit()
            .putString("items_csv", itemsCsv)
            .putString("checked_csv", checkedCsv)
            .apply()
    }

    // Load tasks and checked states
    private fun loadItems(): Pair<MutableList<String>, MutableList<Boolean>> {
        val prefs = getSharedPreferences("todo_prefs", Context.MODE_PRIVATE)
        val itemsCsv = prefs.getString("items_csv", "") ?: ""
        val checkedCsv = prefs.getString("checked_csv", "") ?: ""

        val itemsList = if (itemsCsv.isBlank()) mutableListOf() else itemsCsv.split("|||").toMutableList()
        val checkedList = if (checkedCsv.isBlank()) MutableList(itemsList.size) { false }
        else checkedCsv.split("|||").map { it.toBoolean() }.toMutableList()

        while (checkedList.size < itemsList.size) checkedList.add(false)

        return Pair(itemsList, checkedList)
    }
}
