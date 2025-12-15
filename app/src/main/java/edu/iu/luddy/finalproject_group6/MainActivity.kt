package edu.iu.luddy.finalproject_group6

import android.content.Intent
import android.widget.TextView
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.android.material.snackbar.Snackbar
import android.graphics.Color
import android.view.View
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        auth = Firebase.auth
        db = FirebaseFirestore.getInstance()

        val emailEditText = findViewById<EditText>(R.id.email)
        val passwordEditText = findViewById<EditText>(R.id.password)
        val firstNameEditText = findViewById<EditText>(R.id.firstName)
        val lastNameEditText = findViewById<EditText>(R.id.lastName)
        val signUpBtn = findViewById<Button>(R.id.signUp)
        val alreadyUser = findViewById<TextView>(R.id.alreadyUser)
        val rootLayout = findViewById<View>(R.id.main)

        //Sign up Button
        signUpBtn.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()
            val firstName = firstNameEditText.text.toString().trim()
            val lastName = lastNameEditText.text.toString().trim()

            //Snackbar (must fill in all fields)
            if (email.isEmpty() || password.isEmpty() || firstName.isEmpty() || lastName.isEmpty()) {
                Snackbar.make(
                    rootLayout,
                    "Please fill in all fields",
                    Snackbar.LENGTH_SHORT
                )
                    .setBackgroundTint(Color.parseColor("#FFA000"))
                    .setTextColor(Color.BLACK)
                    .show()
                return@setOnClickListener
            }

            //Creates user in Firebase
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->

                    if (task.isSuccessful) {
                        val user = auth.currentUser
                        if (user == null) return@addOnCompleteListener
                        val userData = hashMapOf(
                            "firstName" to firstName,
                            "email" to email,
                            "createdAt" to FieldValue.serverTimestamp()
                        )

                        db.collection("users")
                            .document(user.uid)
                            .set(userData)
                            .addOnSuccessListener {
                                Log.d("SIGNUP", "User profile saved")
                                updateUI(user)
                            }
                            .addOnFailureListener { e ->
                                Log.e("SIGNUP", "Failed to save user profile", e)
                                Snackbar.make(
                                    rootLayout,
                                    "Failed to save user info",
                                    Snackbar.LENGTH_SHORT
                                ).show()
                            }
                    } else {
                        //Snackbar (failed creating user)
                        Snackbar.make(
                            rootLayout,
                            task.exception?.localizedMessage ?: "Sign up failed",
                            Snackbar.LENGTH_SHORT
                        )
                            .setBackgroundTint(Color.parseColor("#D32F2F"))
                            .setTextColor(Color.WHITE)
                            .show()
                    }
                }
        }

        //Sends user to sign in page
        alreadyUser.setOnClickListener {
            val intent = Intent(this, signin::class.java)
            startActivity(intent)
            finish()
        }
    }

    //Sends user to their daily workout checklist (MainActivity2)
    private fun updateUI(user: FirebaseUser?) {
        if (user != null) {
            val intent = Intent(this, MainActivity2::class.java)
            intent.putExtra("email", user.email)
            startActivity(intent)
            finish()
        }
    }
}