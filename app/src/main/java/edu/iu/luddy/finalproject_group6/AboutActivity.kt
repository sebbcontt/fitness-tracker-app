package edu.iu.luddy.finalproject_group6

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar


class AboutActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)
        val toolbar = findViewById<MaterialToolbar>(R.id.aboutToolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)


        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "About FitHealth"
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
