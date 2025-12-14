package edu.iu.luddy.finalproject_group6

import android.content.ContentValues.TAG
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.android.material.snackbar.Snackbar
import android.graphics.Color
import android.view.View


class MainActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        auth = Firebase.auth

        val emailEditText: EditText = findViewById(R.id.email)
        val passwordEditText: EditText = findViewById(R.id.password)
        val enter: Button = findViewById(R.id.enter)

        enter.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            val rootLayout = findViewById<View>(R.id.main)

            if (email.isNotEmpty() && password.isNotEmpty()) {
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            Log.d(TAG, "signInWithEmail:success")
                            val user = auth.currentUser
                            updateUI(user)
                        } else {
                            Log.w(TAG, "signInWithEmail:failure", task.exception)

                            Snackbar.make(
                                rootLayout,
                                "Email or password is incorrect",
                                Snackbar.LENGTH_SHORT
                            )
                                .setBackgroundTint(Color.parseColor("#D32F2F"))
                                .setTextColor(Color.WHITE)
                                .show()
                            updateUI(null)
                        }
                    }
            } else {
                Snackbar.make(
                    rootLayout,
                    "Please enter email and password",
                    Snackbar.LENGTH_SHORT
                )
                    .setBackgroundTint(Color.parseColor("#FFA000")) // amber
                    .setTextColor(Color.BLACK)
                    .show()
            }
        }

    }

    private fun updateUI(user: FirebaseUser?) {
        if (user != null) {
            val intent = Intent(this, MainActivity2::class.java)
            intent.putExtra("email", user.email)
            startActivity(intent)
            finish()
        }
    }

    public override fun onStart() {
        super.onStart()
        auth.signOut()
    }
}