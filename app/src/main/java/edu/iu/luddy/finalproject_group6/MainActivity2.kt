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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.content.Intent
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.appbar.MaterialToolbar





class MainActivity2 : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var taskCounter: TextView
    private val items = mutableListOf<String>()
    private val checkedStates = mutableListOf<Boolean>()
    private lateinit var adapter: TaskAdapter
    private lateinit var clearAllButton: Button
    private var lastDeletedItems: MutableList<String> = mutableListOf()
    private var lastDeletedChecked: MutableList<Boolean> = mutableListOf()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main2)

        prefs = getSharedPreferences("todo_prefs", Context.MODE_PRIVATE)
        val toolbar = findViewById<MaterialToolbar>(R.id.topAppBar)
        setSupportActionBar(toolbar)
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
        clearAllButton = findViewById(R.id.clearAllButton)
        clearAllButton.setOnClickListener {
            if (items.isEmpty()) {
                Toast.makeText(this, "No tasks to clear.", Toast.LENGTH_SHORT).show()
            } else {
                AlertDialog.Builder(this)
                    .setTitle("Clear all tasks?")
                    .setMessage("This will remove everything from your checklist.")
                    .setPositiveButton("Clear") { _, _ ->
                        lastDeletedItems = items.toMutableList()
                        lastDeletedChecked = checkedStates.toMutableList()

                        items.clear()
                        checkedStates.clear()
                        adapter.notifyDataSetChanged()
                        saveItems(items, checkedStates)

                        Snackbar.make(
                            findViewById(R.id.main),
                            "All tasks deleted",
                            Snackbar.LENGTH_LONG
                        ).setAction("UNDO") {
                            items.addAll(lastDeletedItems)
                            checkedStates.addAll(lastDeletedChecked)
                            adapter.notifyDataSetChanged()
                            saveItems(items, checkedStates)
                        }.show()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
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
        //Save locally
        val prefs = getSharedPreferences("todo_prefs", Context.MODE_PRIVATE)
        val itemsCsv = items.joinToString("|||")
        val checkedCsv = checkedStates.joinToString("|||") { it.toString() }

        prefs.edit()
            .putString("items_csv", itemsCsv)
            .putString("checked_csv", checkedCsv)
            .apply()

        //Save to Firestore
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val db = FirebaseFirestore.getInstance()

            val data = hashMapOf(
                "items" to items,
                "checkedStates" to checkedStates
            )

            db.collection("users")
                .document(user.uid)
                .set(data)
                .addOnSuccessListener {
                }
                .addOnFailureListener { e ->
                }
        }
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

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }


    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_suggestions -> {
                startActivity(Intent(this, WorkoutSuggestionsActivity::class.java))
                true
            }
            R.id.menu_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            R.id.menu_about -> {
                startActivity(Intent(this, AboutActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    override fun onPause() {
        super.onPause()
        saveItems(items, checkedStates)
    }



}
