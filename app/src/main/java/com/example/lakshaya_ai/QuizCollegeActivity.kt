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

class QuizCollegeActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var questionCounterTextView: TextView
    private lateinit var questionTextView: TextView
    private lateinit var optionA: MaterialButton
    private lateinit var optionB: MaterialButton
    private lateinit var optionC: MaterialButton
    private lateinit var optionD: MaterialButton
    private lateinit var submitQuizButton: Button

    private var questionList: List<Question> = listOf()
    private var currentQuestionIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz_college)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        questionCounterTextView = findViewById(R.id.questionCounterTextView)
        questionTextView = findViewById(R.id.questionTextView)
        optionA = findViewById(R.id.optionA)
        optionB = findViewById(R.id.optionB)
        optionC = findViewById(R.id.optionC)
        optionD = findViewById(R.id.optionD)
        submitQuizButton = findViewById(R.id.submitQuizButton)
        val lottieBackground = findViewById<LottieAnimationView>(R.id.lottieBackground)

        submitQuizButton.visibility = View.GONE

        val optionClickListener = View.OnClickListener { moveToNextQuestion() }
        optionA.setOnClickListener(optionClickListener)
        optionB.setOnClickListener(optionClickListener)
        optionC.setOnClickListener(optionClickListener)
        optionD.setOnClickListener(optionClickListener)

        submitQuizButton.setOnClickListener { updateQuizStatus() }

        lottieBackground.repeatCount = 0
        lottieBackground.playAnimation()
        Handler(Looper.getMainLooper()).postDelayed({
            if (!isFinishing) {
                lottieBackground.setAnimation(R.raw.background_loop)
                lottieBackground.repeatCount = LottieDrawable.INFINITE
                lottieBackground.playAnimation()
            }
        }, 2000)

        loadQuestions()
    }

    private fun loadQuestions() {
        db.collection("quiz_college").get()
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
        val userId = auth.currentUser?.uid ?: return
        val userDocRef = db.collection("logged_in").document(userId)
        userDocRef.update("isQuizGiven_College", true)
            .addOnSuccessListener {
                Toast.makeText(this, R.string.quiz_submitted, Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, CollegeActivity::class.java))
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, getString(R.string.error_submitting_quiz, e.message), Toast.LENGTH_SHORT).show()
            }
    }
}
