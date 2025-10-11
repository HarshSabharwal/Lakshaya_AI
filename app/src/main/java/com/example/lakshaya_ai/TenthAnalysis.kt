package com.example.lakshaya_ai

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.firebase.auth.FirebaseAuth

class AnalysisActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private var lastInputBundle: Bundle? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tenth_analysis)

        auth = FirebaseAuth.getInstance()

        // Set up the toolbar
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "" // Hide default title

        // Get data from the intent
        val userName = intent.getStringExtra("USER_NAME")
        lastInputBundle = intent.getBundleExtra("LAST_INPUT")

        val welcomeTextView = findViewById<TextView>(R.id.welcomeTextView)
        val retakeQuizButton = findViewById<Button>(R.id.retakeQuizButton)

        // Display welcome message if user name is available
        if (!userName.isNullOrEmpty()) {
            welcomeTextView.text = "Welcome\n$userName" // Updated text formatting
            welcomeTextView.visibility = View.VISIBLE
        }

        retakeQuizButton.setOnClickListener {
            startActivity(Intent(this, QuizTenthActivity::class.java))
            finish()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        menuInflater.inflate(R.menu.analysis_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle action bar item clicks here.
        return when (item.itemId) {
            R.id.action_profile -> {
                // Navigate to User Details Page (or a dedicated Profile Page)
                startActivity(Intent(this, UserDetailsActivity::class.java))
                true
            }
            R.id.action_result -> {
                // Navigate back to the result page with the last input
                if (lastInputBundle != null) {
                    val intent = Intent(this, TenthActivity::class.java)
                    intent.putExtras(lastInputBundle!!)
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "No previous result found.", Toast.LENGTH_SHORT).show()
                }
                true
            }
            R.id.action_logout -> {
                // Sign the user out
                auth.signOut()
                // Redirect to the login page
                val intent = Intent(this, PhoneEntryActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}

