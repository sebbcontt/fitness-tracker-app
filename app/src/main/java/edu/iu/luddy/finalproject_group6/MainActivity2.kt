package edu.iu.luddy.finalproject_group6

import android.content.Intent
import android.widget.RadioGroup
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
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
import android.view.View
import androidx.appcompat.app.AlertDialog
import com.google.android.material.appbar.MaterialToolbar


class MainActivity2 : AppCompatActivity() {
    private lateinit var taskCounter: TextView
    private val items = mutableListOf<String>()
    private val checkedStates = mutableListOf<Boolean>()
    private val taskIds = mutableListOf<String>()
    private lateinit var adapter: TaskAdapter
    private var completionDialogShown = false
    private var selectedDay = "Monday"

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main2)

        //Toolbar
        val toolbar = findViewById<MaterialToolbar>(R.id.topAppBar)
        setSupportActionBar(toolbar)

        val input = findViewById<EditText>(R.id.addTask)
        val addBtn = findViewById<Button>(R.id.addButton)
        val emptyMsg = findViewById<TextView>(R.id.emptyMessage)
        taskCounter = findViewById(R.id.taskCounter)

        val rv = findViewById<RecyclerView>(R.id.recyclerView)
        rv.layoutManager = LinearLayoutManager(this)

        //Adapter
        adapter = TaskAdapter(
            items,
            checkedStates,
            taskIds,
            onDelete = { position ->
                deleteTask(position)
            },
            onChecked = { position ->
                updateTaskChecked(position)
                if (!checkedStates[position]) completionDialogShown = false
                checkAllCompleted()
            }
        )
        rv.adapter = adapter

        //Add task
        addBtn.setOnClickListener {
            val newItem = input.text.toString().trim()
            if (newItem.isNotEmpty()) {
                addTaskToFirestore(newItem, selectedDay)
                input.text.clear()
            } else {
                Toast.makeText(this, "Please enter a task", Toast.LENGTH_SHORT).show()
            }
        }

        //Displays user's name
        val nameDisplay = findViewById<TextView>(R.id.nameDisplay)
        auth.currentUser?.let { user ->
            db.collection("users")
                .document(user.uid)
                .get()
                .addOnSuccessListener { doc ->
                    doc.getString("firstName")?.let {
                        nameDisplay.text = it
                    }
                }
        }

        //Radio Button for day selection
        val radioGroup = findViewById<RadioGroup>(R.id.dayRadioGroup)
        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            selectedDay = when (checkedId) {
                R.id.radioMon -> "Monday"
                R.id.radioTue -> "Tuesday"
                R.id.radioWed -> "Wednesday"
                R.id.radioThu -> "Thursday"
                R.id.radioFri -> "Friday"
                R.id.radioSat -> "Saturday"
                R.id.radioSun -> "Sunday"
                else -> "Monday"
            }
            loadWorkoutsForDay(selectedDay)
        }
        //Loads default day (Monday)
        loadWorkoutsForDay(selectedDay)
    }

    //Adds new tasks to Firebase
    private fun addTaskToFirestore(text: String, day: String) {
        val user = auth.currentUser ?: return
        val task = hashMapOf(
            "text" to text,
            "checked" to false,
            "day" to day
        )
        db.collection("users")
            .document(user.uid)
            .collection("tasks")
            .add(task)
            .addOnSuccessListener {
                loadWorkoutsForDay(day)
            }
    }

    //Loads workouts for specific day
    private fun loadWorkoutsForDay(day: String) {
        val user = auth.currentUser ?: return
        items.clear()
        checkedStates.clear()
        taskIds.clear()
        adapter.notifyDataSetChanged()

        db.collection("users")
            .document(user.uid)
            .collection("tasks")
            .whereEqualTo("day", day)
            .get()
            .addOnSuccessListener { documents ->
                for (doc in documents) {
                    taskIds.add(doc.id)
                    items.add(doc.getString("text") ?: "")
                    checkedStates.add(doc.getBoolean("checked") ?: false)
                }
                adapter.notifyDataSetChanged()
                updateEmpty(findViewById(R.id.emptyMessage))
            }
    }

    private fun updateTaskChecked(position: Int) {
        val user = auth.currentUser ?: return
        db.collection("users")
            .document(user.uid)
            .collection("tasks")
            .document(taskIds[position])
            .update("checked", checkedStates[position])
    }

    //Deletes task from Firebase
    private fun deleteTask(position: Int) {
        val user = auth.currentUser ?: return

        db.collection("users")
            .document(user.uid)
            .collection("tasks")
            .document(taskIds[position])
            .delete()
            .addOnSuccessListener {
                items.removeAt(position)
                checkedStates.removeAt(position)
                taskIds.removeAt(position)
                adapter.notifyItemRemoved(position)
                updateEmpty(findViewById(R.id.emptyMessage))
            }
    }

    //Displays or hides empty message
    private fun updateEmpty(emptyMsg: TextView) {
        emptyMsg.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        taskCounter.visibility = if (items.isNotEmpty()) View.VISIBLE else View.GONE
        taskCounter.text = "${items.size} task${if (items.size == 1) "" else "s"}"
    }

    //Dialog: Congratulations if all tasks for the day have been completed
    private fun checkAllCompleted() {
        if (items.isNotEmpty() &&
            checkedStates.all { it } &&
            !completionDialogShown
        ) {
            completionDialogShown = true
            AlertDialog.Builder(this)
                .setTitle("Congratulations!")
                .setMessage("You've completed all your workouts!")
                .setPositiveButton("Awesome", null)
                .show()
        }
    }

    //Toolbar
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

    //Displays user's weekly workout goal
    private fun loadGoalPreview() {
        val goalPreview = findViewById<TextView>(R.id.workoutGoal)
        val prefs = getSharedPreferences("user_settings", MODE_PRIVATE)
        val savedGoal = prefs.getString("weekly_goal", "3 workouts per week")
        goalPreview.text = "You’re aiming for $savedGoal."
    }

    override fun onResume() {
        super.onResume()
        loadGoalPreview()
    }
}

