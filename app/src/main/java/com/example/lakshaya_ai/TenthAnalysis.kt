package com.example.lakshaya_ai

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AnalysisActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private var lastInputBundle: Bundle? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tenth_analysis)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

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
            welcomeTextView.text = "Welcome\n$userName"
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
                showUserProfileDialog() // Show the dialog instead of a new page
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

    private fun showUserProfileDialog() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Toast.makeText(this, "You're not logged in.", Toast.LENGTH_SHORT).show()
            return
        }

        // Inflate the custom dialog layout
        val dialogView = LayoutInflater.from(this).inflate(R.layout.user_profile_dialog, null)
        val dialogBuilder = AlertDialog.Builder(this).setView(dialogView)
        val dialog = dialogBuilder.create()

        // Get TextViews from the dialog view
        val nameTextView = dialogView.findViewById<TextView>(R.id.dialogUserName)
        val ageTextView = dialogView.findViewById<TextView>(R.id.dialogUserAge)
        val standardTextView = dialogView.findViewById<TextView>(R.id.dialogUserStandard)
        val closeButton = dialogView.findViewById<Button>(R.id.closeDialogButton)

        // Fetch user data from Firestore
        db.collection("logged_in").document(userId).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    nameTextView.text = document.getString("name") ?: "N/A"
                    ageTextView.text = document.getLong("age")?.toString() ?: "N/A"
                    standardTextView.text = document.getString("standard") ?: "N/A"
                } else {
                    nameTextView.text = "Not Found"
                    ageTextView.text = "N/A"
                    standardTextView.text = "N/A"
                }
            }
            .addOnFailureListener {
                nameTextView.text = "Error"
                Toast.makeText(this, "Failed to load profile.", Toast.LENGTH_SHORT).show()
            }

        // Set the close button's click listener to dismiss the dialog
        closeButton.setOnClickListener {
            dialog.dismiss()
        }

        // Make the dialog's background transparent to show the rounded corners from the layout
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
    }
}

