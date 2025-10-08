package com.example.lakshaya_ai

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class AnalysisActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tenth_analysis)

        val welcomeTextView = findViewById<TextView>(R.id.welcomeTextView)
        val retakeQuizButton = findViewById<Button>(R.id.retakeQuizButton)
        val viewResultButton = findViewById<Button>(R.id.viewResultButton)
        val logoutButton = findViewById<Button>(R.id.logoutButton)

        // Get the user's name and input data from the intent
        val userName = intent.getStringExtra("USER_NAME") ?: "User"
        val userInputBundle = intent.extras

        // Set the personalized welcome message
        welcomeTextView.text = "Welcome, $userName!"

        retakeQuizButton.setOnClickListener {
            val intent = Intent(this, QuizTenthActivity::class.java)
            startActivity(intent)
            finish()
        }

        viewResultButton.setOnClickListener {
            val intent = Intent(this, TenthActivity::class.java)
            if (userInputBundle != null) {
                intent.putExtras(userInputBundle)
            }
            startActivity(intent)
            finish()
        }

        logoutButton.setOnClickListener {
            // Sign the user out of Firebase
            FirebaseAuth.getInstance().signOut()

            // Redirect to the login screen
            val intent = Intent(this, PhoneEntryActivity::class.java)
            // Clear the activity stack to prevent the user from going back
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}

