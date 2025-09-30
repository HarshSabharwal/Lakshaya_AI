package com.example.lakshaya_ai

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.airbnb.lottie.LottieDrawable
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject

// Data class to represent the structure of a question document in Firestore
data class Question(
    val question: String? = null,
    val optionA: String? = null,
    val optionB: String? = null,
    val optionC: String? = null,
    val optionD: String? = null
)

class QuizTenthActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    // UI Elements
    private lateinit var questionCounterTextView: TextView
    private lateinit var questionTextView: TextView
    private lateinit var optionA: MaterialButton
    private lateinit var optionB: MaterialButton
    private lateinit var optionC: MaterialButton
    private lateinit var optionD: MaterialButton
    private lateinit var submitQuizButton: Button

    // Quiz State
    private var questionList: List<Question> = listOf()
    private var currentQuestionIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz_tenth)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // Initialize UI components
        questionCounterTextView = findViewById(R.id.questionCounterTextView)
        questionTextView = findViewById(R.id.questionTextView)
        optionA = findViewById(R.id.optionA)
        optionB = findViewById(R.id.optionB)
        optionC = findViewById(R.id.optionC)
        optionD = findViewById(R.id.optionD)
        submitQuizButton = findViewById(R.id.submitQuizButton)
        val lottieBackground = findViewById<LottieAnimationView>(R.id.lottieBackground)

        submitQuizButton.visibility = View.GONE

        val optionClickListener = View.OnClickListener {
            moveToNextQuestion()
        }
        optionA.setOnClickListener(optionClickListener)
        optionB.setOnClickListener(optionClickListener)
        optionC.setOnClickListener(optionClickListener)
        optionD.setOnClickListener(optionClickListener)

        submitQuizButton.setOnClickListener {
            updateQuizStatus()
        }

        // --- FIXED LOTTIE ANIMATION ---
        lottieBackground.repeatCount = 0 // Play intro animation once
        lottieBackground.playAnimation()
        Handler(Looper.getMainLooper()).postDelayed({
            if (!isFinishing) {
                lottieBackground.setAnimation(R.raw.background_loop)
                lottieBackground.repeatCount = LottieDrawable.INFINITE // Loop background animation
                lottieBackground.playAnimation()
            }
        }, 2000)

        loadQuestions()
    }

    private fun loadQuestions() {
        db.collection("quiz_10th").get()
            .addOnSuccessListener { result ->
                if (result.isEmpty) {
                    Toast.makeText(this, R.string.no_questions_found, Toast.LENGTH_LONG).show()
                    finish()
                    return@addOnSuccessListener
                }
                questionList = result.documents.mapNotNull { it.toObject<Question>() }
                displayCurrentQuestion()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, getString(R.string.error_loading_questions, e.message), Toast.LENGTH_LONG).show()
                finish()
            }
    }

    private fun displayCurrentQuestion() {
        if (currentQuestionIndex < questionList.size) {
            val question = questionList[currentQuestionIndex]
            // --- FIXED STRING CONCATENATION ---
            questionCounterTextView.text = getString(R.string.question_counter, currentQuestionIndex + 1, questionList.size)
            questionTextView.text = question.question
            optionA.text = getString(R.string.option_format, "A", question.optionA)
            optionB.text = getString(R.string.option_format, "B", question.optionB)
            optionC.text = getString(R.string.option_format, "C", question.optionC)
            optionD.text = getString(R.string.option_format, "D", question.optionD)
        }
    }

    private fun moveToNextQuestion() {
        currentQuestionIndex++
        if (currentQuestionIndex < questionList.size) {
            displayCurrentQuestion()
        } else {
            Toast.makeText(this, R.string.end_of_quiz, Toast.LENGTH_SHORT).show()
            findViewById<View>(R.id.questionCard).visibility = View.GONE
            questionCounterTextView.text = getString(R.string.quiz_complete)
            submitQuizButton.visibility = View.VISIBLE
        }
    }

    private fun updateQuizStatus() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Toast.makeText(this, R.string.error_not_logged_in, Toast.LENGTH_SHORT).show()
            return
        }

        val userDocRef = db.collection("logged_in").document(userId)

        userDocRef.update("isQuizGiven", true)
            .addOnSuccessListener {
                Toast.makeText(this, R.string.quiz_submitted, Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, TenthActivity::class.java))
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, getString(R.string.error_submitting_quiz, e.message), Toast.LENGTH_SHORT).show()
            }
    }
}

