package edu.iu.luddy.finalproject_group6

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class SettingsActivity : AppCompatActivity() {
    private lateinit var prefs: SharedPreferences
    private lateinit var goalSpinner: Spinner
    private lateinit var goalPreview: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        val toolbar = findViewById<MaterialToolbar>(R.id.settingsToolbar)
        setSupportActionBar(toolbar)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Settings"

        prefs = getSharedPreferences("settings_prefs", Context.MODE_PRIVATE)
        goalSpinner = findViewById(R.id.goalSpinner)
        goalPreview = findViewById(R.id.goalPreview)

        //Spinner setup
        ArrayAdapter.createFromResource(
            this,
            R.array.weekly_goal_options,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            goalSpinner.adapter = adapter
        }

        val savedIndex = prefs.getInt("goal_index", 1)
        goalSpinner.setSelection(savedIndex)

        goalSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                updatePreview(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        //Logs user out (sends user back to MainActivity)
        val logOut = findViewById<TextView>(R.id.logOut)
        logOut.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun updatePreview(index: Int) {
        val selectedText = goalSpinner.selectedItem?.toString() ?: "3 workouts per week"
        goalPreview.text = "You’re aiming for $selectedText."

        val prefs = getSharedPreferences("user_settings", MODE_PRIVATE)
        prefs.edit()
            .putString("weekly_goal", selectedText)
            .apply()
    }

    //Lifecycle + persistence
    override fun onPause() {
        super.onPause()
        prefs.edit()
            .putInt("goal_index", goalSpinner.selectedItemPosition)
            .apply()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
