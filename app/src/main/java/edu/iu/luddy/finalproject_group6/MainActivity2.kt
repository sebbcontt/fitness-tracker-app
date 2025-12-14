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
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AlertDialog
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.appbar.MaterialToolbar


class MainActivity2 : AppCompatActivity() {

    private lateinit var taskCounter: TextView
    private val items = mutableListOf<String>()
    private val checkedStates = mutableListOf<Boolean>()
    private lateinit var adapter: TaskAdapter
    private lateinit var clearAllButton: Button
    private var completionDialogShown = false

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main2)

        val toolbar = findViewById<MaterialToolbar>(R.id.topAppBar)
        setSupportActionBar(toolbar)

        val input = findViewById<EditText>(R.id.addTask)
        val addBtn = findViewById<Button>(R.id.addButton)
        val emptyMsg = findViewById<TextView>(R.id.emptyMessage)
        taskCounter = findViewById(R.id.taskCounter)

        val rv = findViewById<RecyclerView>(R.id.recyclerView)
        rv.layoutManager = LinearLayoutManager(this)

        loadFromFirestore { updateEmpty(emptyMsg) }

        adapter = TaskAdapter(
            items,
            checkedStates,
            onDelete = { position ->
                items.removeAt(position)
                checkedStates.removeAt(position)
                adapter.notifyItemRemoved(position)
                saveToFirestore()
            },
            onChecked = { position ->
                if (!checkedStates[position]) completionDialogShown = false
                saveToFirestore()
                checkAllCompleted()
            }
        )

        rv.adapter = adapter

        addBtn.setOnClickListener {
            val newItem = input.text.toString().trim()
            if (newItem.isNotEmpty()) {
                items.add(newItem)
                checkedStates.add(false)
                adapter.notifyItemInserted(items.size - 1)
                saveToFirestore()
                input.text.clear()
                updateEmpty(emptyMsg)
            } else {
                Toast.makeText(this, "Please enter a task", Toast.LENGTH_SHORT).show()
            }
        }

        clearAllButton = findViewById(R.id.clearAllButton)
        clearAllButton.setOnClickListener {
            items.clear()
            checkedStates.clear()
            adapter.notifyDataSetChanged()
            saveToFirestore()
            updateEmpty(emptyMsg)
        }
    }

    // ---------------- FIRESTORE ----------------

    private fun saveToFirestore() {
        val user = auth.currentUser ?: return

        val data = hashMapOf(
            "items" to items,
            "checkedStates" to checkedStates
        )

        db.collection(user.uid)
            .document("tasks")
            .set(data)
    }

    private fun loadFromFirestore(onLoaded: () -> Unit) {
        val user = auth.currentUser ?: return

        db.collection(user.uid)
            .document("tasks")
            .get()
            .addOnSuccessListener { doc ->
                items.clear()
                checkedStates.clear()

                if (doc.exists()) {
                    val loadedItems = doc.get("items") as? List<String> ?: emptyList()
                    val loadedChecks = doc.get("checkedStates") as? List<Boolean> ?: emptyList()

                    items.addAll(loadedItems)
                    checkedStates.addAll(loadedChecks)
                }

                adapter?.notifyDataSetChanged()
                onLoaded()
            }
    }

    // ---------------- UI ----------------

    private fun updateEmpty(emptyMsg: TextView) {
        emptyMsg.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        taskCounter.visibility = if (items.isNotEmpty()) View.VISIBLE else View.GONE
        taskCounter.text = "${items.size} task${if (items.size == 1) "" else "s"}"
    }

    private fun checkAllCompleted() {
        if (
            items.isNotEmpty() &&
            checkedStates.size == items.size &&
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
}
