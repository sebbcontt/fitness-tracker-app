package edu.iu.luddy.finalproject_group6

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar



class WorkoutSuggestionsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workout_suggestions)

        val toolbar = findViewById<MaterialToolbar>(R.id.suggestionsToolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Workout Suggestions"
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
